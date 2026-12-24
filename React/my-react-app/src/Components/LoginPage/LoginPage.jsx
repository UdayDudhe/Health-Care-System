import React, { useReducer, useState } from "react";
import "./LoginPage.css";
import { useNavigate } from "react-router-dom";
import { apiClient } from "../../api/client";
import { useAuth } from "../../context/AuthContext";

const INITIAL_FORM = {
  username: "",
  password: "",
};

function reducer(state, action) {
  switch (action.type) {
    case "update":
      return { ...state, [action.fld]: action.val };
    case "reset":
      return INITIAL_FORM;
    default:
      return state;
  }
}

function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [info, dispatch] = useReducer(reducer, INITIAL_FORM);
  const [msg, setMsg] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const sendData = async (e) => {
    e.preventDefault();
    if (!info.username.trim() || !info.password) {
      setMsg("Please enter both username and password.");
      return;
    }

    setSubmitting(true);
    setMsg("");
    try {
      const obj = await apiClient.post(
        "/verifyLogin",
        {
          username: info.username.trim(),
          password: info.password,
        },
        { skipAuth: true }
      );

      if (!obj || !obj.is_approved) {
        setMsg("Account is pending admin approval.");
        return;
      }

      login(obj);
      const role = (obj.role_name || "").toUpperCase();
      if (role === "ADMIN") {
        navigate("/adminDoctor");
      } else if (role === "DOCTOR") {
        navigate("/docHome");
      } else if (role === "PATIENT") {
        navigate("/patientHome");
      } else {
        setMsg("Unrecognized user role.");
      }
    } catch (error) {
      if (error.status === 401) {
        setMsg("Invalid username or password.");
      } else if (error.status === 403) {
        setMsg(error.message || "Request not approved.");
      } else if (error.status === 400) {
        setMsg(error.message || "Please enter valid credentials.");
      } else {
        navigate("/serverError");
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="login-page">
      <div className="form-Container">
        <span id="login-label">Login</span>

        <form onSubmit={sendData} noValidate>
          <div className="form-group">
            <label htmlFor="username">User ID</label>
            <input
              type="text"
              name="username"
              id="username"
              className="form-control"
              value={info.username}
              onChange={(e) =>
                dispatch({
                  type: "update",
                  fld: "username",
                  val: e.target.value,
                })
              }
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="password">Password</label>
            <input
              type="password"
              name="password"
              id="password"
              className="form-control"
              value={info.password}
              onChange={(e) =>
                dispatch({
                  type: "update",
                  fld: "password",
                  val: e.target.value,
                })
              }
              required
            />
          </div>

          <div className="button-container">
            <button
              type="submit"
              className="btn btn-primary"
              disabled={submitting}
            >
              {submitting ? "Signing in..." : "Login"}
            </button>
          </div>

          {msg && (
            <div className="error" role="alert">
              {msg}
            </div>
          )}
        </form>
      </div>
    </div>
  );
}

export default LoginPage;
