import React, { useState } from "react";
import { apiClient } from "../../../api/client";
import { useAuth } from "../../../context/AuthContext";
import "./SetAppointment.css";

function SetAppointment() {
  const { user } = useAuth();
  const [startTime, setStartTime] = useState("");
  const [endTime, setEndTime] = useState("");
  const [slots, setSlots] = useState([]);
  const [sessionDuration, setSessionDuration] = useState(30);
  const [selectedSlots, setSelectedSlots] = useState([]);
  const [date, setDate] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const handleSlotCheckboxChange = (event) => {
    const slotValue = event.target.value;
    setSelectedSlots((prev) =>
      prev.includes(slotValue)
        ? prev.filter((slot) => slot !== slotValue)
        : [...prev, slotValue]
    );
  };

  const calculateSlots = () => {
    setError("");
    setMessage("");
    if (!startTime || !endTime) {
      setError("Please select both a start time and an end time.");
      return;
    }

    const start = new Date(`2000-01-01T${startTime}:00`);
    const end = new Date(`2000-01-01T${endTime}:00`);
    if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime()) || start > end) {
      setError("First slot time must be earlier than or equal to last slot time.");
      return;
    }

    const generated = [];
    let currentTime = new Date(start);
    while (currentTime <= end) {
      generated.push(
        currentTime.toLocaleTimeString("en-US", {
          hour: "2-digit",
          minute: "2-digit",
        })
      );
      currentTime = new Date(currentTime.getTime() + sessionDuration * 60000);
    }

    setSlots(generated);
    setSelectedSlots([]);
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setMessage("");
    if (!date) {
      setError("Please select a date.");
      return;
    }
    if (selectedSlots.length === 0) {
      setError("Please select at least one time slot.");
      return;
    }

    setSubmitting(true);
    try {
      const saved = await apiClient.post("/setappointmentSlots", {
        selectedSlots,
        loginId: user.loginId,
        date,
      });
      const count = Array.isArray(saved) ? saved.length : selectedSlots.length;
      setMessage(`Saved ${count} new appointment ${count === 1 ? "slot" : "slots"}.`);
      setSelectedSlots([]);
    } catch (err) {
      setError(err.message || "Failed to save appointment slots.");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="set-appointment-container container mt-4">
      <legend>Set Appointment for {user?.username}</legend>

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

      <form onSubmit={handleSubmit}>
        <div className="timeContainer">
          <div className="items">
            <label>
              Date
              <input
                type="date"
                className="form-control"
                value={date}
                onChange={(e) => setDate(e.target.value)}
                min={new Date().toISOString().split("T")[0]}
                required
              />
            </label>
            <label>
              First Slot
              <input
                type="time"
                className="form-control"
                value={startTime}
                onChange={(e) => setStartTime(e.target.value)}
                required
              />
            </label>
            <label>
              Last Slot
              <input
                type="time"
                className="form-control"
                value={endTime}
                onChange={(e) => setEndTime(e.target.value)}
                required
              />
            </label>
          </div>
          <label>
            Session Duration
            <select
              value={sessionDuration}
              onChange={(e) => setSessionDuration(parseInt(e.target.value, 10))}
              className="form-select"
            >
              <option value={15}>15 mins</option>
              <option value={30}>30 mins</option>
              <option value={60}>60 mins</option>
              <option value={90}>90 mins</option>
            </select>
          </label>
          <button
            className="btn btn-outline-primary"
            type="button"
            onClick={calculateSlots}
          >
            Get Slots
          </button>
        </div>

        {slots.length > 0 && (
          <div className="mt-3">
            <legend>Select Slots</legend>
            <div className="container">
              <div className="row">
                {slots.map((value) => (
                  <div key={value} className="col-sm-3">
                    <span>{value}</span>
                    <input
                      type="checkbox"
                      className="form-check-input"
                      value={value}
                      checked={selectedSlots.includes(value)}
                      onChange={handleSlotCheckboxChange}
                    />
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        <div className="text-center mt-3">
          <button
            className="btn btn-primary"
            type="submit"
            disabled={submitting}
          >
            {submitting ? "Saving..." : "Submit"}
          </button>
        </div>
      </form>
    </div>
  );
}

export default SetAppointment;
