import React, { useEffect, useState } from "react";
import { apiClient } from "../../../api/client";
import DoctorEntity from "./DoctorEntity";

function PatientHomePage() {
  const [doctors, setDoctors] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    apiClient
      .get("/getApprovedDoctors")
      .then((data) => {
        if (active) setDoctors(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        if (active) setError(err.message || "Error fetching doctors.");
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  return (
    <div className="PatientHomePage container mt-4">
      <legend>Available Doctors</legend>
      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}
      {loading && <p className="text-muted">Loading doctors...</p>}
      {!loading && doctors.length === 0 && !error && (
        <p className="text-muted">No approved doctors are available right now.</p>
      )}
      <div className="row">
        {doctors.map((item) => (
          <div key={item.doctorid} className="col-lg-6">
            <DoctorEntity {...item} />
          </div>
        ))}
      </div>
    </div>
  );
}

export default PatientHomePage;
