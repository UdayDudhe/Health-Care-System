import { render, screen } from "@testing-library/react";
import App from "./App";

beforeEach(() => {
  localStorage.clear();
});

test("renders login page and registration links for guests", () => {
  render(<App />);
  expect(screen.getByText(/HealthCare System/i)).toBeInTheDocument();
  expect(screen.getByRole("button", { name: /^Login$/i })).toBeInTheDocument();
  expect(screen.getByRole("link", { name: /Register Doctor/i })).toBeInTheDocument();
  expect(screen.getByRole("link", { name: /Register Patient/i })).toBeInTheDocument();
});
