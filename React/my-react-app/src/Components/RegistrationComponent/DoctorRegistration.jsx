import React, { useEffect, useReducer, useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiClient } from "../../api/client";
import {
  createRegistrationState,
  registrationReducer,
} from "./registrationUtils";
import "./DoctorRegistration.css";

const DOCTOR_FIELDS = [
  "userName",
  "password",
  "firstName",
  "lastName",
  "address",
  "city",
  "state",
  "pincode",
  "contactNo",
  "email",
  "gender",
  "description",
  "specialization",
  "education",
  "experience",
];

const INITIAL_STATE = createRegistrationState(DOCTOR_FIELDS);

function DoctorRegistration() {
  const [user, dispatch] = useReducer(registrationReducer, INITIAL_STATE);
  const [specializations, setSpecializations] = useState([]);
  const [specError, setSpecError] = useState("");
  const [submitError, setSubmitError] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    let active = true;
    apiClient
      .get("/getall", { skipAuth: true })
      .then((data) => {
        if (active && Array.isArray(data)) {
          setSpecializations(data);
        }
      })
      .catch(() => {
        if (active) {
          setSpecError("Unable to load specializations from server.");
        }
      });
    return () => {
      active = false;
    };
  }, []);

  const handleChange = (key, value) => {
    setSubmitError("");
    dispatch({ type: "update", key, value });
  };

  const sendData = async (e) => {
    e.preventDefault();
    if (!user.formValid) {
      return;
    }

    setSubmitting(true);
    setSubmitError("");
    try {
      await apiClient.post(
        "/registerDoctor",
        {
          username: user.userName.value.trim(),
          password: user.password.value,
          first_name: user.firstName.value.trim(),
          last_name: user.lastName.value.trim(),
          address: user.address.value.trim(),
          phonenumber: user.contactNo.value.trim(),
          email: user.email.value.trim(),
          gender: user.gender.value,
          description: user.description.value.trim(),
          specialization: user.specialization.value,
          education: user.education.value.trim(),
          city: user.city.value.trim(),
          pincode: user.pincode.value.trim(),
          state: user.state.value.trim(),
          experience: Number(user.experience.value),
        },
        { skipAuth: true }
      );
      alert("Successfully registered. Please wait for admin approval before logging in.");
      navigate("/");
    } catch (error) {
      const detailText =
        error.details && Object.keys(error.details).length > 0
          ? ` (${Object.values(error.details).join(", ")})`
          : "";
      setSubmitError(`${error.message}${detailText}`);
    } finally {
      setSubmitting(false);
    }
  };

  const renderError = (fieldName) =>
    user[fieldName].touched && !user[fieldName].valid ? (
      <div className="text-danger small mt-1">{user[fieldName].error}</div>
    ) : null;

  return (
    <div className="registration-page">
      <legend>Doctor Registration</legend>
      <div className="registration-container">
        <form className="form-horizontal" onSubmit={sendData} noValidate>
          {submitError && (
            <div className="alert alert-danger" role="alert">
              {submitError}
            </div>
          )}
          <table className="table">
            <tbody>
              <tr>
                <td>
                  <label className="control-label" htmlFor="userName">
                    User Name
                  </label>
                </td>
                <td>
                  <input
                    type="text"
                    className="form-control"
                    id="userName"
                    value={user.userName.value}
                    onChange={(e) => handleChange("userName", e.target.value)}
                    placeholder="rajsharma12"
                    required
                  />
                  {renderError("userName")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="password">
                    Password
                  </label>
                </td>
                <td>
                  <input
                    type="password"
                    className="form-control"
                    id="password"
                    value={user.password.value}
                    onChange={(e) => handleChange("password", e.target.value)}
                    placeholder="Strong password"
                    required
                  />
                  {renderError("password")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="firstName">
                    First Name
                  </label>
                </td>
                <td>
                  <input
                    type="text"
                    className="form-control"
                    id="firstName"
                    value={user.firstName.value}
                    onChange={(e) => handleChange("firstName", e.target.value)}
                    placeholder="Raj"
                    required
                  />
                  {renderError("firstName")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="lastName">
                    Last Name
                  </label>
                </td>
                <td>
                  <input
                    type="text"
                    className="form-control"
                    id="lastName"
                    value={user.lastName.value}
                    onChange={(e) => handleChange("lastName", e.target.value)}
                    placeholder="Patel"
                    required
                  />
                  {renderError("lastName")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="address">
                    Address
                  </label>
                </td>
                <td>
                  <input
                    type="text"
                    className="form-control"
                    id="address"
                    placeholder="123 Main St"
                    value={user.address.value}
                    onChange={(e) => handleChange("address", e.target.value)}
                    required
                  />
                  {renderError("address")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="city">
                    City
                  </label>
                </td>
                <td>
                  <input
                    type="text"
                    className="form-control"
                    id="city"
                    placeholder="Pune"
                    value={user.city.value}
                    onChange={(e) => handleChange("city", e.target.value)}
                    required
                  />
                  {renderError("city")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="state">
                    State
                  </label>
                </td>
                <td>
                  <input
                    type="text"
                    className="form-control"
                    id="state"
                    placeholder="Maharashtra"
                    value={user.state.value}
                    onChange={(e) => handleChange("state", e.target.value)}
                    required
                  />
                  {renderError("state")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="pincode">
                    Pincode
                  </label>
                </td>
                <td>
                  <input
                    type="text"
                    className="form-control"
                    id="pincode"
                    placeholder="412354"
                    value={user.pincode.value}
                    onChange={(e) => handleChange("pincode", e.target.value)}
                    maxLength={6}
                    required
                  />
                  {renderError("pincode")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="contactNo">
                    Contact No
                  </label>
                </td>
                <td>
                  <input
                    type="tel"
                    className="form-control"
                    id="contactNo"
                    placeholder="9876543210"
                    value={user.contactNo.value}
                    onChange={(e) => handleChange("contactNo", e.target.value)}
                    maxLength={10}
                    required
                  />
                  {renderError("contactNo")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="email">
                    Email
                  </label>
                </td>
                <td>
                  <input
                    type="email"
                    className="form-control"
                    id="email"
                    placeholder="raj.patel@example.com"
                    value={user.email.value}
                    onChange={(e) => handleChange("email", e.target.value)}
                    required
                  />
                  {renderError("email")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="gender">
                    Gender
                  </label>
                </td>
                <td>
                  <select
                    className="form-control"
                    id="gender"
                    value={user.gender.value}
                    onChange={(e) => handleChange("gender", e.target.value)}
                    required
                  >
                    <option value="">Select</option>
                    <option value="Male">Male</option>
                    <option value="Female">Female</option>
                    <option value="Other">Other</option>
                  </select>
                  {renderError("gender")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="specialization">
                    Specialization
                  </label>
                </td>
                <td>
                  {specializations.length > 0 ? (
                    <select
                      className="form-control"
                      id="specialization"
                      value={user.specialization.value}
                      onChange={(e) =>
                        handleChange("specialization", e.target.value)
                      }
                      required
                    >
                      <option value="">Select Specialization</option>
                      {specializations.map((spec) => (
                        <option key={spec.spid} value={spec.specialization}>
                          {spec.specialization}
                        </option>
                      ))}
                    </select>
                  ) : (
                    <input
                      type="text"
                      className="form-control"
                      id="specialization"
                      placeholder="Cardiology"
                      value={user.specialization.value}
                      onChange={(e) =>
                        handleChange("specialization", e.target.value)
                      }
                      required
                    />
                  )}
                  {specError && (
                    <small className="text-muted d-block">{specError}</small>
                  )}
                  {renderError("specialization")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="description">
                    Description
                  </label>
                </td>
                <td>
                  <input
                    type="text"
                    className="form-control"
                    id="description"
                    placeholder="Senior Cardiologist"
                    value={user.description.value}
                    onChange={(e) => handleChange("description", e.target.value)}
                    required
                  />
                  {renderError("description")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="education">
                    Education
                  </label>
                </td>
                <td>
                  <input
                    type="text"
                    className="form-control"
                    id="education"
                    placeholder="MBBS, MD"
                    value={user.education.value}
                    onChange={(e) => handleChange("education", e.target.value)}
                    required
                  />
                  {renderError("education")}
                </td>
              </tr>
              <tr>
                <td>
                  <label className="control-label" htmlFor="experience">
                    Experience (Years)
                  </label>
                </td>
                <td>
                  <input
                    type="number"
                    className="form-control"
                    id="experience"
                    min="0"
                    max="70"
                    value={user.experience.value}
                    onChange={(e) => handleChange("experience", e.target.value)}
                    required
                  />
                  {renderError("experience")}
                </td>
              </tr>
              <tr>
                <td className="button-center">
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={!user.formValid || submitting}
                  >
                    {submitting ? "Registering..." : "Register"}
                  </button>
                </td>
                <td className="button-center">
                  <button
                    type="reset"
                    className="btn btn-secondary"
                    onClick={() => {
                      setSubmitError("");
                      dispatch({ type: "reset", initialState: INITIAL_STATE });
                    }}
                  >
                    Reset
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </form>
      </div>
    </div>
  );
}

export default DoctorRegistration;
