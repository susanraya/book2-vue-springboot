import { flushPromises, mount } from "@vue/test-utils";
import { createMemoryHistory, createRouter } from "vue-router";
import { beforeEach, describe, expect, it, vi } from "vitest";

const getMock = vi.fn();

vi.mock("@/api/client", () => ({
  api: { GET: (...args: unknown[]) => getMock(...args) },
}));

import App, { routes } from "./App.vue";

describe("App", () => {
  beforeEach(() => {
    getMock.mockReset();
  });

  it("renders a screen inside the app shell and shows its menu", async () => {
    getMock.mockResolvedValue({
      data: { userId: "usr_1", email: "susan.raya@quorq.ai" },
      error: undefined,
    });
    const router = createRouter({ history: createMemoryHistory(), routes });
    await router.push("/shelves");
    await router.isReady();
    const wrapper = mount(App, { global: { plugins: [router] } });
    await flushPromises();
    expect(wrapper.text()).toContain("My Shelves");
  });

  it("[AC-007] blocks a shelf page right after sign-out and shows the sign-in page instead", async () => {
    getMock.mockResolvedValue({
      data: undefined,
      error: { code: "UNAUTHENTICATED", message: "Not signed in." },
    });
    const router = createRouter({ history: createMemoryHistory(), routes });
    await router.push("/sign-in");
    await router.isReady();
    const wrapper = mount(App, { global: { plugins: [router] } });
    await flushPromises();

    await router.push("/shelves");
    await flushPromises();

    expect(router.currentRoute.value.path).toBe("/sign-in");
    expect(wrapper.text()).not.toContain("My Shelves");
  });

  it("[AC-007] blocks a book page right after sign-out and shows the sign-in page instead", async () => {
    getMock.mockResolvedValue({
      data: undefined,
      error: { code: "UNAUTHENTICATED", message: "Not signed in." },
    });
    const router = createRouter({ history: createMemoryHistory(), routes });
    await router.push("/sign-in");
    await router.isReady();
    const wrapper = mount(App, { global: { plugins: [router] } });
    await flushPromises();

    await router.push("/shelf-detail");
    await flushPromises();

    expect(router.currentRoute.value.path).toBe("/sign-in");
    expect(wrapper.text()).not.toContain("Winter reading, 2026");
  });

  it("[AC-008] redirects a signed-out visitor requesting any other page to sign-in, with no shelves or books shown", async () => {
    getMock.mockResolvedValue({
      data: undefined,
      error: { code: "UNAUTHENTICATED", message: "Not signed in." },
    });
    const router = createRouter({ history: createMemoryHistory(), routes });
    await router.push("/sign-in");
    await router.isReady();
    const wrapper = mount(App, { global: { plugins: [router] } });
    await flushPromises();

    await router.push("/shelves");
    await flushPromises();

    expect(router.currentRoute.value.path).toBe("/sign-in");
    expect(getMock).toHaveBeenCalledWith("/api/me");
    expect(wrapper.text()).not.toContain("Read in 2026");
    expect(wrapper.text()).not.toContain("My Shelves");
  });

  it("[AC-009] sends a user whose session has expired to sign-in instead of performing the attempted shelf/book action", async () => {
    getMock.mockResolvedValue({
      data: undefined,
      error: { code: "SESSION_EXPIRED", message: "Your session has expired." },
    });
    const router = createRouter({ history: createMemoryHistory(), routes });
    await router.push("/sign-in");
    await router.isReady();
    const wrapper = mount(App, { global: { plugins: [router] } });
    await flushPromises();

    await router.push("/shelf-detail");
    await flushPromises();

    expect(router.currentRoute.value.path).toBe("/sign-in");
    expect(wrapper.text()).not.toContain("Winter reading, 2026");
    expect(wrapper.text()).not.toContain("Orbital");
  });

  it("[AC-008] lets a signed-in visitor reach a page other than sign-in", async () => {
    getMock.mockResolvedValue({
      data: { userId: "usr_1", email: "susan.raya@quorq.ai" },
      error: undefined,
    });
    const router = createRouter({ history: createMemoryHistory(), routes });
    await router.push("/sign-in");
    await router.isReady();
    const wrapper = mount(App, { global: { plugins: [router] } });
    await flushPromises();

    await router.push("/shelf-detail");
    await flushPromises();

    expect(router.currentRoute.value.path).toBe("/shelf-detail");
    expect(wrapper.text()).toContain("Winter reading, 2026");
  });
});
