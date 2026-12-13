import { AxiosError } from "axios";
import { describe, expect, it } from "vitest";
import { extractErrorMessage } from "./client";

describe("extractErrorMessage", () => {
  it("prefers the server-provided message", () => {
    const error = new AxiosError("Request failed");
    error.response = {
      data: { message: "A location named 'Main' already exists" },
      status: 409,
      statusText: "Conflict",
      headers: {},
      config: {} as never
    };
    expect(extractErrorMessage(error)).toBe("A location named 'Main' already exists");
  });

  it("falls back to a generic message for unknown errors", () => {
    expect(extractErrorMessage(new Error("boom"))).toBe("Something went wrong. Please try again.");
  });
});
