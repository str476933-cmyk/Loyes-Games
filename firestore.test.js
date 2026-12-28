const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated access denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("records").get());
  await assertFails(unauth.collection("rooms").doc("ABC123").get());
  await assertFails(unauth.collection("rooms").get());
});

test("User profile isolation and partial update", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد",
      totalScore: 500,
      gamesPlayed: 5,
      onlineWins: 1,
      favoriteCount: 3,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({ totalScore: 9999, updatedAt: new Date(Date.now() - 500) })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      totalScore: 800,
      gamesPlayed: 6,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد",
      totalScore: 0,
      gamesPlayed: 0,
      onlineWins: 0,
      favoriteCount: 0,
      isAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User game records subcollection enforces wildcard ownership", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("records").doc("snake_1").set({
      userId: ALICE_UID,
      gameId: "snake_1",
      bestScore: 1200,
      stars: 3,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("records").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("records").get());
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("records").doc("snake_2").set({
      userId: ALICE_UID,
      gameId: "snake_2",
      bestScore: 100,
      stars: 5, // exceeds max 3
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Online room create, join, move, finish, rematch, and isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const roomRef = (db) => db.collection("rooms").doc("K7M4P2");

  // Host creates room
  await assertSucceeds(
    roomRef(alice).set({
      roomCode: "K7M4P2",
      gameType: "TIC_TAC_TOE",
      hostUid: ALICE_UID,
      hostName: "أحمد",
      guestUid: "",
      guestName: "",
      memberUids: [ALICE_UID],
      boardState: ".........",
      turnUid: ALICE_UID,
      status: "waiting",
      winnerUid: "",
      hostReactionMs: 0,
      guestReactionMs: 0,
      roundNumber: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Guest can get waiting room by exact code
  await assertSucceeds(roomRef(bob).get());
  // Unfiltered list fails
  await assertFails(bob.collection("rooms").get());
  // Filtered host list succeeds
  await assertSucceeds(alice.collection("rooms").where("memberUids", "array-contains", ALICE_UID).get());

  // Guest joins room
  await assertSucceeds(
    roomRef(bob).update({
      guestUid: BOB_UID,
      guestName: "سالم",
      memberUids: [ALICE_UID, BOB_UID],
      status: "playing",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Outsider Charlie cannot read playing room
  await assertFails(roomRef(charlie).get());

  // Host submits move
  await assertSucceeds(
    roomRef(alice).update({
      boardState: "X........",
      turnUid: BOB_UID,
      status: "playing",
      winnerUid: "",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Host finishes match
  await assertSucceeds(
    roomRef(alice).update({
      boardState: "XXXOO....",
      turnUid: "",
      status: "finished",
      winnerUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Move on finished room denied (terminal state lock)
  await assertFails(
    roomRef(bob).update({
      boardState: "XXXOOO...",
      turnUid: ALICE_UID,
      status: "playing",
      winnerUid: "",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Rematch succeeds with roundNumber + 1
  await assertSucceeds(
    roomRef(bob).update({
      boardState: ".........",
      turnUid: BOB_UID,
      status: "playing",
      winnerUid: "",
      hostReactionMs: 0,
      guestReactionMs: 0,
      roundNumber: 2,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Only host can delete room
  await assertFails(roomRef(bob).delete());
  await assertSucceeds(roomRef(alice).delete());
});
