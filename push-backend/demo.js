const BASE_URL = process.env.BASE_URL || "http://localhost:3000";

const CASES = {
  brecha: {
    titulo: "Tu brecha empieza en 10 min",
    contenido: "¿Qué tal un café?",
    icono: "ic_dialog_info",
  },
  actividad: {
    titulo: "Nueva persona en tu actividad",
    contenido: "Alguien se unió a tu actividad social",
    icono: "ic_dialog_info",
  },
  salida: {
    titulo: "Alguien salió de tu actividad",
    contenido: "Una persona dejó tu actividad social",
    icono: "ic_dialog_info",
  },
  nueva: {
    titulo: "Nueva actividad en Social",
    contenido: "Convivencia",
    icono: "ic_dialog_info",
  },
};

async function main() {
  const [caseName = "brecha", userId] = process.argv.slice(2);
  const payload = CASES[caseName];
  if (!payload) {
    console.error("Casos disponibles: " + Object.keys(CASES).join(", "));
    process.exit(1);
  }

  const endpoint = userId ? "/send-to-user" : "/send";
  const body = userId ? { userId, ...payload } : payload;
  const response = await fetch(BASE_URL + endpoint, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  console.log(response.status, await response.json());
}

main().catch((error) => {
  console.error(error.message);
  process.exit(1);
});
