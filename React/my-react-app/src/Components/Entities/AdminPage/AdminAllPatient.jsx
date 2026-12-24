import React, { useEffect, useState } from "react";
import { apiClient } from "../../../api/client";
import AdminPatientEntity from "./AdminPatientEntity";
import "./AdminDoctorPage.css";

function AdminAllPatient() {
  const [patients, setPatients] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    apiClient
      .get("/getAllPatient")
      .then((data) => {
        if (active) setPatients(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        if (active) setError(err.message || "Failed to fetch patients.");
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const handleDeleted = (patientId) => {
    setError("");
    setPatients((prev) => prev.filter((p) => p.patient_id !== patientId));
  };

  return (
    <div className="container-fluid admin-list-page">
      <legend className="text-center">Admin Patient Management</legend>
      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}
      {loading && <p className="text-center text-muted">Loading patients...</p>}
      {!loading && patients.length === 0 && !error && (
        <p className="text-center text-muted">No patients found.</p>
      )}
      {patients.map((item) => (
        <AdminPatientEntity
          key={item.patient_id}
          {...item}
          onDeleted={handleDeleted}
          onError={setError}
        />
      ))}
    </div>
  );
}

export default AdminAllPatient;
