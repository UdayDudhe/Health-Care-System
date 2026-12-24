import React, { useState } from "react";
import { apiClient } from "../../../api/client";
import "./AdminDoctorEntity.css";

function AdminPatientEntity({
  patient_id,
  first_name,
  last_name,
  address,
  city,
  state,
  pincode,
  phone_number,
  email_id,
  patient_login_id,
  onDeleted,
  onError,
}) {
  const [busy, setBusy] = useState(false);

  const handleDelete = async () => {
    if (!window.confirm(`Delete patient ${first_name} ${last_name}?`)) {
      return;
    }
    setBusy(true);
    try {
      await apiClient.delete(`/deletePatient/${patient_id}`);
      onDeleted(patient_id);
    } catch (error) {
      onError(error.message || "Failed to delete patient.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="card card-max admin-entity-card">
      <div className="card-header text-center">
        Id: {patient_id}, Login-id: {patient_login_id?.login_id ?? "N/A"}
      </div>

      <div className="card-body">
        <h5 className="card-title text-center">
          {first_name} {last_name}{" "}
          <span className="text-muted">
            ({patient_login_id?.username ?? "N/A"})
          </span>
        </h5>
        <hr />
        <div className="d-flex flex-wrap align-items-center gap-2">
          <button
            className="btn btn-sm btn-outline-danger"
            onClick={handleDelete}
            disabled={busy}
          >
            <i className="bi bi-trash3"></i>Delete
          </button>
          <span className="ms-2 text-muted small">
            {address}
            {city || state || pincode
              ? `, ${[city, state, pincode].filter(Boolean).join(" ")}`
              : ""}
          </span>
        </div>
      </div>
      <div className="card-footer text-muted text-center">
        <i className="bi bi-telephone-fill"></i>
        {phone_number}
        <i className="bi bi-envelope-at-fill"></i>
        {email_id}
      </div>
    </div>
  );
}

export default AdminPatientEntity;
