import {
  computeFormState,
  createRegistrationState,
  validateField,
} from "./Components/RegistrationComponent/registrationUtils";

describe("registrationUtils", () => {
  test("accepts standard and subdomain emails", () => {
    expect(validateField("email", "a@b.io").valid).toBe(true);
    expect(validateField("email", "user+tag@mail.company.health").valid).toBe(true);
    expect(validateField("email", "not-an-email").valid).toBe(false);
  });

  test("requires exactly 6 digits for pincode", () => {
    expect(validateField("pincode", "411001").valid).toBe(true);
    expect(validateField("pincode", "41").valid).toBe(false);
    expect(validateField("pincode", "41100a").valid).toBe(false);
  });

  test("allows spaces, hyphens, and apostrophes in names", () => {
    expect(validateField("firstName", "Mary-Jane O'Connor").valid).toBe(true);
    expect(validateField("lastName", "De Silva").valid).toBe(true);
    expect(validateField("firstName", "123").valid).toBe(false);
  });

  test("computes formValid immediately when last field becomes valid", () => {
    let state = createRegistrationState(["city", "pincode"]);
    state = computeFormState(state, "city", "Pune");
    expect(state.formValid).toBe(false);
    state = computeFormState(state, "pincode", "411001");
    expect(state.formValid).toBe(true);
  });
});
