import React, { useState } from "react";
import { apiClient } from "../../../api/client";
import "./AdminDoctorEntity.css";

export default function AdminDoctorEntity({
  doctorid,
  specialization,
  first_name,
  last_name,
  education,
  experience,
  description,
  address,
  phonenumber,
  email,
  city,
  pincode,
  doctor_login_id,
  onStatusChange,
  onDeleted,
  onError,
}) {
  const [busy, setBusy] = useState(false);
  const isApproved = Boolean(doctor_login_id?.is_approved);
  const loginId = doctor_login_id?.login_id;

  const handleToggleApproval = async () => {
    if (!loginId) return;
    setBusy(true);
    try {
      const endpoint = isApproved ? `/disapprove/${loginId}` : `/approve/${loginId}`;
      await apiClient.patch(endpoint);
      onStatusChange(doctorid, !isApproved);
    } catch (error) {
      onError(error.message || "Failed to update doctor status.");
    } finally {
      setBusy(false);
    }
  };

  const handleDelete = async () => {
    if (!window.confirm(`Delete Dr. ${first_name} ${last_name}?`)) {
      return;
    }
    setBusy(true);
    try {
      await apiClient.delete(`/deleteDoctor/${doctorid}`);
      onDeleted(doctorid);
    } catch (error) {
      onError(error.message || "Failed to delete doctor.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="card card-max admin-entity-card">
      <div className="card-header text-center">
        {specialization || "Unspecified Specialization"}
      </div>

      <div className="card-body">
        <h5 className="card-title text-center">
          {first_name} {last_name}{" "}
          <span className="text-muted">({education})</span>
        </h5>
        {experience !== null && experience !== undefined && (
          <p className="text-center text-muted small mb-2">
            Experience: {experience} {experience === 1 ? "year" : "years"}
          </p>
        )}
        <p className="card-text">{description}</p>
        <hr />
        <div className="d-flex flex-wrap align-items-center gap-2">
          <button
            onClick={handleToggleApproval}
            disabled={busy || !loginId}
            className={`btn btn-sm ${isApproved ? "btn-danger" : "btn-success"}`}
          >
            {isApproved ? "Disable" : "Approve"}
          </button>
          <button
            className="btn btn-sm btn-outline-danger"
            onClick={handleDelete}
            disabled={busy}
          >
            <i className="bi bi-trash3"></i>Delete
          </button>
          <span className="ms-2 text-muted small">{address}</span>
        </div>
      </div>
      <div className="card-footer text-muted text-center">
        <i className="bi bi-telephone-fill"></i>
        {phonenumber}
        <i className="bi bi-envelope-at-fill"></i>
        {email}
        <i className="bi bi-geo-alt-fill"></i>
        {city} {pincode}
      </div>
    </div>
  );
}
