import React, { useEffect, useState } from "react";
import { apiClient } from "../../../api/client";
import AdminDoctorEntity from "./AdminDoctorEntity";
import "./AdminDoctorPage.css";

function AdminDoctorPage() {
  const [doctors, setDoctors] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    apiClient
      .get("/getAllDoctor")
      .then((data) => {
        if (active) setDoctors(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        if (active) setError(err.message || "Failed to fetch doctors.");
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const handleStatusChange = (doctorId, approved) => {
    setError("");
    setDoctors((prev) =>
      prev.map((doc) =>
        doc.doctorid === doctorId
          ? {
              ...doc,
              doctor_login_id: { ...doc.doctor_login_id, is_approved: approved },
            }
          : doc
      )
    );
  };

  const handleDeleted = (doctorId) => {
    setError("");
    setDoctors((prev) => prev.filter((doc) => doc.doctorid !== doctorId));
  };

  return (
    <div className="container-fluid admin-list-page">
      <legend className="text-center">Admin Doctor Management</legend>
      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}
      {loading && <p className="text-center text-muted">Loading doctors...</p>}
      {!loading && doctors.length === 0 && !error && (
        <p className="text-center text-muted">No doctors found.</p>
      )}
      {doctors.map((item) => (
        <AdminDoctorEntity
          key={item.doctorid}
          {...item}
          onStatusChange={handleStatusChange}
          onDeleted={handleDeleted}
          onError={setError}
        />
      ))}
    </div>
  );
}

export default AdminDoctorPage;
