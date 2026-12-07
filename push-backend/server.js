const fs = require("fs");
const path = require("path");
const express = require("express");
const { initializeApp, cert, applicationDefault } = require("firebase-admin/app");
const { getDatabase } = require("firebase-admin/database");
const { getMessaging } = require("firebase-admin/messaging");
const { getFirestore } = require("firebase-admin/firestore");
const { newActivityTitles } = require("./activity-watcher");
const { participantsByActivity, findNewJoins, findLeaves, userIdFromKey } = require("./join-watcher");

const KEY_PATH = path.join(__dirname, "serviceAccountKey.json");
const DATABASE_URL =
  process.env.DATABASE_URL || "https://breaku-ucb-default-rtdb.firebaseio.com";
const CHANNEL_ID = "notificaciones_generales";
const JOIN_NOTIFICATION = {
  titulo: "Nueva persona en tu actividad",
  contenido: "Alguien se unió a tu actividad social",
  icono: "ic_dialog_info",
};
const LEAVE_NOTIFICATION = {
  titulo: "Alguien salió de tu actividad",
  contenido: "Una persona dejó tu actividad social",
  icono: "ic_dialog_info",
};
const NEW_ACTIVITY_NOTIFICATION = {
  titulo: "Nueva actividad en Social",
  icono: "ic_dialog_info",
};
const INVALID_TOKEN_CODES = [
  "messaging/registration-token-not-registered",
  "messaging/invalid-registration-token",
];

const credential = fs.existsSync(KEY_PATH)
  ? cert(JSON.parse(fs.readFileSync(KEY_PATH, "utf8")))
  : applicationDefault();

initializeApp({ credential, databaseURL: DATABASE_URL });

const db = getDatabase();
const messaging = getMessaging();
const app = express();
app.use(express.json());

async function readTokens(userId) {
  const snapshot = await db.ref("device_tokens").once("value");
  const tokens = [];
  snapshot.forEach((child) => {
    const value = child.val() || {};
    if (userId === undefined || value.userId === String(userId)) {
      tokens.push(child.key);
    }
  });
  return tokens;
}

async function deliver(tokens, { titulo, contenido, icono }) {
  const iconName = icono || "";
  const response = await messaging.sendEachForMulticast({
    tokens,
    notification: { title: titulo, body: contenido },
    data: { titulo, contenido, icono: iconName },
    android: {
      priority: "high",
      notification: {
        channelId: CHANNEL_ID,
        ...(iconName ? { icon: iconName } : {}),
      },
    },
  });

  const removals = [];
  response.responses.forEach((result, index) => {
    if (!result.success && result.error && INVALID_TOKEN_CODES.includes(result.error.code)) {
      removals.push(db.ref("device_tokens/" + tokens[index]).remove());
    }
  });
  await Promise.all(removals);

  return {
    enviados: response.successCount,
    fallidos: response.failureCount,
    eliminados: removals.length,
  };
}

function missingFields(body, required) {
  return required.filter((field) => !body[field]);
}

app.get("/health", (req, res) => {
  res.json({ ok: true });
});

app.post("/send", async (req, res) => {
  const body = req.body || {};
  const missing = missingFields(body, ["titulo", "contenido"]);
  if (missing.length > 0) {
    return res.status(400).json({ error: "Faltan campos: " + missing.join(", ") });
  }

  try {
    const tokens = await readTokens();
    if (tokens.length === 0) {
      return res.status(404).json({ error: "No hay dispositivos registrados" });
    }
    res.json(await deliver(tokens, body));
  } catch (error) {
    console.error(error);
    res.status(500).json({ error: error.message });
  }
});

app.post("/send-to-user", async (req, res) => {
  const body = req.body || {};
  const missing = missingFields(body, ["userId", "titulo", "contenido"]);
  if (missing.length > 0) {
    return res.status(400).json({ error: "Faltan campos: " + missing.join(", ") });
  }

  try {
    const tokens = await readTokens(body.userId);
    if (tokens.length === 0) {
      return res.status(404).json({ error: "El usuario no tiene dispositivos registrados" });
    }
    res.json(await deliver(tokens, body));
  } catch (error) {
    console.error(error);
    res.status(500).json({ error: error.message });
  }
});

async function notifyRecipient(activityId, key, notification) {
  const userId = userIdFromKey(key);
  if (!userId) {
    return;
  }
  const tokens = await readTokens(userId);
  if (tokens.length === 0) {
    return;
  }
  const result = await deliver(tokens, notification);
  console.log("Actividad " + activityId + " -> " + userId + ": " + JSON.stringify(result));
}

function watchActivityJoins() {
  let previous = null;
  db.ref("activities_live").on(
    "value",
    async (snapshot) => {
      const current = participantsByActivity(snapshot.val());
      const events = previous
        ? [
            ...findNewJoins(previous, current).map((join) => ({ ...join, notification: JOIN_NOTIFICATION })),
            ...findLeaves(previous, current).map((leave) => ({ ...leave, notification: LEAVE_NOTIFICATION })),
          ]
        : [];
      previous = current;
      for (const { activityId, recipients, notification } of events) {
        for (const key of recipients) {
          try {
            await notifyRecipient(activityId, key, notification);
          } catch (error) {
            console.error(error.message);
          }
        }
      }
    },
    (error) => console.error(error.message),
  );
}

function watchNewActivities() {
  let initialLoad = true;
  getFirestore()
    .collection("activities")
    .onSnapshot(
      async (snapshot) => {
        if (initialLoad) {
          initialLoad = false;
          return;
        }
        const changes = snapshot.docChanges().map((change) => ({ type: change.type, data: change.doc.data() }));
        for (const title of newActivityTitles(changes)) {
          try {
            const tokens = await readTokens();
            if (tokens.length > 0) {
              const result = await deliver(tokens, {
                ...NEW_ACTIVITY_NOTIFICATION,
                contenido: title || "Hay una actividad nueva",
              });
              console.log("Nueva actividad -> todos: " + JSON.stringify(result));
            }
          } catch (error) {
            console.error(error.message);
          }
        }
      },
      (error) => console.error(error.message),
    );
}

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log("Backend de push escuchando en http://localhost:" + PORT);
  watchActivityJoins();
  watchNewActivities();
});
