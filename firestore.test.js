const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const HOST_UID = "host_arhman_123";
const GUEST_UID = "guest_rival_456";
const INTRUDER_UID = "intruder_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validRoomPayload(roomCode, hostId, now) {
  return {
    roomCode,
    hostId,
    hostName: "Arhman",
    hostCharacterId: "arhman_supreme",
    hostHp: 1000,
    hostAction: "ready",
    guestId: "",
    guestName: "",
    guestCharacterId: "",
    guestHp: 1000,
    guestAction: "",
    memberUids: [hostId],
    status: "waiting",
    winnerId: "",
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write battle rooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("battle_rooms").doc("ANM123").get());
  await assertFails(unauthDb.collection("battle_rooms").doc("ANM123").set(validRoomPayload("ANM123", HOST_UID, past)));
});

test("Full 2-device match lifecycle: create, join, attack, finish, lock", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const guestDb = testEnv.authenticatedContext(GUEST_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(INTRUDER_UID).firestore();
  const t0 = new Date(Date.now() - 5000);
  const t1 = new Date(Date.now() - 3000);
  const t2 = new Date(Date.now() - 2000);
  const t3 = new Date(Date.now() - 1000);

  // Host creates waiting room
  await assertSucceeds(hostDb.collection("battle_rooms").doc("GTA6AN").set(validRoomPayload("GTA6AN", HOST_UID, t0)));

  // Reject ghost field / invalid room code
  await assertFails(
    hostDb.collection("battle_rooms").doc("BAD!").set(validRoomPayload("BAD!", HOST_UID, t0))
  );
  await assertFails(
    hostDb.collection("battle_rooms").doc("GHOST1").set({
      ...validRoomPayload("GHOST1", HOST_UID, t0),
      isAdmin: true,
    })
  );

  // Guest joins room
  await assertSucceeds(guestDb.collection("battle_rooms").doc("GTA6AN").get());
  await assertSucceeds(
    guestDb.collection("battle_rooms").doc("GTA6AN").update({
      guestId: GUEST_UID,
      guestName: "Rival",
      guestCharacterId: "sayid_shadow",
      guestHp: 1000,
      guestAction: "ready",
      memberUids: [HOST_UID, GUEST_UID],
      status: "active",
      updatedAt: t1,
    })
  );

  // Intruder cannot read or attack active room
  await assertFails(intruderDb.collection("battle_rooms").doc("GTA6AN").get());
  await assertFails(
    intruderDb.collection("battle_rooms").doc("GTA6AN").update({
      guestHp: 0,
      hostAction: "cheat",
      status: "finished",
      winnerId: INTRUDER_UID,
      updatedAt: t2,
    })
  );

  // Host attacks guest
  await assertSucceeds(
    hostDb.collection("battle_rooms").doc("GTA6AN").update({
      guestHp: 620,
      hostAction: "sovereign_slash",
      updatedAt: t2,
    })
  );

  // Guest attacks host
  await assertSucceeds(
    guestDb.collection("battle_rooms").doc("GTA6AN").update({
      hostHp: 780,
      guestAction: "void_pierce",
      updatedAt: t2,
    })
  );

  // Host finishes match
  await assertSucceeds(
    hostDb.collection("battle_rooms").doc("GTA6AN").update({
      guestHp: 0,
      hostAction: "arhman_domain",
      status: "finished",
      winnerId: HOST_UID,
      updatedAt: t3,
    })
  );

  // Terminal state is locked against subsequent edits
  await assertFails(
    guestDb.collection("battle_rooms").doc("GTA6AN").update({
      hostHp: 0,
      guestAction: "late_hit",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("List query alignment: scoped arrayContains succeeds; unfiltered list fails", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const past = new Date(Date.now() - 3000);
  await assertSucceeds(hostDb.collection("battle_rooms").doc("ROOM99").set(validRoomPayload("ROOM99", HOST_UID, past)));

  await assertSucceeds(
    hostDb.collection("battle_rooms").where("memberUids", "array-contains", HOST_UID).get()
  );
  await assertFails(hostDb.collection("battle_rooms").get());
});
