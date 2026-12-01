import { isMockMode, mockApi } from "./mock/handlers";

const TOKEN_KEY = "nexus_token";

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY);
}

function loginPath() {
  const base = import.meta.env.BASE_URL || "/";
  return `${base}login`.replace(/\/{2,}/g, "/");
}

export async function api(path, { method = "GET", body, auth = true } = {}) {
  if (isMockMode()) {
    try {
      if (auth && !getToken() && path !== "/api/auth/login") {
        const error = new Error("Please sign in again.");
        error.status = 401;
        throw error;
      }
      return await mockApi(path, { method, body, token: getToken() });
    } catch (error) {
      if (error.status === 401 && auth && !window.location.pathname.includes("/login")) {
        clearToken();
        window.location.assign(loginPath());
      }
      throw error;
    }
  }

  const headers = { "Content-Type": "application/json" };
  if (auth && getToken()) {
    headers.Authorization = `Bearer ${getToken()}`;
  }

  let response;
  try {
    response = await fetch(path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new Error("Cannot reach the Nexus server. Start the Java API on port 8080, then refresh.");
  }

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { message: text };
    }
  }

  if (response.status === 401 && auth && !window.location.pathname.includes("/login")) {
    clearToken();
    window.location.assign(loginPath());
  }

  if (!response.ok) {
    const error = new Error(data?.message || "Request failed.");
    error.status = response.status;
    throw error;
  }
  return data;
}
