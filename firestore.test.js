const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const CAROL_UID = "carol_uid_003";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function futureDate(msAhead = 3600_000) {
  return new Date(Date.now() + msAhead);
}

function validUserProfile(uid, overrides = {}) {
  const now = pastDate(2000);
  return {
    userId: uid,
    displayName: "Safe User",
    email: "alice@example.com",
    preferredLanguage: "en",
    themeMode: "system",
    onboardingCompleted: true,
    notifyFamilyInvites: true,
    notifyFamilyAlerts: true,
    notifyLearningReminders: false,
    notifyProductUpdates: false,
    consentSaveScanMetadata: true,
    consentCloudAiAnalysis: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

// ---------------------------------------------------------------------------
// 1. Unauthenticated Denials
// ---------------------------------------------------------------------------
test("Unauthenticated users cannot read or write any private user or family data", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();

  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID))
  );
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).collection("checks").get()
  );
  await assertFails(unauth.collection("families").doc("fam_1").get());
  await assertFails(unauth.collection("families").get());
});

// ---------------------------------------------------------------------------
// 2. Private User Profile & Anti-Update-Gap / Shadow Field Tests
// ---------------------------------------------------------------------------
test("User profile: owner create, partial update, cross-user denial, shadow field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  // Valid create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID))
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Asha Sharma",
      preferredLanguage: "hi",
      updatedAt: pastDate(500),
    })
  );

  // Reject listing /users (PII protection)
  await assertFails(aliceDb.collection("users").get());

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: pastDate(500),
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: futureDate(60_000),
    })
  );
});

// ---------------------------------------------------------------------------
// 3. Privacy-Conscious Scan Metadata (checks) — Never stores raw message text
// ---------------------------------------------------------------------------
test("User checks: valid metadata create/list/delete; rawMessage field rejected; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const checksRef = aliceDb.collection("users").doc(ALICE_UID).collection("checks");

  // Valid metadata write (no @DocumentId `id`, no raw message text)
  await assertSucceeds(
    checksRef.doc("chk_001").set({
      category: "STRONG_WARNING_SIGNS",
      detectedIndicatorTypes: ["OTP_REQUEST", "URGENCY_PRESSURE"],
      sourceType: "MESSAGE",
      language: "en",
      analysisMode: "LOCAL",
      title: "Message Check",
      createdAt: pastDate(1000),
    })
  );

  // Owner list succeeds
  await assertSucceeds(checksRef.get());

  // Cross-user list & get fail
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("checks").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("checks").doc("chk_001").get()
  );

  // Reject rawMessage or unexpected field
  await assertFails(
    checksRef.doc("chk_002").set({
      category: "PAUSE_AND_VERIFY",
      detectedIndicatorTypes: ["SUSPICIOUS_LINK"],
      sourceType: "LINK",
      language: "en",
      analysisMode: "LOCAL",
      rawMessage: "Secret OTP 123456",
      createdAt: pastDate(1000),
    })
  );

  // Reject invalid assessment category (e.g. "SAFE")
  await assertFails(
    checksRef.doc("chk_003").set({
      category: "SAFE_100_PERCENT",
      detectedIndicatorTypes: [],
      sourceType: "MESSAGE",
      language: "en",
      analysisMode: "LOCAL",
      createdAt: pastDate(1000),
    })
  );

  // Owner can delete history item
  await assertSucceeds(checksRef.doc("chk_001").delete());
});

// ---------------------------------------------------------------------------
// 4. Trusted Contacts, Learning Progress, Settings
// ---------------------------------------------------------------------------
test("Trusted contacts, learning progress, and settings enforce owner isolation and schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(2000);

  // Trusted contact
  const contactRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("trustedContacts")
    .doc("tc_1");

  await assertSucceeds(
    contactRef.set({
      displayName: "Rohan",
      relationship: "Son",
      contactInfo: "+91-9800000000",
      shareEmergencyAlerts: true,
      shareScamWarnings: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    contactRef.update({
      shareScamWarnings: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("trustedContacts")
      .doc("tc_1")
      .get()
  );

  // Learning progress
  const progressRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("learningProgress")
    .doc("mod_otp_upi");

  await assertSucceeds(
    progressRef.set({
      moduleId: "mod_otp_upi",
      completionStatus: "COMPLETED",
      progress: 100,
      quizScore: 100,
      completedAt: now,
      updatedAt: now,
    })
  );
  // Reject mismatched moduleId
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("learningProgress")
      .doc("mod_links")
      .set({
        moduleId: "wrong_id",
        completionStatus: "IN_PROGRESS",
        progress: 50,
        updatedAt: now,
      })
  );

  // Settings
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("settings")
      .doc("preferences")
      .set({
        language: "mr",
        theme: "dark",
        notifyFamilyInvites: true,
        notifyFamilyAlerts: true,
        notifyLearningReminders: false,
        notifyProductUpdates: false,
        consentSaveMetadata: true,
        consentAiExplainer: false,
        updatedAt: now,
      })
  );
});

// ---------------------------------------------------------------------------
// 5. Family Circle: Consent, Verified Invitations, Anti-Privilege-Escalation
// ---------------------------------------------------------------------------
test("Family Circle: creation, verified invitation acceptance, consent enforcement, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const bobUnverifiedDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: false,
  }).firestore();
  const carolDb = testEnv.authenticatedContext(CAROL_UID, {
    email: "carol@example.com",
    email_verified: true,
  }).firestore();

  const now = pastDate(2000);
  const famRef = aliceDb.collection("families").doc("fam_sharma");

  // 1. Alice creates Family + own ADMIN member doc in an atomic batch
  const createBatch = aliceDb.batch();
  createBatch.set(famRef, {
    name: "Sharma Family",
    createdBy: ALICE_UID,
    memberUids: [ALICE_UID],
    adminUids: [ALICE_UID],
    createdAt: now,
    updatedAt: now,
  });
  createBatch.set(famRef.collection("members").doc(ALICE_UID), {
    uid: ALICE_UID,
    displayName: "Alice",
    role: "ADMIN",
    membershipStatus: "ACTIVE",
    shareAlertsEnabled: false,
    shareEmergencyStatus: false,
    joinedAt: now,
    updatedAt: now,
  });
  await assertSucceeds(createBatch.commit());

  // 2. Filtered family list succeeds for Alice, unfiltered fails
  await assertSucceeds(
    aliceDb.collection("families").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("families").get());

  // 3. Non-member Carol cannot read family or members
  await assertFails(carolDb.collection("families").doc("fam_sharma").get());
  await assertFails(
    carolDb.collection("families").doc("fam_sharma").collection("members").doc(ALICE_UID).get()
  );

  // 4. Alice invites Bob (verified email bob@example.com)
  const inviteRef = famRef.collection("invitations").doc("inv_001");
  await assertSucceeds(
    inviteRef.set({
      familyId: "fam_sharma",
      familyName: "Sharma Family",
      invitedByUid: ALICE_UID,
      invitedByName: "Alice",
      inviteeEmail: "bob@example.com",
      status: "PENDING",
      expiresAt: futureDate(86400_000),
      createdAt: now,
      updatedAt: now,
    })
  );

  // 5. Email spoofing check: unverified bob@example.com CANNOT read invitation
  await assertFails(
    bobUnverifiedDb
      .collection("families")
      .doc("fam_sharma")
      .collection("invitations")
      .doc("inv_001")
      .get()
  );

  // 6. Carol cannot read Bob's invitation
  await assertFails(
    carolDb
      .collection("families")
      .doc("fam_sharma")
      .collection("invitations")
      .doc("inv_001")
      .get()
  );

  // 7. Bob cannot grant himself ADMIN role while accepting invitation
  const badJoinBatch = bobDb.batch();
  badJoinBatch.update(
    bobDb.collection("families").doc("fam_sharma").collection("invitations").doc("inv_001"),
    { status: "ACCEPTED", updatedAt: pastDate(500) }
  );
  badJoinBatch.set(
    bobDb.collection("families").doc("fam_sharma").collection("members").doc(BOB_UID),
    {
      uid: BOB_UID,
      displayName: "Bob",
      role: "ADMIN", // Forbidden!
      membershipStatus: "ACTIVE",
      shareAlertsEnabled: false,
      shareEmergencyStatus: false,
      joinedAt: pastDate(500),
      updatedAt: pastDate(500),
    }
  );
  badJoinBatch.update(bobDb.collection("families").doc("fam_sharma"), {
    memberUids: [ALICE_UID, BOB_UID],
    lastAcceptedInvitationId: "inv_001",
    updatedAt: pastDate(500),
  });
  await assertFails(badJoinBatch.commit());

  // 8. Bob accepts invitation legitimately as MEMBER with privacy-by-default (sharing OFF)
  const goodJoinBatch = bobDb.batch();
  goodJoinBatch.update(
    bobDb.collection("families").doc("fam_sharma").collection("invitations").doc("inv_001"),
    { status: "ACCEPTED", updatedAt: pastDate(500) }
  );
  goodJoinBatch.set(
    bobDb.collection("families").doc("fam_sharma").collection("members").doc(BOB_UID),
    {
      uid: BOB_UID,
      displayName: "Bob",
      role: "MEMBER",
      membershipStatus: "ACTIVE",
      shareAlertsEnabled: false,
      shareEmergencyStatus: false,
      joinedAt: pastDate(500),
      updatedAt: pastDate(500),
    }
  );
  goodJoinBatch.update(bobDb.collection("families").doc("fam_sharma"), {
    memberUids: [ALICE_UID, BOB_UID],
    lastAcceptedInvitationId: "inv_001",
    updatedAt: pastDate(500),
  });
  await assertSucceeds(goodJoinBatch.commit());

  // 9. Terminal state lock: ACCEPTED invitation cannot be altered back to PENDING
  await assertFails(
    aliceDb
      .collection("families")
      .doc("fam_sharma")
      .collection("invitations")
      .doc("inv_001")
      .update({ status: "REVOKED", updatedAt: pastDate(200) })
  );

  // 10. Alice (admin) CANNOT change Bob's sharing permissions!
  await assertFails(
    aliceDb
      .collection("families")
      .doc("fam_sharma")
      .collection("members")
      .doc(BOB_UID)
      .update({ shareAlertsEnabled: true, updatedAt: pastDate(200) })
  );

  // 11. Bob CANNOT post a family alert while shareAlertsEnabled == false!
  await assertFails(
    bobDb
      .collection("families")
      .doc("fam_sharma")
      .collection("alerts")
      .doc("alert_1")
      .set({
        familyId: "fam_sharma",
        authorUid: BOB_UID,
        authorName: "Bob",
        category: "STRONG_WARNING_SIGNS",
        summary: "Received a suspicious KYC link warning.",
        visibleToUids: [ALICE_UID, BOB_UID],
        createdAt: pastDate(200),
      })
  );

  // 12. Bob enables his own shareAlertsEnabled consent, then posts a safe alert
  await assertSucceeds(
    bobDb
      .collection("families")
      .doc("fam_sharma")
      .collection("members")
      .doc(BOB_UID)
      .update({ shareAlertsEnabled: true, updatedAt: pastDate(200) })
  );

  await assertSucceeds(
    bobDb
      .collection("families")
      .doc("fam_sharma")
      .collection("alerts")
      .doc("alert_1")
      .set({
        familyId: "fam_sharma",
        authorUid: BOB_UID,
        authorName: "Bob",
        category: "STRONG_WARNING_SIGNS",
        summary: "Received a suspicious KYC message asking for an OTP.",
        visibleToUids: [ALICE_UID, BOB_UID],
        createdAt: pastDate(100),
      })
  );

  // 13. Alice can read alerts via filtered query; Carol cannot read alert_1 or run unfiltered query
  const aliceAlerts = await assertSucceeds(
    aliceDb
      .collection("families")
      .doc("fam_sharma")
      .collection("alerts")
      .where("visibleToUids", "array-contains", ALICE_UID)
      .get()
  );
  if (aliceAlerts.size !== 1) {
    throw new Error(`Expected 1 alert for Alice, got ${aliceAlerts.size}`);
  }
  await assertFails(
    carolDb
      .collection("families")
      .doc("fam_sharma")
      .collection("alerts")
      .doc("alert_1")
      .get()
  );
  await assertFails(
    carolDb
      .collection("families")
      .doc("fam_sharma")
      .collection("alerts")
      .get()
  );
  const carolFiltered = await assertSucceeds(
    carolDb
      .collection("families")
      .doc("fam_sharma")
      .collection("alerts")
      .where("visibleToUids", "array-contains", CAROL_UID)
      .get()
  );
  if (!carolFiltered.empty) {
    throw new Error("Carol must not receive any alerts from a family she does not belong to");
  }
});
