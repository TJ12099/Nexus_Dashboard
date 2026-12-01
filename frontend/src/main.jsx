import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import App from "./App";
import "./styles.css";

const base = import.meta.env.BASE_URL || "/";
document.documentElement.style.setProperty(
  "--backdrop",
  [
    "linear-gradient(180deg, rgba(0, 0, 0, 1) 0%, rgba(0, 0, 0, 0.2) 50%, rgba(0, 0, 0, 0) 100%)",
    `url("${base}nexus-bg.jpg?v=9") center / cover no-repeat`,
    "#02040c",
  ].join(", "),
);

createRoot(document.getElementById("root")).render(
  <StrictMode>
    <BrowserRouter basename={base.replace(/\/$/, "") || undefined}>
      <AuthProvider>
        <App />
      </AuthProvider>
    </BrowserRouter>
  </StrictMode>,
);
