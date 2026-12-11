const { test, before, after, beforeEach } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds
} = require('/usr/local/lib/node_modules/@firebase/rules-unit-testing');
const firebase = require('/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/compat/app').default
  || require('/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/compat/app');
require('/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/compat/firestore');

const PROJECT_ID = 'gen-lang-client-0876358566';
const ADMIN_EMAIL = 'h30903167@gmail.com';
const serverTimestamp = () => firebase.firestore.FieldValue.serverTimestamp();

let testEnv;

before(async () => {
  const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host,
      port: Number(portStr),
      rules: fs.readFileSync('firestore.rules', 'utf8')
    }
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

function buildUserPayload(uid, overrides = {}) {
  return {
    uid,
    email: `${uid}@example.com`,
    displayName: `Agent ${uid}`,
    phone: '9876543210',
    agentId: '881234567',
    registeredUpiId: `${uid}@ybl`,
    inviteCodeSelf: `INV${uid.toUpperCase()}01`,
    inviterCode: '',
    inviterUid: '',
    inviterAgentId: '',
    rewardRate: 3.5,
    itokenBalance: 0,
    todayProfit: 0,
    totalProfit: 0,
    teamCount: 0,
    totalCommission: 0,
    todayDirectBuy: 0,
    autoSelling: false,
    minOrderSize: 100,
    maxOrderSize: 100000,
    role: 'agent',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides
  };
}

function buildReferralPayload(invitedUid, inviterUid, inviterCode, overrides = {}) {
  return {
    invitedUid,
    invitedAgentId: '991234567',
    invitedPhoneMasked: '987****210',
    invitedDisplayName: 'Invited User',
    inviterUid,
    inviterAgentId: '881234567',
    inviterCode,
    bonusAmount: 300,
    bonusStatus: 'Pending',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides
  };
}

function buildOrderPayload(userId, orderNo = '628510001001', overrides = {}) {
  return {
    userId,
    userAgentId: '881234567',
    userPhoneMasked: '987****210',
    userUpiId: `${userId}@ybl`,
    orderNo,
    orderType: 'BUY_INR',
    walletName: 'PhonePe',
    priceInr: 2000,
    rewardAmount: 70,
    itokenAmount: 2070,
    status: 'Completed',
    inviterUid: '',
    inviterCode: '',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides
  };
}

test('unauthenticated users cannot read or write any collection', async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection('users').doc('alice').set(buildUserPayload('alice'));
    await db.collection('invite_codes').doc('ALICE123').set({
      inviteCode: 'ALICE123',
      ownerUid: 'alice',
      ownerAgentId: '881234567',
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  });

  const anonDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(anonDb.collection('users').doc('alice').get());
  await assertFails(anonDb.collection('invite_codes').doc('ALICE123').get());
  await assertFails(anonDb.collection('users').doc('anon').set(buildUserPayload('anon')));
});

test('owner can create own profile and invite code, but cannot read another user PII profile', async () => {
  const aliceDb = testEnv.authenticatedContext('alice', { email: 'alice@example.com', email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext('bob', { email: 'bob@example.com', email_verified: true }).firestore();

  await assertSucceeds(aliceDb.collection('invite_codes').doc('ALICE001').set({
    inviteCode: 'ALICE001',
    ownerUid: 'alice',
    ownerAgentId: '881234567',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(aliceDb.collection('users').doc('alice').set(buildUserPayload('alice', { inviteCodeSelf: 'ALICE001' })));
  await assertSucceeds(aliceDb.collection('users').doc('alice').get());

  // Cross-user PII read and list must fail
  await assertFails(bobDb.collection('users').doc('alice').get());
  await assertFails(bobDb.collection('users').get());
  // Invite code enumeration must fail for non-admins
  await assertFails(bobDb.collection('invite_codes').get());
  // Direct get of a specific invite code succeeds for signed-in user registering
  await assertSucceeds(bobDb.collection('invite_codes').doc('ALICE001').get());
});

test('privilege escalation and spoofed admin email fail; verified admin succeeds', async () => {
  const bobDb = testEnv.authenticatedContext('bob', { email: 'bob@example.com', email_verified: true }).firestore();
  // Cannot self-assign role admin on create
  await assertFails(bobDb.collection('users').doc('bob').set(buildUserPayload('bob', { role: 'admin' })));
  // Cannot write /admins doc
  await assertFails(bobDb.collection('admins').doc('bob').set({ role: 'admin', email: 'bob@example.com' }));

  // Spoofed unverified admin email MUST fail admin reads
  const spoofedAdminDb = testEnv.authenticatedContext('attacker', { email: ADMIN_EMAIL, email_verified: false }).firestore();
  await assertFails(spoofedAdminDb.collection('users').get());

  // Verified admin email succeeds
  const realAdminDb = testEnv.authenticatedContext('ownerAdmin', { email: ADMIN_EMAIL, email_verified: true }).firestore();
  await assertSucceeds(realAdminDb.collection('users').get());
  await assertSucceeds(realAdminDb.collection('referrals').get());
  await assertSucceeds(realAdminDb.collection('orders').get());
});

test('referral creation validates real invite_code ownership, blocks self-referral and premature Credited status', async () => {
  const aliceDb = testEnv.authenticatedContext('alice', { email: 'alice@example.com', email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext('bob', { email: 'bob@example.com', email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext('ownerAdmin', { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertSucceeds(aliceDb.collection('invite_codes').doc('ALICE001').set({
    inviteCode: 'ALICE001',
    ownerUid: 'alice',
    ownerAgentId: '881234567',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  // Bob cannot mark bonusStatus = Credited himself
  await assertFails(bobDb.collection('referrals').doc('bob').set(buildReferralPayload('bob', 'alice', 'ALICE001', { bonusStatus: 'Credited' })));
  // Alice cannot self-refer
  await assertFails(aliceDb.collection('referrals').doc('alice').set(buildReferralPayload('alice', 'alice', 'ALICE001')));
  // Bob cannot claim wrong inviterUid for ALICE001
  await assertFails(bobDb.collection('referrals').doc('bob').set(buildReferralPayload('bob', 'charlie', 'ALICE001')));

  // Valid referral creation by Bob
  await assertSucceeds(bobDb.collection('referrals').doc('bob').set(buildReferralPayload('bob', 'alice', 'ALICE001')));

  // Inviter Alice can query her own referrals
  await assertSucceeds(aliceDb.collection('referrals').where('inviterUid', '==', 'alice').get());
  // Unrelated user cannot query Alice's referrals
  const charlieDb = testEnv.authenticatedContext('charlie', { email: 'charlie@example.com', email_verified: true }).firestore();
  await assertFails(charlieDb.collection('referrals').where('inviterUid', '==', 'alice').get());

  // Only Admin can mark bonusStatus = Credited
  await assertFails(aliceDb.collection('referrals').doc('bob').update({ bonusStatus: 'Credited', updatedAt: serverTimestamp() }));
  await assertSucceeds(adminDb.collection('referrals').doc('bob').update({ bonusStatus: 'Credited', updatedAt: serverTimestamp() }));
});

test('orders respect user isolation, 12h auto-sell settle transition, and admin updates', async () => {
  const aliceDb = testEnv.authenticatedContext('alice', { email: 'alice@example.com', email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext('bob', { email: 'bob@example.com', email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext('ownerAdmin', { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertSucceeds(aliceDb.collection('orders').doc('alice_sell1').set(buildOrderPayload('alice', 'SELL001', {
    orderType: 'SELL_UPI',
    status: 'Pending (12h)'
  })));

  // Bob cannot read or delete Alice's order
  await assertFails(bobDb.collection('orders').doc('alice_sell1').get());
  await assertFails(bobDb.collection('orders').doc('alice_sell1').delete());

  // Alice can transition her Pending (12h) sell order to Settled
  await assertSucceeds(aliceDb.collection('orders').doc('alice_sell1').update({
    status: 'Settled',
    updatedAt: serverTimestamp()
  }));

  // Admin can read all orders
  await assertSucceeds(adminDb.collection('orders').where('userId', '==', 'alice').get());
});

test('app_config and receiving_banks allow signed-in reads but restrict writes to verified admin only', async () => {
  const aliceDb = testEnv.authenticatedContext('alice', { email: 'alice@example.com', email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext('ownerAdmin', { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const anonDb = testEnv.unauthenticatedContext().firestore();

  const configPayload = {
    buyRewardRate: 3.5,
    inviteBonusAmount: 300,
    milestoneBonusAmount: 210,
    telegramChannelUrl: 'https://t.me/max_pay1',
    telegramHelpUrl: 'https://t.me/MaxPay_Help_24x7',
    announcementText: 'Live rewards active!',
    apkDownloadUrl: '',
    latestVersionLabel: '3.0.0',
    updatedAt: serverTimestamp()
  };

  const bankPayload = {
    accountHolderName: 'Kulbindar Singh',
    bankName: 'Fino Payments Bank',
    accountNumber: '20403630931',
    ifscCode: 'FINO0000001',
    enabled: true,
    updatedAt: serverTimestamp()
  };

  // Non-admin cannot write config or receiving banks
  await assertFails(aliceDb.collection('app_config').doc('main').set(configPayload));
  await assertFails(aliceDb.collection('receiving_banks').doc('fino_kulbindar').set(bankPayload));

  // Admin can write both
  await assertSucceeds(adminDb.collection('app_config').doc('main').set(configPayload));
  await assertSucceeds(adminDb.collection('receiving_banks').doc('fino_kulbindar').set(bankPayload));

  // Signed-in users can read; unauthenticated users fail
  await assertSucceeds(aliceDb.collection('app_config').doc('main').get());
  await assertSucceeds(aliceDb.collection('receiving_banks').get());
  await assertFails(anonDb.collection('app_config').doc('main').get());
  await assertFails(anonDb.collection('receiving_banks').get());
});
