import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../../../api/client";

function AdminHomePage() {
  const [counts, setCounts] = useState({ doctors: 0, patients: 0, appointments: 0, pending: 0 });
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    Promise.all([
      apiClient.get("/getAllDoctor"),
      apiClient.get("/getAllPatient"),
      apiClient.get("/appointments/getall"),
    ])
      .then(([doctors, patients, appointments]) => {
        if (!active) return;
        const doctorList = Array.isArray(doctors) ? doctors : [];
        const pending = doctorList.filter((d) => !d.doctor_login_id?.is_approved).length;
        setCounts({
          doctors: doctorList.length,
          patients: Array.isArray(patients) ? patients.length : 0,
          appointments: Array.isArray(appointments) ? appointments.length : 0,
          pending,
        });
      })
      .catch((err) => {
        if (active) setError(err.message || "Unable to load summary metrics.");
      });
    return () => {
      active = false;
    };
  }, []);

  return (
    <div className="container mt-4">
      <legend>Admin Dashboard</legend>
      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}
      <div className="row g-3 mt-2">
        <div className="col-md-4">
          <div className="card h-100">
            <div className="card-body">
              <h5 className="card-title">Doctors</h5>
              <p className="display-6 mb-1">{counts.doctors}</p>
              <p className="text-muted small">{counts.pending} pending approval</p>
              <Link to="/adminDoctor" className="btn btn-primary btn-sm">
                Manage Doctors
              </Link>
            </div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card h-100">
            <div className="card-body">
              <h5 className="card-title">Patients</h5>
              <p className="display-6 mb-3">{counts.patients}</p>
              <Link to="/adminPatient" className="btn btn-primary btn-sm">
                Manage Patients
              </Link>
            </div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card h-100">
            <div className="card-body">
              <h5 className="card-title">Appointments</h5>
              <p className="display-6 mb-3">{counts.appointments}</p>
              <Link to="/AdminViewAllAppointments" className="btn btn-primary btn-sm">
                View Appointments
              </Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default AdminHomePage;