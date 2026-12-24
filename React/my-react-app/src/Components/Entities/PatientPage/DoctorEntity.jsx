import React from "react";
import { useNavigate } from "react-router-dom";
import icon from "../icon.jpg";
import "./PatientDoctorEntity.css";

export default function DoctorEntity({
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
}) {
  const navigate = useNavigate();

  const bookAppointment = () => {
    localStorage.setItem("doctorBookingId", String(doctorid));
    localStorage.setItem("doctorBookingfName", first_name);
    localStorage.setItem("doctorBookinglname", last_name);
    navigate("/getAppointment", {
      state: { doctorId: doctorid, firstName: first_name, lastName: last_name },
    });
  };

  return (
    <div className="PatientDoctorEntity mb-4">
      <div className="card h-100">
        <div className="card-header text-center">
          {specialization || "General Practice"}
        </div>
        <img src={icon} alt={`Dr. ${first_name} ${last_name}`} className="rounded mx-auto d-block" />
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
            <button className="btn btn-primary btn-sm" onClick={bookAppointment}>
              Book Appointment
            </button>
            <span className="text-muted small">{address}</span>
          </div>
        </div>
        <div className="card-footer text-muted text-center">
          <i className="bi bi-telephone-fill me-1"></i>
          {phonenumber}{" "}
          <i className="bi bi-envelope-at-fill ms-2 me-1"></i>
          {email}{" "}
          <i className="bi bi-geo-alt-fill ms-2 me-1"></i>
          {city} {pincode}
        </div>
      </div>
    </div>
  );
}
