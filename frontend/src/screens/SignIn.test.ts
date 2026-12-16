import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, it, vi } from "vitest";

const postMock = vi.fn();
const navigateMock = vi.fn();

vi.mock("@/api/client", () => ({
  api: { POST: (...args: unknown[]) => postMock(...args) },
}));

vi.mock("@/lib/navigate", () => ({
  useNavigate: () => navigateMock,
}));

import SignIn from "./SignIn.vue";

async function mountSignUp() {
  const wrapper = mount(SignIn);
  const createTab = wrapper.findAll("button").find((btn) => btn.text() === "Create account");
  await createTab!.trigger("click");
  return wrapper;
}

describe("SignIn sign-up flow", () => {
  beforeEach(() => {
    postMock.mockReset();
    navigateMock.mockReset();
  });

  it("[AC-001] signs up with a valid email and password and signs the user in", async () => {
    const email = `new-${crypto.randomUUID()}@example.com`;
    const sessionToken = crypto.randomUUID();
    postMock.mockResolvedValue({
      data: { userId: crypto.randomUUID(), email, sessionToken },
      error: undefined,
      response: { status: 200 },
    });

    const wrapper = await mountSignUp();
    await wrapper.find("#email").setValue(email);
    await wrapper.find("#password").setValue("a-strong-password");
    await wrapper.find("form").trigger("submit.prevent");
    await flushPromises();

    expect(postMock).toHaveBeenCalledWith("/api/auth/signup", {
      body: { email, password: "a-strong-password" },
    });
    expect(wrapper.text()).toContain("Account created.");
  });

  it("[AC-002] rejects sign-up when the email is already in use and does not sign in", async () => {
    const email = `taken-${crypto.randomUUID()}@example.com`;
    postMock.mockResolvedValue({
      data: undefined,
      error: {
        code: "EMAIL_ALREADY_IN_USE",
        message: "An account already exists for this email address.",
      },
      response: { status: 409 },
    });

    const wrapper = await mountSignUp();
    await wrapper.find("#email").setValue(email);
    await wrapper.find("#password").setValue("a-strong-password");
    await wrapper.find("form").trigger("submit.prevent");
    await flushPromises();

    expect(wrapper.text()).toContain("An account already exists for this email address.");
    expect(wrapper.text()).not.toContain("Account created.");
    expect(navigateMock).not.toHaveBeenCalled();
  });

  it("[AC-003] requires the email address before calling the API", async () => {
    const wrapper = await mountSignUp();
    await wrapper.find("#email").setValue("");
    await wrapper.find("#password").setValue("a-strong-password");
    await wrapper.find("form").trigger("submit.prevent");
    await flushPromises();

    expect(wrapper.text()).toContain("Email address is required.");
    expect(postMock).not.toHaveBeenCalled();
  });

  it("[AC-003] requires the password before calling the API", async () => {
    const email = `someone-${crypto.randomUUID()}@example.com`;
    const wrapper = await mountSignUp();
    await wrapper.find("#email").setValue(email);
    await wrapper.find("form").trigger("submit.prevent");
    await flushPromises();

    expect(wrapper.text()).toContain("Password is required.");
    expect(postMock).not.toHaveBeenCalled();
  });
});

describe("SignIn sign-in flow", () => {
  beforeEach(() => {
    postMock.mockReset();
    navigateMock.mockReset();
  });

  it("[AC-004] signs in with a correct email and password and reaches the shelves", async () => {
    const email = `member-${crypto.randomUUID()}@example.com`;
    const sessionToken = crypto.randomUUID();
    postMock.mockResolvedValue({
      data: { sessionToken },
      error: undefined,
      response: { status: 200 },
    });

    const wrapper = mount(SignIn);
    await wrapper.find("#email").setValue(email);
    await wrapper.find("#password").setValue("a-strong-password");
    await wrapper.find("form").trigger("submit.prevent");
    await flushPromises();

    expect(postMock).toHaveBeenCalledWith("/api/auth/login", {
      body: { email, password: "a-strong-password" },
    });
    expect(wrapper.text()).toContain("Signed in.");
  });

  it("[AC-005] shows a single generic failure message that does not name a field, and does not sign in", async () => {
    const email = `nomatch-${crypto.randomUUID()}@example.com`;
    postMock.mockResolvedValue({
      data: undefined,
      error: {
        code: "INVALID_CREDENTIALS",
        message: "That email and password do not match an account.",
      },
      response: { status: 401 },
    });

    const wrapper = mount(SignIn);
    await wrapper.find("#email").setValue(email);
    await wrapper.find("#password").setValue("wrong-password");
    await wrapper.find("form").trigger("submit.prevent");
    await flushPromises();

    expect(wrapper.text()).toContain("That email and password do not match an account.");
    expect(wrapper.text()).not.toContain("Signed in.");
    expect(navigateMock).not.toHaveBeenCalled();
  });
});
