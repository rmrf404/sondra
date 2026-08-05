import { onCall, HttpsError } from "firebase-functions/v2/https";
import { onSchedule } from "firebase-functions/v2/scheduler";
import { setGlobalOptions } from "firebase-functions/v2";
import * as admin from "firebase-admin";
import axios from "axios";
import { google } from "googleapis";

admin.initializeApp();
setGlobalOptions({ region: "us-central1" });

const FREE_TIER_LIMIT = 5;

/**
 * Returns the Deepgram API key to authenticated users.
 *
 * Store secrets via CLI before deploying:
 *   firebase functions:secrets:set DEEPGRAM_API_KEY
 *   firebase functions:secrets:set GEMINI_API_KEY
 *   firebase functions:secrets:set GOOGLE_PLAY_SERVICE_ACCOUNT_KEY
 */
export const getDeepgramToken = onCall(
  { secrets: ["DEEPGRAM_API_KEY"] },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Authentication required");
    }

    const apiKey = process.env.DEEPGRAM_API_KEY;
    if (!apiKey) {
      throw new HttpsError("internal", "Deepgram service not configured");
    }

    return { token: apiKey };
  }
);

/**
 * Proxies transcript summarization through Gemini 3 Flash (Preview).
 * Enforces free tier quota via Firestore transaction before calling Gemini.
 * The Gemini API key never leaves Google Cloud.
 */
export const generateSummary = onCall(
  { secrets: ["GEMINI_API_KEY"], timeoutSeconds: 60 },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Authentication required");
    }

    const uid = request.auth.uid;
    const db = admin.firestore();
    const userRef = db.collection("users").doc(uid);

    // Enforce quota via atomic Firestore transaction
    try {
      await db.runTransaction(async (tx) => {
        const userDoc = await tx.get(userRef);
        const data = userDoc.data() || {};
        const tier: string = data.subscriptionTier || "free";

        if (tier !== "pro") {
          const usageCount: number = data.aiUsageCount || 0;
          if (usageCount >= FREE_TIER_LIMIT) {
            throw new HttpsError(
              "resource-exhausted",
              `Free tier limit of ${FREE_TIER_LIMIT} AI analyses per month reached. Upgrade to Pro for unlimited access.`
            );
          }
          tx.set(userRef, { aiUsageCount: admin.firestore.FieldValue.increment(1) }, { merge: true });
        }
      });
    } catch (e) {
      if (e instanceof HttpsError) throw e;
      // Firestore error — fail open, allow the call
      console.error("Quota check failed, allowing call:", e);
    }

    const { transcript } = request.data as { transcript: string };
    if (!transcript || typeof transcript !== "string" || transcript.trim() === "") {
      throw new HttpsError("invalid-argument", "transcript must be a non-empty string");
    }

    const geminiApiKey = process.env.GEMINI_API_KEY;
    if (!geminiApiKey) {
      throw new HttpsError("internal", "Gemini service not configured");
    }

    const response = await axios.post(
      `https://generativelanguage.googleapis.com/v1beta/models/gemini-3-flash-preview:generateContent?key=${geminiApiKey}`,
      {
        systemInstruction: {
          parts: [{
            text: "You MUST write ALL output in the same language as the user's transcript. If the transcript is in Russian, every word in the summary, key points, and action items must be in Russian. If in Spanish, write in Spanish. Only use English if the transcript itself is in English. This rule overrides everything else."
          }]
        },
        contents: [{ parts: [{ text: buildPrompt(transcript) }] }],
        generationConfig: {
          temperature: 0.3,
        },
      }
    );

    const rawText: string =
      response.data?.candidates?.[0]?.content?.parts?.[0]?.text ?? "";

    const cleaned = rawText
      .replace(/```json\n?/g, "")
      .replace(/```\n?/g, "")
      .trim();

    try {
      return JSON.parse(cleaned);
    } catch {
      throw new HttpsError("internal", "Failed to parse Gemini response");
    }
  }
);

/**
 * Validates a Google Play purchase token, acknowledges it, and updates the user's
 * subscription fields in Firestore.
 *
 * Requires GOOGLE_PLAY_SERVICE_ACCOUNT_KEY secret and the androidpublisher API enabled.
 */
export const validatePurchase = onCall(
  { secrets: ["GOOGLE_PLAY_SERVICE_ACCOUNT_KEY"] },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Authentication required");
    }

    const { purchaseToken, productId } = request.data as {
      purchaseToken: string;
      productId: string;
    };

    if (!purchaseToken || !productId) {
      throw new HttpsError("invalid-argument", "purchaseToken and productId are required");
    }

    const serviceAccountKey = process.env.GOOGLE_PLAY_SERVICE_ACCOUNT_KEY;
    if (!serviceAccountKey) {
      throw new HttpsError("internal", "Play service account not configured");
    }

    const packageName = "com.lowbattery.sondra";
    const uid = request.auth.uid;
    const db = admin.firestore();

    let keyJson: any;
    try {
      keyJson = JSON.parse(serviceAccountKey);
    } catch {
      throw new HttpsError("internal", "Failed to initialize Play auth");
    }

    const auth = new google.auth.GoogleAuth({
      credentials: keyJson,
      scopes: ["https://www.googleapis.com/auth/androidpublisher"],
    });

    const androidPublisher = google.androidpublisher({ version: "v3", auth });

    let purchaseData: any;
    try {
      const res = await androidPublisher.purchases.subscriptions.get({
        packageName,
        subscriptionId: productId,
        token: purchaseToken,
      });
      purchaseData = res.data;
    } catch (e: any) {
      throw new HttpsError("not-found", `Purchase not found: ${e.message}`);
    }

    // Acknowledge if not yet acknowledged
    if (purchaseData.acknowledgementState === 0) {
      try {
        await androidPublisher.purchases.subscriptions.acknowledge({
          packageName,
          subscriptionId: productId,
          token: purchaseToken,
        });
      } catch {
        // Non-fatal — may already be acknowledged
      }
    }

    const expiryMs = parseInt(purchaseData.expiryTimeMillis || "0", 10);
    // paymentState 0 = payment pending / paused — treat as inactive
    const paymentState: number = purchaseData.paymentState ?? 1;
    const isActive = expiryMs > Date.now() && paymentState !== 0;

    await db.collection("users").doc(uid).set(
      {
        subscriptionTier: isActive ? "pro" : "free",
        subscriptionProduct: productId,
        subscriptionExpiresAt: isActive
          ? admin.firestore.Timestamp.fromMillis(expiryMs)
          : null,
        purchaseToken,
      },
      { merge: true }
    );

    const userDoc = await db.collection("users").doc(uid).get();
    const userData = userDoc.data() || {};

    return buildStatusResponse(userData, isActive ? "pro" : "free");
  }
);

/**
 * Returns the current subscription status and AI usage for the authenticated user.
 * Automatically downgrades to free if the stored subscription has expired.
 */
export const getSubscriptionStatus = onCall({}, async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication required");
  }

  const uid = request.auth.uid;
  const db = admin.firestore();
  const userRef = db.collection("users").doc(uid);
  const userDoc = await userRef.get();
  const data = userDoc.data() || {};
  let tier = data.subscriptionTier || "free";

  // If stored as pro but expiry has passed, downgrade immediately
  if (tier === "pro") {
    const expiresAtMs: number = data.subscriptionExpiresAt?.toMillis?.() ?? 0;
    if (expiresAtMs > 0 && expiresAtMs < Date.now()) {
      tier = "free";
      userRef.set({ subscriptionTier: "free" }, { merge: true }).catch(() => {});
    }
  }

  return buildStatusResponse(data, tier);
});

/**
 * Downgrades expired pro subscriptions to free every day at 01:00 UTC.
 * Catches users whose subscriptionExpiresAt has passed but tier was never updated
 * (e.g. cancelled subscriptions, pauses, or lapses while the app was closed).
 */
export const checkExpiredSubscriptions = onSchedule("0 1 * * *", async () => {
  const db = admin.firestore();
  const now = admin.firestore.Timestamp.now();

  const expiredSnap = await db.collection("users")
    .where("subscriptionTier", "==", "pro")
    .where("subscriptionExpiresAt", "<", now)
    .get();

  if (expiredSnap.empty) return;

  const batch = db.batch();
  expiredSnap.docs.forEach((doc) => {
    batch.set(doc.ref, { subscriptionTier: "free" }, { merge: true });
  });
  await batch.commit();
  console.log(`Downgraded ${expiredSnap.size} expired subscriptions`);
});

/**
 * Resets monthly AI usage counters for all users on the 1st of each month.
 */
export const resetMonthlyUsage = onSchedule("0 0 1 * *", async () => {
  const db = admin.firestore();
  const now = new Date();
  const currentMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}`;
  const nextReset = new Date(now.getFullYear(), now.getMonth() + 1, 1);

  const usersSnapshot = await db.collection("users").get();
  const batch = db.batch();

  usersSnapshot.docs.forEach((doc) => {
    const data = doc.data();
    if (data.aiUsageMonth !== currentMonth) {
      batch.set(
        doc.ref,
        {
          aiUsageCount: 0,
          aiUsageMonth: currentMonth,
          aiUsageResetAt: admin.firestore.Timestamp.fromDate(nextReset),
        },
        { merge: true }
      );
    }
  });

  await batch.commit();
  console.log(`Reset monthly usage for ${usersSnapshot.size} users`);
});

/**
 * Deletes all Firestore data and the Firebase Auth account for the authenticated user.
 */
export const deleteUserData = onCall({}, async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication required");
  }

  const uid = request.auth.uid;
  const db = admin.firestore();

  const recordingsSnap = await db.collection("users").doc(uid).collection("recordings").get();

  const subcollections = ["segments", "summary", "actionItems", "marks"];
  const allDocs: admin.firestore.DocumentReference[] = [];

  for (const recDoc of recordingsSnap.docs) {
    allDocs.push(recDoc.ref);
    for (const sub of subcollections) {
      const subSnap = await recDoc.ref.collection(sub).get();
      subSnap.docs.forEach((d) => allDocs.push(d.ref));
    }
  }

  allDocs.push(db.collection("users").doc(uid));

  // Batch delete in chunks of 500
  for (let i = 0; i < allDocs.length; i += 500) {
    const batch = db.batch();
    allDocs.slice(i, i + 500).forEach((ref) => batch.delete(ref));
    await batch.commit();
  }

  await admin.auth().deleteUser(uid);

  return { success: true };
});

/**
 * Saves a user-submitted issue report to the top-level `reports` collection.
 */
export const submitReport = onCall({}, async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication required");
  }

  const { recordingId, reportType, notes } = request.data as {
    recordingId: string;
    reportType: string;
    notes: string;
  };

  if (!recordingId || typeof recordingId !== "string" || recordingId.trim() === "") {
    throw new HttpsError("invalid-argument", "recordingId must be a non-empty string");
  }

  const validTypes = ["TRANSCRIPT", "SUMMARY", "OTHER"];
  if (!validTypes.includes(reportType)) {
    throw new HttpsError("invalid-argument", "reportType must be TRANSCRIPT, SUMMARY, or OTHER");
  }

  const db = admin.firestore();
  await db.collection("reports").add({
    userId: request.auth.uid,
    recordingId: recordingId.trim(),
    reportType,
    notes: notes || "",
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  return { success: true };
});

function buildStatusResponse(data: Record<string, any>, tier: string) {
  return {
    tier,
    aiUsageCount: data.aiUsageCount || 0,
    aiUsageLimit: FREE_TIER_LIMIT,
    productId: data.subscriptionProduct || null,
    expiresAt: data.subscriptionExpiresAt?.toMillis?.() || null,
  };
}

function buildPrompt(transcript: string): string {
  return `Analyze this transcript. Write the summary, key points, and action items in the SAME LANGUAGE as the transcript.

ACTION ITEMS definition: Only include explicit tasks, commitments, or to-dos that someone actually agreed to do. Examples: "call John on Monday", "buy groceries", "learn 20 new words", "send the report by Friday". Do NOT include general discussion topics, things mentioned as context, or things the speakers were just talking about. If no real action items were mentioned, return an empty array [].

Respond with ONLY a JSON object in this exact format (no markdown, no extra text):
{"summary":"...","keyPoints":["...","..."],"actionItems":["...","..."]}

Transcript:
${transcript}`;
}
