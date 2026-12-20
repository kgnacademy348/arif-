const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "principal_kgm_1";
const OTHER_UID = "other_user_2";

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

const ts = () => new Date(Date.now() - 2000);

test("Unauthenticated users cannot read or write any KGM Academy collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ADMIN_UID).collection("students").get());
  await assertFails(db.collection("users").doc(ADMIN_UID).collection("payments").get());
  await assertFails(
    db.collection("users").doc(ADMIN_UID).collection("students").doc("st_1").set({
      admissionNo: "KGM001",
      name: "Aarav Kumar",
      fatherName: "Rajesh Kumar",
      className: "Class 10",
      section: "A",
      rollNo: 1,
      monthlyFee: 1200,
      status: "ACTIVE",
      createdAt: ts(),
      updatedAt: ts(),
    })
  );
});

test("Cross-user isolation: another user cannot read or modify principal data", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const now = ts();

  await assertSucceeds(
    adminDb.collection("users").doc(ADMIN_UID).collection("students").doc("st_1").set({
      admissionNo: "KGM001",
      name: "Ananya Verma",
      fatherName: "Sunil Verma",
      className: "Class 9",
      section: "A",
      rollNo: 1,
      phone: "9876543210",
      address: "Nawagarh, Ramgarh",
      dob: "14/08/2012",
      bloodGroup: "O+",
      monthlyFee: 1500,
      examRollNo: "EX901",
      examCenter: "KGM Academy Main Campus",
      status: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("students").get());
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("students").doc("st_1").get());
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("students").doc("st_1").update({ name: "Tampered" }));
  await assertFails(otherDb.collection("users").doc(ADMIN_UID).collection("students").doc("st_1").delete());
});

test("SchoolProfile create, update, and future timestamp / ghost field rejection", async () => {
  const db = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const ref = db.collection("users").doc(ADMIN_UID).collection("schoolProfile").doc("main");
  const now = ts();

  await assertSucceeds(ref.set({
    schoolName: "KGM Academy",
    schoolNameHi: "केजीएम एकेडमी",
    addressEn: "Bidma Bhandandi, P.O. Nawagarh, P.S. Ramgarh, Ramgarh, Jharkhand",
    addressHi: "बिडमा भंडंडी, पोस्ट ऑफिस नावागढ़, पुलिस स्टेशन रामगढ़, रामगढ़, झारखंड",
    phone: "9876500000",
    email: "kgmacademy@example.com",
    principalName: "Principal",
    session: "2026-27",
    affiliationNote: "Ramgarh, Jharkhand",
    preferredLang: "EN",
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(ref.update({
    preferredLang: "HI",
    updatedAt: new Date(Date.now() - 1000),
  }));

  await assertFails(ref.update({
    createdAt: new Date(Date.now() - 500),
    updatedAt: new Date(Date.now() - 500),
  }));

  await assertFails(ref.update({
    preferredLang: "EN",
    ghostField: true,
    updatedAt: new Date(Date.now() - 1000),
  }));

  await assertFails(ref.update({
    preferredLang: "EN",
    updatedAt: new Date(Date.now() + 60000),
  }));
});

test("Student rejects @DocumentId 'id' field in body and invalid roll numbers", async () => {
  const db = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const col = db.collection("users").doc(ADMIN_UID).collection("students");
  const now = ts();

  await assertFails(col.doc("bad_1").set({
    id: "bad_1",
    admissionNo: "KGM002",
    name: "Invalid",
    fatherName: "Parent",
    className: "Class 5",
    section: "A",
    rollNo: 2,
    monthlyFee: 800,
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  }));

  await assertFails(col.doc("bad_2").set({
    admissionNo: "KGM003",
    name: "Bad Roll",
    fatherName: "Parent",
    className: "Class 5",
    section: "A",
    rollNo: 0,
    monthlyFee: 800,
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  }));
});

test("Attendance, Result, Timetable, and Schedule CRUD, validation bounds, and /payments denial", async () => {
  const db = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const userRef = db.collection("users").doc(ADMIN_UID);
  const now = ts();

  // Removed /payments collection must be denied even for authenticated owner
  await assertFails(userRef.collection("payments").get());
  await assertFails(userRef.collection("payments").doc("pay_1").set({
    studentId: "st_1",
    studentName: "Ananya Verma",
    className: "Class 9",
    receiptNo: "RCP-1001",
    feeType: "TUITION",
    monthLabel: "December 2026",
    amount: 1500,
    paidAmount: 1500,
    status: "PAID",
    paymentMode: "UPI",
    paymentDate: "20 Dec 2026",
    note: "Paid on time",
    createdAt: now,
    updatedAt: now,
  }));

  // Attendance valid + update
  const attRef = userRef.collection("attendance").doc("2026-12-20_st_1");
  await assertSucceeds(attRef.set({
    dateKey: "2026-12-20",
    studentId: "st_1",
    studentName: "Ananya Verma",
    className: "Class 9",
    rollNo: 1,
    status: "PRESENT",
    createdAt: now,
    updatedAt: now,
  }));
  await assertSucceeds(attRef.update({
    status: "LATE",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Result valid & marksObtained <= maxMarks
  await assertSucceeds(userRef.collection("results").doc("res_1").set({
    studentId: "st_1",
    studentName: "Ananya Verma",
    className: "Class 9",
    rollNo: 1,
    examName: "Half-Yearly 2026",
    subject: "Mathematics",
    marksObtained: 94,
    maxMarks: 100,
    grade: "A+",
    remarks: "Excellent",
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(userRef.collection("results").doc("res_bad").set({
    studentId: "st_1",
    studentName: "Ananya Verma",
    className: "Class 9",
    rollNo: 1,
    examName: "Half-Yearly 2026",
    subject: "Mathematics",
    marksObtained: 105,
    maxMarks: 100,
    grade: "A+",
    createdAt: now,
    updatedAt: now,
  }));

  // Timetable valid
  await assertSucceeds(userRef.collection("timetable").doc("tt_1").set({
    className: "Class 9",
    dayOfWeek: "MON",
    periodNo: 1,
    startTime: "08:30 AM",
    endTime: "09:15 AM",
    subject: "Science",
    teacherName: "Mr. Sharma",
    room: "Room 102",
    createdAt: now,
    updatedAt: now,
  }));

  // Schedule valid
  await assertSucceeds(userRef.collection("schedules").doc("sch_1").set({
    title: "Annual Exam 2027",
    category: "EXAM",
    dateLabel: "15 Feb 2027",
    timeLabel: "09:30 AM - 12:30 PM",
    targetClass: "All Classes",
    description: "Admit cards mandatory.",
    createdAt: now,
    updatedAt: now,
  }));

  // Empty list queries must succeed for owner
  await assertSucceeds(userRef.collection("attendance").get());
  await assertSucceeds(userRef.collection("results").get());
  await assertSucceeds(userRef.collection("timetable").get());
  await assertSucceeds(userRef.collection("schedules").get());
});
