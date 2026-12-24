import "./App.css";
import "bootstrap/dist/css/bootstrap.min.css";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import ProtectedRoute from "./Components/Common/ProtectedRoute";
import DoctorRegistration from "./Components/RegistrationComponent/DoctorRegistration.jsx";
import PatientRegistration from "./Components/RegistrationComponent/PatientRegistration.jsx";
import LoginPage from "./Components/LoginPage/LoginPage";
import NavLinks from "./Components/NavBar/NavLinks.jsx";
import AdminHomePage from "./Components/Entities/AdminPage/AdminHomePage.jsx";
import DoctorHomePage from "./Components/Entities/DoctorPage/DoctorHomePage.jsx";
import PatientHomePage from "./Components/Entities/PatientPage/PatientHomePage.jsx";
import ErrorPage from "./Components/ErrorPage/ErrorPage.jsx";
import AdminDoctorPage from "./Components/Entities/AdminPage/AdminDoctorPage.jsx";
import AdminAllPatient from "./Components/Entities/AdminPage/AdminAllPatient.jsx";
import SetAppointment from "./Components/Entities/DoctorPage/SetAppointment.jsx";
import PatientBookAppointment from "./Components/Entities/PatientPage/PatientBookAppointment.jsx";
import ViewAllDocAppointment from "./Components/Entities/DoctorPage/ViewAllDocAppointment.jsx";
import ViewPatAppointment from "./Components/Entities/PatientPage/ViewPatAppointment.jsx";
import AdminViewAllAppointments from "./Components/Entities/AdminPage/AdminViewAllAppointments.jsx";

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <NavLinks />
        <Routes>
          <Route path="/" element={<LoginPage />} />
          <Route path="/doc-reg" element={<DoctorRegistration />} />
          <Route path="/pat-reg" element={<PatientRegistration />} />
          <Route path="/serverError" element={<ErrorPage />} />

          <Route
            path="/adminHome"
            element={
              <ProtectedRoute allowedRoles={["ADMIN"]}>
                <AdminHomePage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/adminDoctor"
            element={
              <ProtectedRoute allowedRoles={["ADMIN"]}>
                <AdminDoctorPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/adminPatient"
            element={
              <ProtectedRoute allowedRoles={["ADMIN"]}>
                <AdminAllPatient />
              </ProtectedRoute>
            }
          />
          <Route
            path="/AdminViewAllAppointments"
            element={
              <ProtectedRoute allowedRoles={["ADMIN"]}>
                <AdminViewAllAppointments />
              </ProtectedRoute>
            }
          />

          <Route
            path="/docHome"
            element={
              <ProtectedRoute allowedRoles={["DOCTOR"]}>
                <DoctorHomePage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/setAppointment"
            element={
              <ProtectedRoute allowedRoles={["DOCTOR"]}>
                <SetAppointment />
              </ProtectedRoute>
            }
          />
          <Route
            path="/viewAllDocAppointment"
            element={
              <ProtectedRoute allowedRoles={["DOCTOR"]}>
                <ViewAllDocAppointment />
              </ProtectedRoute>
            }
          />

          <Route
            path="/patientHome"
            element={
              <ProtectedRoute allowedRoles={["PATIENT"]}>
                <PatientHomePage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/getAppointment"
            element={
              <ProtectedRoute allowedRoles={["PATIENT"]}>
                <PatientBookAppointment />
              </ProtectedRoute>
            }
          />
          <Route
            path="/viewAllPatAppointment"
            element={
              <ProtectedRoute allowedRoles={["PATIENT"]}>
                <ViewPatAppointment />
              </ProtectedRoute>
            }
          />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
