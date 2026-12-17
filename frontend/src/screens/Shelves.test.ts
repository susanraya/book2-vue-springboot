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

describe("Shelves create shelf", () => {
  beforeEach(() => {
    postMock.mockReset();
    navigateMock.mockReset();
    clearSessionTokenMock.mockReset();
  });

  it("[AC-014] shows a name-is-taken message and does not add a shelf when the name is already used", async () => {
    postMock.mockResolvedValue({
      data: undefined,
      error: {
        code: "SHELF_NAME_ALREADY_USED",
        message: "A shelf with this name already exists.",
      },
    });

    const wrapper = mount(Shelves);
    const attempted = "Shelf-" + crypto.randomUUID();

    await wrapper.get("#shelf-name").setValue(attempted);
    await wrapper.get("form").trigger("submit");
    await flushPromises();

    expect(postMock).toHaveBeenCalledWith("/api/shelves", { body: { name: attempted } });
    expect(wrapper.text()).toContain("That name is taken");
    expect(wrapper.text()).not.toContain("created. It is empty for now.");
  });

  it("[AC-014] adds the new shelf when creation succeeds", async () => {
    const newId = crypto.randomUUID();
    const newName = "Shelf-" + crypto.randomUUID();
    postMock.mockResolvedValue({
      data: { shelfId: newId, name: newName },
      error: undefined,
    });

    const wrapper = mount(Shelves);

    await wrapper.get("#shelf-name").setValue(newName);
    await wrapper.get("form").trigger("submit");
    await flushPromises();

    expect(postMock).toHaveBeenCalledWith("/api/shelves", { body: { name: newName } });
    expect(wrapper.text()).toContain(newName);
    expect(wrapper.text()).toContain("created. It is empty for now.");
  });
});
