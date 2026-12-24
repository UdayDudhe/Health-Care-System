const API_BASE_URL = process.env.REACT_APP_API_URL || "http://localhost:8080";

const AUTH_STORAGE_KEYS = [
  "token",
  "loginId",
  "username",
  "roleId",
  "roleName",
  "doctorBookingId",
  "doctorBookingfName",
  "doctorBookinglname",
];

export function clearStoredSession() {
  AUTH_STORAGE_KEYS.forEach((key) => localStorage.removeItem(key));
}

export class ApiError extends Error {
  constructor(message, status, details = {}) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.details = details;
  }
}

async function request(path, options = {}) {
  const token = localStorage.getItem("token");
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {}),
  };
  if (token && !options.skipAuth) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers,
  });

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (!response.ok) {
    if (response.status === 401 && !options.skipAuth) {
      clearStoredSession();
    }
    const message =
      (data && typeof data === "object" && data.message) ||
      `Request failed (${response.status})`;
    const details = (data && typeof data === "object" && data.details) || {};
    throw new ApiError(message, response.status, details);
  }

  return data;
}

export const apiClient = {
  get: (path, options) => request(path, { ...options, method: "GET" }),
  post: (path, body, options) =>
    request(path, {
      ...options,
      method: "POST",
      body: JSON.stringify(body),
    }),
  put: (path, body, options) =>
    request(path, {
      ...options,
      method: "PUT",
      body: JSON.stringify(body),
    }),
  patch: (path, body, options) =>
    request(path, {
      ...options,
      method: "PATCH",
      body: body !== undefined ? JSON.stringify(body) : undefined,
    }),
  delete: (path, options) => request(path, { ...options, method: "DELETE" }),
};

export { API_BASE_URL };
