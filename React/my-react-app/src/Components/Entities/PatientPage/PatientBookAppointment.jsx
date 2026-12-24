import React, { useState } from "react";
import { useLocation } from "react-router-dom";
import { apiClient } from "../../../api/client";
import { useAuth } from "../../../context/AuthContext";

function PatientBookAppointment() {
  const { user } = useAuth();
  const location = useLocation();
  const doctorId =
    location.state?.doctorId ?? localStorage.getItem("doctorBookingId");
  const doctorFname =
    location.state?.firstName ?? localStorage.getItem("doctorBookingfName") ?? "";
  const doctorLname =
    location.state?.lastName ?? localStorage.getItem("doctorBookinglname") ?? "";

  const [slots, setSlots] = useState([]);
  const [date, setDate] = useState("");
  const [selectedSlot, setSelectedSlot] = useState("");
  const [reason, setReason] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [loadingSlots, setLoadingSlots] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const fetchAvailableSlots = async () => {
    setError("");
    setMessage("");
    if (!doctorId) {
      setError("No doctor selected. Please choose a doctor first.");
      return;
    }
    if (!date) {
      setError("Please select a date before checking slots.");
      return;
    }

    setLoadingSlots(true);
    try {
      const data = await apiClient.get(`/getAllDoctor/${date}/${doctorId}`);
      setSlots(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message || "Error fetching available slots.");
    } finally {
      setLoadingSlots(false);
    }
  };

  const handleFormSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setMessage("");
    if (!doctorId) {
      setError("No doctor selected.");
      return;
    }
    if (!date) {
      setError("Please select a date.");
      return;
    }
    if (!selectedSlot) {
      setError("Please select a slot.");
      return;
    }

    setSubmitting(true);
    try {
      await apiClient.post("/appointments/bookSlot", {
        doctorId: Number(doctorId),
        appointmentDate: date,
        appointmentTime: selectedSlot,
        patientId: user.loginId,
        notes: reason.trim(),
      });
      setMessage(`Appointment booked for ${date} at ${selectedSlot}.`);
      setSelectedSlot("");
      setReason("");
      await fetchAvailableSlots();
    } catch (err) {
      setError(err.message || "Error booking appointment.");
    } finally {
      setSubmitting(false);
    }
  };

  const availableSlots = slots.filter((slot) => slot.flag === 1);

  return (
    <div className="PatientBookAppointment container mt-4">
      <form onSubmit={handleFormSubmit}>
        <legend>
          Book slots for Dr. {doctorFname} {doctorLname}
        </legend>

        {error && (
          <div className="alert alert-danger" role="alert">
            {error}
          </div>
        )}
        {message && (
          <div className="alert alert-success" role="status">
            {message}
          </div>
        )}

        <div className="d-flex flex-wrap align-items-end gap-2 mb-3">
          <div>
            <label htmlFor="booking-date" className="form-label">
              Date
            </label>
            <input
              id="booking-date"
              type="date"
              className="form-control"
              value={date}
              onChange={(e) => {
                setDate(e.target.value);
                setSelectedSlot("");
                setSlots([]);
              }}
              min={new Date().toISOString().split("T")[0]}
              required
            />
          </div>
          <button
            type="button"
            className="btn btn-outline-primary"
            onClick={fetchAvailableSlots}
            disabled={loadingSlots}
          >
            {loadingSlots ? "Checking..." : "Check Available Slots"}
          </button>
        </div>

        <div className="row g-2 mb-3">
          {availableSlots.map((slot) => (
            <div key={slot.id} className="col-sm-3">
              <div className="form-check">
                <input
                  type="radio"
                  id={`slot-${slot.id}`}
                  className="form-check-input"
                  name="appointmentSlot"
                  value={slot.slotStart}
                  checked={selectedSlot === slot.slotStart}
                  onChange={(e) => setSelectedSlot(e.target.value)}
                />
                <label className="form-check-label" htmlFor={`slot-${slot.id}`}>
                  {slot.slotStart}
                </label>
              </div>
            </div>
          ))}
          {!loadingSlots && date && availableSlots.length === 0 && (
            <p className="text-muted small">No available slots loaded for this date.</p>
          )}
        </div>

        <div className="mb-3" style={{ maxWidth: "480px" }}>
          <label htmlFor="booking-reason" className="form-label">
            Reason
          </label>
          <input
            id="booking-reason"
            type="text"
            className="form-control"
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            placeholder="Brief reason for visit"
          />
        </div>

        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? "Booking..." : "Book Appointment"}
        </button>
      </form>
    </div>
  );
}

export default PatientBookAppointment;
