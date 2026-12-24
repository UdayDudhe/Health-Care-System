import React from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import "./NavLinks.css";

function NavLinks() {
  const { isAuthenticated, user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/");
  };

  const role = user?.roleName;
  const homePath =
    role === "ADMIN"
      ? "/adminHome"
      : role === "DOCTOR"
        ? "/docHome"
        : role === "PATIENT"
          ? "/patientHome"
          : "/";

  return (
    <nav className="navbar navbar-expand-lg sticky-top navbar-dark bg-dark app-navbar">
      <div>
        <Link className="navbar-brand" to={isAuthenticated ? homePath : "/"}>
          <i className="bi bi-heart-pulse me-2"></i>
          HealthCare System
        </Link>
      </div>

      <div className="nav-actions">
        {!isAuthenticated && (
          <>
            <Link className="navbar-text" to="/">
              Login
            </Link>
            <Link className="navbar-text" to="/doc-reg">
              Register Doctor
            </Link>
            <Link className="navbar-text" to="/pat-reg">
              Register Patient
            </Link>
          </>
        )}

        {isAuthenticated && role === "ADMIN" && (
          <>
            <Link className="navbar-text" to="/adminHome">
              Dashboard
            </Link>
            <Link className="navbar-text" to="/adminDoctor">
              All Doctors
            </Link>
            <Link className="navbar-text" to="/adminPatient">
              All Patients
            </Link>
            <Link className="navbar-text" to="/AdminViewAllAppointments">
              All Appointments
            </Link>
          </>
        )}

        {isAuthenticated && role === "DOCTOR" && (
          <>
            <Link className="navbar-text" to="/docHome">
              Today&apos;s Appointments
            </Link>
            <Link className="navbar-text" to="/setAppointment">
              Set Appointment
            </Link>
            <Link className="navbar-text" to="/viewAllDocAppointment">
              View All Appointments
            </Link>
          </>
        )}

        {isAuthenticated && role === "PATIENT" && (
          <>
            <Link className="navbar-text" to="/patientHome">
              Find Doctors
            </Link>
            <Link className="navbar-text" to="/viewAllPatAppointment">
              My Appointments
            </Link>
          </>
        )}

        {isAuthenticated && (
          <button className="btn btn-danger btn-sm" onClick={handleLogout}>
            Logout
          </button>
        )}
      </div>
    </nav>
  );
}

export default NavLinks;
