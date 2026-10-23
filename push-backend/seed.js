const fs = require("fs");
const path = require("path");
const { initializeApp, cert, applicationDefault } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");

const KEY_PATH = path.join(__dirname, "serviceAccountKey.json");
const SEED_UPDATED_AT = 1;
const ALREADY_EXISTS = 6;

const credential = fs.existsSync(KEY_PATH)
  ? cert(JSON.parse(fs.readFileSync(KEY_PATH, "utf8")))
  : applicationDefault();

initializeApp({ credential });

const db = getFirestore();

const suggestions = [
  { id: 1, title: "Deep Work", description: "Sesión de concentración sin distracciones", place: "Biblioteca", minutes: 25, category: "ESTUDIO" },
  { id: 2, title: "Repaso rápido", description: "Repasa tus apuntes de la próxima clase", place: "Sala de estudio", minutes: 15, category: "ESTUDIO" },
  { id: 3, title: "Caminata breve", description: "Despeja la mente con un paseo corto", place: "Jardín Bloque B", minutes: 25, category: "RELAX" },
  { id: 4, title: "Respiración guiada", description: "Unos minutos de calma antes de clase", place: "Jardines", minutes: 10, category: "RELAX" },
  { id: 5, title: "Tomar un café", description: "Charla relajada con compañeros", place: "Cafetería", minutes: 15, category: "SOCIAL" },
  { id: 6, title: "Partido improvisado", description: "Únete a una pichanga en la cancha", place: "Cancha", minutes: 30, category: "SOCIAL" },
  { id: 7, title: "Estiramientos", description: "Activa el cuerpo después de estar sentado", place: "Patio central", minutes: 10, category: "ENERGIA" },
  { id: 8, title: "Trote suave", description: "Una vuelta rápida al campus", place: "Pista", minutes: 25, category: "ENERGIA" },
];

const places = [
  { id: 1, name: "Tomar un café", place: "Cafetería", minutes: 15, category: "SOCIAL" },
  { id: 2, name: "Study Session", place: "Biblioteca", minutes: 25, category: "ESTUDIO" },
  { id: 3, name: "Caminata", place: "Jardines", minutes: 15, category: "ENERGIA" },
  { id: 4, name: "Tomar un café", place: "Cafetería", minutes: 15, category: "SOCIAL" },
  { id: 5, name: "Study Session", place: "Sala de estudio", minutes: 25, category: "ESTUDIO" },
  { id: 6, name: "Siesta corta", place: "Sala de descanso", minutes: 20, category: "RELAX" },
  { id: 7, name: "Leer en el patio", place: "Patio central", minutes: 20, category: "RELAX" },
  { id: 8, name: "Caminata", place: "Jardines", minutes: 15, category: "ENERGIA" },
];

const events = [
  { id: 1, title: "Exposición de fotografía", time: "14:00 - 16:00", place: "Hall de la Universidad", category: "RELAX", tab: "HOY" },
  { id: 2, title: "Partido de voleibol UCB vs UPB", time: "17:00", place: "Canchas Tapuraya 1", category: "SOCIAL", tab: "HOY" },
  { id: 3, title: "Feria de emprendimientos", time: "08:00 - 14:00", place: "Hall de la Universidad", category: "ENERGIA", tab: "HOY" },
  { id: 4, title: "Charla de innovación", time: "Miércoles 10:00", place: "Auditorio", category: "ESTUDIO", tab: "ESTA_SEMANA" },
  { id: 5, title: "Torneo de ajedrez", time: "Jueves 15:00", place: "Sala de juegos", category: "SOCIAL", tab: "ESTA_SEMANA" },
  { id: 6, title: "Club de lectura", time: "Martes 12:30", place: "Biblioteca", category: "RELAX", tab: "CLUBS" },
  { id: 7, title: "Club de robótica", time: "Viernes 16:00", place: "Laboratorio 2", category: "ESTUDIO", tab: "CLUBS" },
];

const activities = [
  { id: 1, title: "Tutorías de física", description: "Resolución de ejercicios en grupo", place: "A1-4", minutes: 30, people: 5, category: "ESTUDIO" },
  { id: 2, title: "Partido de básquetbol", description: "Partido amistoso, todos son bienvenidos", place: "Cancha", minutes: 25, people: 3, category: "SOCIAL" },
];

const collections = { suggestions, places, events, activities };

async function createIfMissing(collection, item) {
  try {
    await db
      .collection(collection)
      .doc(String(item.id))
      .create({ ...item, updatedAt: SEED_UPDATED_AT });
    return true;
  } catch (error) {
    if (error.code === ALREADY_EXISTS) {
      return false;
    }
    throw error;
  }
}

async function main() {
  for (const [collection, items] of Object.entries(collections)) {
    let created = 0;
    for (const item of items) {
      if (await createIfMissing(collection, item)) {
        created += 1;
      }
    }
    console.log(collection + ": " + created + " creados, " + (items.length - created) + " ya existian");
  }
}

main().catch((error) => {
  console.error(error.message);
  process.exit(1);
});
