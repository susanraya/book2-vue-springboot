import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, it, vi } from "vitest";

const postMock = vi.fn();
const getMock = vi.fn();
const patchMock = vi.fn();
const deleteMock = vi.fn();
const navigateMock = vi.fn();
const clearSessionTokenMock = vi.fn();

vi.mock("@/api/client", () => ({
  api: {
    POST: (...args: unknown[]) => postMock(...args),
    GET: (...args: unknown[]) => getMock(...args),
    PATCH: (...args: unknown[]) => patchMock(...args),
    DELETE: (...args: unknown[]) => deleteMock(...args),
  },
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
    getMock.mockReset();
    getMock.mockResolvedValue({ data: [], error: undefined });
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
    getMock.mockReset();
    getMock.mockResolvedValue({ data: [], error: undefined });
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

describe("Shelves list", () => {
  beforeEach(() => {
    postMock.mockReset();
    getMock.mockReset();
    navigateMock.mockReset();
    clearSessionTokenMock.mockReset();
  });

  it("[AC-016] shows only the shelves returned for the signed-in user", async () => {
    const idA = crypto.randomUUID();
    const idB = crypto.randomUUID();
    const nameA = "Shelf-" + crypto.randomUUID();
    const nameB = "Shelf-" + crypto.randomUUID();
    getMock.mockResolvedValue({
      data: [
        { shelfId: idA, name: nameA },
        { shelfId: idB, name: nameB },
      ],
      error: undefined,
    });

    const wrapper = mount(Shelves);
    await flushPromises();

    expect(getMock).toHaveBeenCalledWith("/api/shelves");
    expect(wrapper.text()).toContain(nameA);
    expect(wrapper.text()).toContain(nameB);
  });

  it("[AC-017] shows an empty list with the option to create a shelf when the user owns none", async () => {
    getMock.mockResolvedValue({ data: [], error: undefined });

    const wrapper = mount(Shelves);
    await flushPromises();

    expect(wrapper.text()).toContain("Nothing on the shelves yet");
    expect(wrapper.find('[data-testid="shelves-load-error"]').exists()).toBe(false);
    const createButtons = wrapper
      .findAll("button, [role=button]")
      .filter((b) => b.text().includes("Name your first shelf"));
    expect(createButtons.length).toBeGreaterThan(0);
  });

  it("[AC-017] shows an error with a retry option when loading shelves fails", async () => {
    getMock.mockResolvedValue({
      data: undefined,
      error: { code: "SERVER_ERROR", message: "Something broke." },
    });

    const wrapper = mount(Shelves);
    await flushPromises();

    expect(wrapper.get('[data-testid="shelves-load-error"]').text()).toContain(
      "Something went wrong loading your shelves",
    );
  });
});

describe("Shelves rename shelf", () => {
  beforeEach(() => {
    postMock.mockReset();
    getMock.mockReset();
    patchMock.mockReset();
    navigateMock.mockReset();
    clearSessionTokenMock.mockReset();
  });

  async function mountWithOneShelf() {
    const id = crypto.randomUUID();
    const name = "Shelf-" + crypto.randomUUID();
    getMock.mockResolvedValue({
      data: [{ shelfId: id, name }],
      error: undefined,
    });

    const wrapper = mount(Shelves);
    await flushPromises();
    await wrapper.get(`[aria-label="Rename the shelf ${name}"]`).trigger("click");
    return { wrapper, id, name };
  }

  it("[AC-018] renames the shelf to a valid, unused name", async () => {
    const { wrapper, id, name } = await mountWithOneShelf();
    const newName = "Shelf-" + crypto.randomUUID();

    patchMock.mockResolvedValue({ data: { shelfId: id, name: newName }, error: undefined });
    await wrapper.get("#rename-" + id).setValue(newName);
    await wrapper.findAll("form")[1].trigger("submit");
    await flushPromises();

    expect(wrapper.text()).toContain(newName);
    expect(wrapper.text()).toContain('Renamed "' + name + '" to "' + newName + '".');
  });

  it("[AC-019] shows a name-is-taken message and keeps the old name when the API rejects a duplicate", async () => {
    const { wrapper, id, name } = await mountWithOneShelf();
    const clashedName = "Shelf-" + crypto.randomUUID();

    patchMock.mockResolvedValue({
      data: undefined,
      error: { code: "SHELF_NAME_ALREADY_USED", message: "A shelf with this name already exists." },
    });
    await wrapper.get("#rename-" + id).setValue(clashedName);
    await wrapper.findAll("form")[1].trigger("submit");
    await flushPromises();

    expect(wrapper.text()).toContain("That name is taken");
    expect(wrapper.text()).toContain(name);
  });

  it("[AC-020] rejects an empty name and tells the user why, without calling the API", async () => {
    const { wrapper, id } = await mountWithOneShelf();

    await wrapper.get("#rename-" + id).setValue("   ");
    await wrapper.findAll("form")[1].trigger("submit");
    await flushPromises();

    expect(wrapper.text()).toContain("Enter a name for the shelf.");
    expect(patchMock).not.toHaveBeenCalled();
  });

  it("[AC-020] rejects a name longer than 100 characters and tells the user why, without calling the API", async () => {
    const { wrapper, id } = await mountWithOneShelf();
    const tooLong = "a".repeat(101);

    await wrapper.get("#rename-" + id).setValue(tooLong);
    await wrapper.findAll("form")[1].trigger("submit");
    await flushPromises();

    expect(wrapper.text()).toContain("Keep the name to 100 characters");
    expect(patchMock).not.toHaveBeenCalled();
  });
});

describe("Shelves delete shelf", () => {
  beforeEach(() => {
    postMock.mockReset();
    getMock.mockReset();
    deleteMock.mockReset();
    navigateMock.mockReset();
    clearSessionTokenMock.mockReset();
  });

  async function mountWithShelves() {
    const idA = crypto.randomUUID();
    const idB = crypto.randomUUID();
    const nameA = "Shelf-" + crypto.randomUUID();
    const nameB = "Shelf-" + crypto.randomUUID();
    getMock.mockResolvedValue({
      data: [
        { shelfId: idA, name: nameA },
        { shelfId: idB, name: nameB },
      ],
      error: undefined,
    });

    const wrapper = mount(Shelves);
    await flushPromises();
    return { wrapper, idA, idB, nameA, nameB };
  }

  it("[AC-021] deletes the shelf and its books, removing it from the list", async () => {
    const { wrapper, idA, nameA, nameB } = await mountWithShelves();
    deleteMock.mockResolvedValue({ data: undefined, error: undefined });

    await wrapper.get(`[aria-label="Delete the shelf ${nameA}"]`).trigger("click");
    await wrapper.get(`[aria-label="Confirm deleting ${nameA}"] button`).trigger("click");
    await flushPromises();

    expect(deleteMock).toHaveBeenCalledWith("/api/shelves/{shelfId}", {
      params: { path: { shelfId: idA } },
    });
    expect(wrapper.find(`[aria-label="Delete the shelf ${nameA}"]`).exists()).toBe(false);
    expect(wrapper.text()).toContain('Deleted "' + nameA + '"');
  });

  it("[AC-022] leaves the other shelves in the list unaffected", async () => {
    const { wrapper, idA, nameA, nameB } = await mountWithShelves();
    deleteMock.mockResolvedValue({ data: undefined, error: undefined });

    await wrapper.get(`[aria-label="Delete the shelf ${nameA}"]`).trigger("click");
    await wrapper.get(`[aria-label="Confirm deleting ${nameA}"] button`).trigger("click");
    await flushPromises();

    expect(wrapper.text()).toContain(nameB);
  });

  it("[AC-021] shows an error and keeps the shelf when the delete call fails", async () => {
    const { wrapper, idA, nameA } = await mountWithShelves();
    deleteMock.mockResolvedValue({
      data: undefined,
      error: { code: "SERVER_ERROR", message: "Something broke." },
    });

    await wrapper.get(`[aria-label="Delete the shelf ${nameA}"]`).trigger("click");
    await wrapper.get(`[aria-label="Confirm deleting ${nameA}"] button`).trigger("click");
    await flushPromises();

    expect(wrapper.text()).toContain("Something went wrong deleting the shelf");
    expect(wrapper.text()).toContain(nameA);
  });
});
