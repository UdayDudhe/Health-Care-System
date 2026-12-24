export function validateField(key, value) {
  const trimmed = typeof value === "string" ? value.trim() : value;

  switch (key) {
    case "userName": {
      const ok = /^[a-zA-Z0-9]{3,45}$/.test(trimmed);
      return { valid: ok, error: ok ? "" : "Username must be 3-45 alphanumeric characters" };
    }
    case "password": {
      const ok = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/.test(value);
      return {
        valid: ok,
        error: ok
          ? ""
          : "Min 8 chars with uppercase, lowercase, number, and special character (@$!%*?&)",
      };
    }
    case "firstName":
    case "lastName": {
      const ok = /^[A-Za-z][A-Za-z\s'-]{0,99}$/.test(trimmed);
      return { valid: ok, error: ok ? "" : "Enter a valid name (letters, spaces, hyphens, or apostrophes)" };
    }
    case "address": {
      const ok = trimmed.length >= 3 && trimmed.length <= 255;
      return { valid: ok, error: ok ? "" : "Address must be between 3 and 255 characters" };
    }
    case "city":
    case "state": {
      const ok = trimmed.length >= 2 && trimmed.length <= 100;
      return { valid: ok, error: ok ? "" : `Enter a valid ${key}` };
    }
    case "pincode": {
      const ok = /^\d{6}$/.test(trimmed);
      return { valid: ok, error: ok ? "" : "Pincode must be exactly 6 digits" };
    }
    case "contactNo": {
      const ok = /^\d{10}$/.test(trimmed);
      return { valid: ok, error: ok ? "" : "Contact number must be exactly 10 digits" };
    }
    case "email": {
      const ok = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(trimmed);
      return { valid: ok, error: ok ? "" : "Enter a valid email address" };
    }
    case "gender":
    case "specialization": {
      const ok = Boolean(trimmed);
      return { valid: ok, error: ok ? "" : `Please select a ${key}` };
    }
    case "description": {
      const ok = trimmed.length >= 2 && trimmed.length <= 1000;
      return { valid: ok, error: ok ? "" : "Description is required" };
    }
    case "education": {
      const ok = trimmed.length >= 2 && trimmed.length <= 255;
      return { valid: ok, error: ok ? "" : "Education is required" };
    }
    case "experience": {
      const num = Number(value);
      const ok = value !== "" && Number.isInteger(num) && num >= 0 && num <= 70;
      return { valid: ok, error: ok ? "" : "Experience must be a whole number between 0 and 70" };
    }
    default:
      return { valid: true, error: "" };
  }
}

export function computeFormState(prevState, key, value) {
  const { valid, error } = validateField(key, value);
  const nextState = {
    ...prevState,
    [key]: { value, touched: true, valid, error },
  };
  const formValid = Object.entries(nextState)
    .filter(([fieldKey]) => fieldKey !== "formValid")
    .every(([, field]) => field.valid);

  return { ...nextState, formValid };
}

export function createRegistrationState(fieldNames) {
  const state = { formValid: false };
  fieldNames.forEach((name) => {
    state[name] = { value: "", valid: false, touched: false, error: "" };
  });
  return state;
}

export function registrationReducer(state, action) {
  switch (action.type) {
    case "update":
      return computeFormState(state, action.key, action.value);
    case "reset":
      return action.initialState;
    default:
      return state;
  }
}
