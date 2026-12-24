import React, { createContext, useCallback, useContext, useMemo, useState } from "react";
import { clearStoredSession } from "../api/client";

const AuthContext = createContext(null);

function readInitialUser() {
  const token = localStorage.getItem("token");
  const loginId = localStorage.getItem("loginId");
  const username = localStorage.getItem("username");
  const roleId = localStorage.getItem("roleId");
  const roleName = localStorage.getItem("roleName");

  if (!token || !loginId || !roleName) {
    return null;
  }

  return {
    token,
    loginId: Number(loginId),
    username: username || "",
    roleId: roleId ? Number(roleId) : 0,
    roleName,
  };
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readInitialUser);

  const login = useCallback((authResponse) => {
    const normalizedRole = (authResponse.role_name || "").toUpperCase();
    localStorage.setItem("token", authResponse.token);
    localStorage.setItem("loginId", String(authResponse.login_id));
    localStorage.setItem("username", authResponse.username);
    localStorage.setItem("roleId", String(authResponse.role_id));
    localStorage.setItem("roleName", normalizedRole);

    setUser({
      token: authResponse.token,
      loginId: authResponse.login_id,
      username: authResponse.username,
      roleId: authResponse.role_id,
      roleName: normalizedRole,
    });
  }, []);

  const logout = useCallback(() => {
    clearStoredSession();
    setUser(null);
  }, []);

  const value = useMemo(
    () => ({
      user,
      isAuthenticated: Boolean(user?.token),
      login,
      logout,
    }),
    [user, login, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}
