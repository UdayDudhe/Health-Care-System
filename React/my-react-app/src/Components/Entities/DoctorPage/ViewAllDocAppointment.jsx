import React, { useEffect, useState } from "react";
import { apiClient } from "../../../api/client";
import { useAuth } from "../../../context/AuthContext";

function ViewAllDocAppointment() {
  const { user } = useAuth();
  const [data, setData] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    apiClient
      .get(`/appointments/getDoctorAppointments/${user.loginId}`)
      .then((appointments) => {
        if (active) setData(Array.isArray(appointments) ? appointments : []);
      })
      .catch((err) => {
        if (active) setError(err.message || "Error fetching appointments.");
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [user.loginId]);

  return (
    <div className="container mt-4">
      <legend>View All Appointments</legend>
      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}
      {loading && <p className="text-muted">Loading appointments...</p>}
      {!loading && data.length === 0 && !error && (
        <p className="text-muted">No appointments found.</p>
      )}
      {data.length > 0 && (
        <div className="table-responsive">
          <table className="table table-striped">
            <thead>
              <tr>
                <th className="text-center">Appointment ID</th>
                <th className="text-center">Patient Name</th>
                <th className="text-center">Phone Number</th>
                <th className="text-center">Appointment Date</th>
                <th className="text-center">Appointment Time</th>
                <th className="text-center">Notes</th>
                <th className="text-center">Status</th>
                <th className="text-center">Prescription</th>
              </tr>
            </thead>
            <tbody>
              {data.map((appointment) => (
                <tr key={appointment.id}>
                  <td className="text-center">{appointment.id}</td>
                  <td className="text-center">
                    {appointment.patientId
                      ? `${appointment.patientId.first_name} ${appointment.patientId.last_name}`
                      : "N/A"}
                  </td>
                  <td className="text-center">
                    {appointment.patientId?.phone_number ?? "N/A"}
                  </td>
                  <td className="text-center">{appointment.appointmentDate}</td>
                  <td className="text-center">{appointment.appointmentTime}</td>
                  <td className="text-center">{appointment.notes}</td>
                  <td className="text-center">{appointment.status}</td>
                  <td className="text-center">{appointment.prescription}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default ViewAllDocAppointment;
