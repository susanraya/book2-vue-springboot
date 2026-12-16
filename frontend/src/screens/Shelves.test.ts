import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, it, vi } from "vitest";

const postMock = vi.fn();
const navigateMock = vi.fn();
const clearSessionTokenMock = vi.fn();

vi.mock("@/api/client", () => ({
  api: { POST: (...args: unknown[]) => postMock(...args) },
}));

vi.mock("@/lib/navigate", () => ({
  useNavigate: () => navigateMock,
}));

vi.mock("@/lib/api", () => ({
  clearSessionToken: (...args: unknown[]) => clearSessionTokenMock(...args),
}));

import Shelves from "./Shelves.vue";

describe("Shelves sign-out", () => {
  beforeEach(() => {
    postMock.mockReset();
    navigateMock.mockReset();
    clearSessionTokenMock.mockReset();
  });

  it("[AC-006] calls the logout endpoint, clears the session and returns to sign-in", async () => {
    postMock.mockResolvedValue({ data: { signedOut: true }, error: undefined });

    const wrapper = mount(Shelves);
    const button = wrapper.get('[data-testid="sign-out-btn"]');
    await button.trigger("click");
    await flushPromises();

    expect(postMock).toHaveBeenCalledWith("/api/auth/logout");
    expect(clearSessionTokenMock).toHaveBeenCalled();
    expect(navigateMock).toHaveBeenCalledWith("sign-in");
  });

  it("[AC-006] still clears the session and returns to sign-in when the logout call errors", async () => {
    postMock.mockResolvedValue({
      data: undefined,
      error: { code: "UNAUTHENTICATED", message: "Not signed in." },
    });

    const wrapper = mount(Shelves);
    const button = wrapper.get('[data-testid="sign-out-btn"]');
    await button.trigger("click");
    await flushPromises();

    expect(clearSessionTokenMock).toHaveBeenCalled();
    expect(navigateMock).toHaveBeenCalledWith("sign-in");
  });
});
