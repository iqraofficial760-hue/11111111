const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfilePayload(uid, now) {
  return {
    userId: uid,
    uid: "10173053",
    username: "lili",
    initials: "L",
    countryCode: "ET",
    countryName: "Ethiopia",
    bio: "Live music, voice rooms & good vibes.",
    level: 12,
    vipLevel: 3,
    followersCount: 1280,
    followingCount: 46,
    receivedGifts: 48200,
    sentGifts: 19400,
    charmScore: 6300,
    coinBalance: 2500000,
    diamonds: 6300,
    familyName: "Royal Addis",
    cpPartnerName: "Dawit",
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProfilePayload(ALICE_UID, past)));
  await assertFails(unauthDb.collection("families").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get());
});

test("UserProfile: owner create, partial profile edit, wallet update, and negative security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create succeeds without @DocumentId 'id'
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfilePayload(ALICE_UID, created))
  );

  // Partial profile edit succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "lili_star",
      initials: "LS",
      bio: "Singing live tonight!",
      countryCode: "ET",
      countryName: "Ethiopia",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial wallet/VIP update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 2499460,
      sentGifts: 19940,
      vipLevel: 4,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow/ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // VIP 9 locked (> 8) rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      vipLevel: 9,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Tampered future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Future test",
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // @DocumentId 'id' inside document rejected
  const payloadWithId = { ...validUserProfilePayload(BOB_UID, created), id: BOB_UID };
  await assertFails(bobDb.collection("users").doc(BOB_UID).set(payloadWithId));
});

test("User-scoped subcollections: transactions, follows, reports, settings, joinedEvents, directMessages, roomStates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Transactions (create + list allowed for owner; update/delete denied)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      title: "Sent heart x2 to jalane",
      amountDelta: -540,
      type: "Gift",
      timestampLabel: "Just now",
      createdAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({ amountDelta: 999999 })
  );

  // Follows (create + list + delete)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("follows").doc("u_jalane").set({
      userId: ALICE_UID,
      targetUserId: "u_jalane",
      targetUsername: "jalane",
      createdAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("follows").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("follows").doc("u_jalane").delete());

  // Moderation reports & settings
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rep_1").set({
      userId: ALICE_UID,
      targetName: "spammer_x",
      reason: "Room conduct review",
      status: "Submitted",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("moderation_config").set({
      userId: ALICE_UID,
      bannedWordsFilterEnabled: true,
      autoMuteSpamEnabled: true,
      roomLockEnabled: false,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("moderation_config").update({
      bannedWordsFilterEnabled: false,
      autoMuteSpamEnabled: true,
      roomLockEnabled: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Joined events
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("joinedEvents").doc("ev_1").set({
      userId: ALICE_UID,
      eventId: "ev_1",
      joined: true,
      progress: 0.83,
      updatedAt: past,
    })
  );

  // Direct messages parent + child entry (enforces parent exists)
  await assertFails(
    aliceDb
      .collection("users").doc(ALICE_UID)
      .collection("directMessages").doc("msg_1")
      .collection("entries").doc("dm_orphan")
      .set({
        userId: ALICE_UID,
        fromMe: true,
        text: "Orphan message",
        timestampLabel: "Now",
        createdAt: past,
      })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("directMessages").doc("msg_1").set({
      userId: ALICE_UID,
      peerId: "u_jalane",
      peerUsername: "jalane",
      lastMessage: "Hello!",
      unreadCount: 0,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb
      .collection("users").doc(ALICE_UID)
      .collection("directMessages").doc("msg_1")
      .collection("entries").doc("dm_1")
      .set({
        userId: ALICE_UID,
        fromMe: true,
        text: "Hello!",
        timestampLabel: "Now",
        createdAt: past,
      })
  );

  // Room states & room chat entries
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("roomStates").doc("room_jalane").set({
      userId: ALICE_UID,
      roomId: "room_jalane",
      themeName: "EMERALD_OASIS",
      bossMode: true,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb
      .collection("users").doc(ALICE_UID)
      .collection("roomStates").doc("room_jalane")
      .collection("messages").doc("rc_1")
      .set({
        userId: ALICE_UID,
        kind: "USER_CHAT",
        senderName: "lili",
        senderVipLevel: 3,
        text: "Great stream tonight!",
        createdAt: past,
      })
  );
});

test("Families & Family Chat: memberUids query alignment & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("families").doc("fam_101").set({
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID],
      name: "Addis Legends",
      badgeTag: "ADDIS",
      level: 1,
      totalPoints: 1000,
      leaderName: "lili",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Filtered Kotlin query succeeds
  await assertSucceeds(
    aliceDb.collection("families").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Unfiltered query on top-level collection fails
  await assertFails(aliceDb.collection("families").get());

  // Non-member Bob cannot read Alice's family or post messages
  await assertFails(bobDb.collection("families").doc("fam_101").get());
  await assertFails(
    bobDb.collection("families").doc("fam_101").collection("messages").doc("fc_1").set({
      userId: BOB_UID,
      memberUids: [BOB_UID],
      senderName: "Bob",
      senderVipLevel: 1,
      text: "Intruder!",
      kind: "USER_CHAT",
      createdAt: past,
    })
  );

  // Alice posts family message and queries with memberUids filter
  await assertSucceeds(
    aliceDb.collection("families").doc("fam_101").collection("messages").doc("fc_1").set({
      userId: ALICE_UID,
      memberUids: [ALICE_UID],
      senderName: "lili",
      senderVipLevel: 3,
      text: "Welcome to Addis Legends!",
      kind: "USER_CHAT",
      createdAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("families").doc("fam_101").collection("messages")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
});
