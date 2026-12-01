export function formatDate(iso, pattern = "DD MMM YYYY") {
  if (!iso) return "—";
  const date = new Date(iso.includes("T") ? iso : `${iso}T00:00:00`);
  if (Number.isNaN(date.getTime())) return "—";
  if (pattern === "MM/DD/YYYY") {
    return date.toLocaleDateString("en-US", { month: "2-digit", day: "2-digit", year: "numeric" });
  }
  if (pattern === "YYYY-MM-DD") return iso.slice(0, 10);
  return date.toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" });
}

export function formatWhen(iso) {
  if (!iso) return "";
  const date = new Date(iso.includes("T") ? iso : `${iso}T00:00:00`);
  if (Number.isNaN(date.getTime())) return "";
  const day = date.toLocaleDateString("en-GB", { day: "2-digit", month: "short" });
  if (!iso.includes("T") || (date.getHours() === 0 && date.getMinutes() === 0)) return day;
  const time = date.toLocaleTimeString("en-GB", { hour: "2-digit", minute: "2-digit" });
  return `${day} · ${time}`;
}

export function monogram(name = "") {
  const parts = name.trim().split(/\s+/).filter(Boolean);
  if (!parts.length) return "?";
  return `${parts[0][0]}${parts[1] ? parts[1][0] : ""}`.toUpperCase();
}

export function avatarStyle(name = "") {
  const palettes = [
    ["#4d9bff", "#6366f1"],
    ["#60a5fa", "#3b82f6"],
    ["#38bdf8", "#7c6bff"],
    ["#2563eb", "#22d3ee"],
    ["#3b82f6", "#818cf8"],
  ];
  let hash = 0;
  for (const char of name) hash = (hash + char.charCodeAt(0)) % palettes.length;
  const [from, to] = palettes[hash];
  return { background: `linear-gradient(145deg, ${from}, ${to})` };
}

export function plusDays(days) {
  const date = new Date();
  date.setDate(date.getDate() + days);
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${date.getFullYear()}-${month}-${day}`;
}

export function badgeClass(value = "") {
  return value.toLowerCase().replace(/\s+/g, "-");
}
