import React, { useState } from "react";
import { apiClient } from "../../../api/client";
import { useAuth } from "../../../context/AuthContext";

function DoctorHomePage() {
  const { user } = useAuth();
  const [data, setData] = useState([]);
  const [date, setDate] = useState("");
  const [prescriptions, setPrescriptions] = useState({});
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);

  const fetchData = async () => {
    if (!date) {
      setError("Please select a date first.");
      return;
    }
    setLoading(true);
    setError("");
    setMessage("");
    try {
      const appointments = await apiClient.get(
        `/appointments/getAscAppointments/${user.loginId}/${date}`
      );
      setData(Array.isArray(appointments) ? appointments : []);
    } catch (err) {
      setError(err.message || "Error fetching appointments.");
    } finally {
      setLoading(false);
    }
  };

  const handleStatusChange = async (appointmentId, newStatus) => {
    setError("");
    setMessage("");
    try {
      const updated = await apiClient.put(
        `/appointments/updateStatus/${appointmentId}`,
        { status: newStatus }
      );
      setData((prev) =>
        prev.map((item) => (item.id === appointmentId ? updated : item))
      );
      setMessage("Appointment status updated.");
    } catch (err) {
      setError(err.message || "Error updating appointment status.");
    }
  };

  const updatePrescription = async (appointmentId) => {
    setError("");
    setMessage("");
    const currentRow = data.find((item) => item.id === appointmentId);
    const prescriptionText =
      prescriptions[appointmentId] ?? currentRow?.prescription ?? "";
    try {
      const updated = await apiClient.put(
        `/appointments/${appointmentId}/prescription`,
        { prescription: prescriptionText }
      );
      setData((prev) =>
        prev.map((item) => (item.id === appointmentId ? updated : item))
      );
      setMessage("Prescription updated.");
    } catch (err) {
      setError(err.message || "Error updating prescription.");
    }
  };

  return (
    <div className="DoctorHomePage container mt-4">
      <legend>View Appointments</legend>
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
      <div className="mb-3" style={{ maxWidth: "300px" }}>
        <label htmlFor="date" className="form-label">
          Date
        </label>
        <input
          type="date"
          className="form-control"
          id="date"
          value={date}
          onChange={(e) => setDate(e.target.value)}
          required
        />
      </div>
      <button
        className="btn btn-primary mb-3"
        onClick={fetchData}
        disabled={loading}
      >
        {loading ? "Loading..." : "Check Appointments"}
      </button>

      <div className="table-responsive">
        <table className="table table-striped">
          <thead>
            <tr>
              <th>Appointment ID</th>
              <th>Patient Name</th>
              <th>Phone Number</th>
              <th>Appointment Date</th>
              <th>Appointment Time</th>
              <th>Notes</th>
              <th>Status</th>
              <th>Prescription</th>
              <th>Update</th>
            </tr>
          </thead>
          <tbody>
            {data.map((appointment) => (
              <tr key={appointment.id}>
                <td>{appointment.id}</td>
                <td>
                  {appointment.patientId
                    ? `${appointment.patientId.first_name} ${appointment.patientId.last_name}`
                    : "N/A"}
                </td>
                <td>{appointment.patientId?.phone_number ?? "N/A"}</td>
                <td>{appointment.appointmentDate}</td>
                <td>{appointment.appointmentTime}</td>
                <td>{appointment.notes}</td>
                <td>
                  <select
                    className="form-select form-select-sm"
                    value={appointment.status || "Not Visited"}
                    onChange={(event) =>
                      handleStatusChange(appointment.id, event.target.value)
                    }
                  >
                    <option value="Not Visited">Not Visited</option>
                    <option value="Visited">Visited</option>
                    <option value="Cancelled">Cancelled</option>
                  </select>
                </td>
                <td>
                  <input
                    className="form-control form-control-sm"
                    value={
                      prescriptions[appointment.id] ??
                      appointment.prescription ??
                      ""
                    }
                    onChange={(event) =>
                      setPrescriptions((prev) => ({
                        ...prev,
                        [appointment.id]: event.target.value,
                      }))
                    }
                  />
                </td>
                <td>
                  <button
                    type="button"
                    className="btn btn-outline-primary btn-sm"
                    onClick={() => updatePrescription(appointment.id)}
                  >
                    Update
                  </button>
                </td>
              </tr>
            ))}
            {!loading && data.length === 0 && (
              <tr>
                <td colSpan="9" className="text-center text-muted">
                  Select a date and click Check Appointments.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default DoctorHomePage;
