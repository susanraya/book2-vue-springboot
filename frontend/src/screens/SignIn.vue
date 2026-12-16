<script setup>
/* eslint-disable @typescript-eslint/no-unused-vars -- generated imports, matched generously */
import { ref, reactive, computed, watch, onMounted, onUnmounted, nextTick } from "vue";
import { Button, Card, Input, Label, Checkbox } from "@/lib/ui";
import { Icons } from "@/lib/icons";
import { brand } from "@/lib/brand";
import { useNavigate } from "@/lib/navigate";
import { api } from "@/api/client";
import { setSessionToken } from "@/lib/api";

const { IconX, IconClock, IconAlertCircle, IconCheckCircle } = Icons;
const navigate = useNavigate();

const EASE = "cubic-bezier(0.2, 0.75, 0.2, 1)";

const fg = brand.primaryColor;
const muted = brand.neutralColor;
const bg = brand.backgroundColor;
const hairline = "rgba(23, 23, 23, 0.10)";
const glass = {
  backgroundColor: "rgba(255, 255, 255, 0.62)",
  border: "1px solid rgba(23, 23, 23, 0.08)",
  boxShadow:
    "rgba(0, 0, 0, 0.05) 0px 1px 2px 0px, rgba(255, 255, 255, 0.35) 0px 1px 0px 0px inset, rgba(109, 108, 103, 0.15) 0px -18px 28px -20px inset",
  backdropFilter: "blur(12px)",
};

// Accounts already in the users table on this demo instance.
const registeredEmails = [
  "susan.raya@quorq.ai",
  "nils.lindqvist@hemnet.se",
  "marta.oyelaran@proton.me",
  "ishaan.dev@fastmail.com",
];

const mode = ref("signin");
const email = ref("susan.raya@quorq.ai");
const password = ref("");
const showPassword = ref(false);

const status = ref("idle"); // idle | loading | success
const errors = reactive({ email: "", password: "" });
const formError = ref("");
const sessionNotice = ref(true);
const ready = ref(false);
let timer = null;

onMounted(() => {
  ready.value = true;
});
onUnmounted(() => {
  if (timer) clearTimeout(timer);
});

const isSignUp = computed(() => mode.value === "signup");
const busy = computed(() => status.value === "loading");

const submitLabel = computed(() => {
  if (status.value === "loading") return isSignUp.value ? "Creating account" : "Signing in";
  return isSignUp.value ? "Create account" : "Sign in";
});

function setMode(next) {
  if (mode.value === next || busy.value) return;
  mode.value = next;
  errors.email = "";
  errors.password = "";
  formError.value = "";
}

watch(email, () => {
  errors.email = "";
  formError.value = "";
});
watch(password, () => {
  errors.password = "";
  formError.value = "";
});

function looksLikeEmail(value) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
}

function focusField(id) {
  nextTick(() => {
    const el = document.getElementById(id);
    if (el) el.focus();
  });
}

async function signUp(mail) {
  const { data, error, response } = await api.POST("/api/auth/signup", {
    body: { email: mail, password: password.value },
  });

  if (error) {
    status.value = "idle";
    if (response && response.status === 409) {
      formError.value = error.message || "An account already exists for this email address.";
      focusField("email");
    } else if (response && response.status === 400) {
      formError.value = error.message || "Email address and password are both required.";
      focusField("email");
    } else {
      formError.value = error.message || "Something went wrong. Try again.";
    }
    return;
  }

  if (data && data.sessionToken) setSessionToken(data.sessionToken);
  status.value = "success";
  timer = setTimeout(() => navigate("shelves"), 900);
}

function submit() {
  if (busy.value) return;
  formError.value = "";
  errors.email = "";
  errors.password = "";

  const mail = email.value.trim();
  if (!mail) errors.email = "Email address is required.";
  else if (!looksLikeEmail(mail)) errors.email = "Use an address like you@example.com.";

  if (!password.value) errors.password = "Password is required.";
  else if (isSignUp.value && password.value.length < 8)
    errors.password = "Use 8 characters or more.";

  if (errors.email) {
    focusField("email");
    return;
  }
  if (errors.password) {
    focusField("password");
    return;
  }

  status.value = "loading";

  if (isSignUp.value) {
    signUp(mail);
    return;
  }

  timer = setTimeout(() => {
    const known = registeredEmails.includes(mail.toLowerCase());
    if (known && password.value.length >= 8) {
      status.value = "success";
    } else {
      status.value = "idle";
      formError.value = "That email and password do not match an account.";
      focusField("password");
      return;
    }
    timer = setTimeout(() => navigate("shelves"), 900);
  }, 850);
}
</script>

<template>
  <div
    class="min-h-screen flex flex-col"
    :style="{ backgroundColor: bg, color: fg, fontFamily: brand.fontBody, fontSize: '16px' }"
  >
    <!-- Top bar -->
    <header class="w-full">
      <div
        class="mx-auto flex w-full max-w-[1040px] items-center justify-between px-[21px] py-[16px]"
      >
        <div class="flex items-center gap-[12px]">
          <span aria-hidden="true" class="flex h-9 items-end gap-[3px]">
            <span
              class="w-[5px] rounded-full"
              :style="{ height: '18px', backgroundColor: fg }"
            ></span>
            <span
              class="w-[5px] rounded-full"
              :style="{ height: '26px', backgroundColor: fg, opacity: 0.75 }"
            ></span>
            <span
              class="w-[5px] rounded-full"
              :style="{ height: '22px', backgroundColor: fg, opacity: 0.5 }"
            ></span>
            <span
              class="w-[5px] origin-bottom rounded-full"
              :style="{
                height: '20px',
                backgroundColor: fg,
                opacity: 0.3,
                transform: 'rotate(14deg)',
              }"
            ></span>
          </span>
          <span class="font-semibold tracking-tight" style="font-size: 16px"
            >book2 vue springboot</span
          >
        </div>
        <span
          class="hidden rounded-full px-[16px] py-[7px] sm:inline-block"
          :style="{
            fontSize: '15px',
            color: muted,
            border: '1px solid ' + hairline,
            backgroundColor: 'rgba(255,255,255,0.5)',
          }"
          >Free to use. No card, no billing.</span
        >
      </div>
    </header>

    <!-- Main -->
    <main class="flex flex-1 items-center justify-center px-[21px] py-[36px]">
      <div
        class="w-full max-w-[460px] transition-[opacity,transform] duration-[360ms] motion-reduce:transition-none"
        :style="{
          transitionTimingFunction: EASE,
          opacity: ready ? 1 : 0,
          transform: ready ? 'none' : 'translateY(10px)',
        }"
      >
        <!-- Why you are here -->
        <div
          v-if="sessionNotice"
          class="mb-[21px] flex items-start gap-[12px] rounded-[50px] px-[21px] py-[12px]"
          :style="{ border: '1px solid ' + hairline, backgroundColor: 'rgba(255,255,255,0.45)' }"
        >
          <IconClock
            class="mt-[2px] h-4 w-4 shrink-0"
            aria-hidden="true"
            :style="{ color: muted }"
          />
          <p class="flex-1" :style="{ fontSize: '15px', color: muted, lineHeight: 1.5 }">
            Your session ended, so that shelf is closed for now. Sign in to open it again.
          </p>
          <button
            type="button"
            class="rounded-full p-[7px] transition-colors duration-200 hover:bg-black/5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 motion-reduce:transition-none"
            :style="{ outlineColor: fg, transitionTimingFunction: EASE }"
            aria-label="Dismiss the session message"
            @click="sessionNotice = false"
          >
            <IconX class="h-4 w-4" aria-hidden="true" />
          </button>
        </div>

        <h1 class="font-semibold tracking-tight" style="font-size: 28px; line-height: 1.2">
          Your bookshelf, kept to yourself
        </h1>
        <p class="mt-[7px]" :style="{ fontSize: '16px', color: muted, lineHeight: 1.5 }">
          Shelves, titles and what you have finished reading. Only you can see them.
        </p>

        <!-- Card -->
        <section class="mt-[21px] p-[35px]" :style="{ ...glass, borderRadius: '50px' }">
          <h2 class="sr-only">{{ isSignUp ? "Create an account" : "Sign in to your shelves" }}</h2>

          <!-- Mode switch -->
          <div
            class="flex rounded-full p-[4px]"
            :style="{ border: '1px solid ' + hairline, backgroundColor: 'rgba(255,255,255,0.55)' }"
          >
            <button
              type="button"
              class="flex-1 rounded-full px-[16px] py-[10px] font-medium transition-all duration-200 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 motion-reduce:transition-none"
              :style="{
                fontSize: '15px',
                transitionTimingFunction: EASE,
                outlineColor: fg,
                backgroundColor: !isSignUp ? fg : 'transparent',
                color: !isSignUp ? bg : muted,
              }"
              :aria-pressed="!isSignUp"
              @click="setMode('signin')"
            >
              Sign in
            </button>
            <button
              type="button"
              class="flex-1 rounded-full px-[16px] py-[10px] font-medium transition-all duration-200 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 motion-reduce:transition-none"
              :style="{
                fontSize: '15px',
                transitionTimingFunction: EASE,
                outlineColor: fg,
                backgroundColor: isSignUp ? fg : 'transparent',
                color: isSignUp ? bg : muted,
              }"
              :aria-pressed="isSignUp"
              @click="setMode('signup')"
            >
              Create account
            </button>
          </div>

          <!-- Success -->
          <div v-if="status === 'success'" class="mt-[21px] text-center" role="status">
            <IconCheckCircle class="mx-auto h-8 w-8" aria-hidden="true" :style="{ color: fg }" />
            <p class="mt-[12px] font-medium" style="font-size: 16px">
              {{ isSignUp ? "Account created." : "Signed in." }}
            </p>
            <p class="mt-[7px]" :style="{ fontSize: '15px', color: muted }">
              Opening the shelves for {{ email.trim() }}.
            </p>
            <Button
              class="mt-[21px] w-full rounded-full px-[21px] py-[13px] font-medium"
              :style="{ backgroundColor: fg, color: bg, fontSize: '16px' }"
              @click="navigate('shelves')"
              >Go to my shelves</Button
            >
          </div>

          <!-- Form -->
          <form v-else class="mt-[21px]" novalidate @submit.prevent="submit">
            <div
              v-if="formError"
              class="mb-[16px] flex items-start gap-[12px] rounded-[16px] px-[16px] py-[12px]"
              role="alert"
              :style="{
                border: '1px solid rgba(23,23,23,0.25)',
                backgroundColor: 'rgba(23,23,23,0.05)',
              }"
            >
              <IconAlertCircle class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true" />
              <p :style="{ fontSize: '15px', lineHeight: 1.5 }">
                <span class="font-semibold">Not signed in.</span> {{ formError }}
              </p>
            </div>

            <div class="mb-[16px]">
              <Label for="email" class="mb-[7px] block font-medium" :style="{ fontSize: '15px' }"
                >Email address</Label
              >
              <Input
                id="email"
                v-model="email"
                type="email"
                autocomplete="email"
                :disabled="busy"
                class="h-12 w-full rounded-full px-[21px] transition-colors duration-200 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 motion-reduce:transition-none disabled:opacity-60"
                :style="{
                  fontSize: '16px',
                  color: fg,
                  backgroundColor: 'rgba(255,255,255,0.8)',
                  border:
                    '1px solid ' + (errors.email ? 'rgba(23,23,23,0.55)' : 'rgba(23,23,23,0.12)'),
                  outlineColor: fg,
                  transitionTimingFunction: EASE,
                }"
                :aria-invalid="errors.email ? 'true' : 'false'"
                :aria-describedby="errors.email ? 'email-error' : undefined"
              />
              <p
                v-if="errors.email"
                id="email-error"
                class="mt-[7px] flex items-center gap-[7px]"
                :style="{ fontSize: '15px' }"
              >
                <IconAlertCircle class="h-4 w-4 shrink-0" aria-hidden="true" />{{ errors.email }}
              </p>
            </div>

            <div>
              <Label for="password" class="mb-[7px] block font-medium" :style="{ fontSize: '15px' }"
                >Password</Label
              >
              <p v-if="isSignUp" class="mb-[7px]" :style="{ fontSize: '15px', color: muted }">
                8 characters or more. Stored hashed, never in plain text.
              </p>
              <Input
                id="password"
                v-model="password"
                :type="showPassword ? 'text' : 'password'"
                :autocomplete="isSignUp ? 'new-password' : 'current-password'"
                :placeholder="isSignUp ? 'Choose a password' : 'Your password'"
                :disabled="busy"
                class="h-12 w-full rounded-full px-[21px] transition-colors duration-200 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 motion-reduce:transition-none disabled:opacity-60"
                :style="{
                  fontSize: '16px',
                  color: fg,
                  backgroundColor: 'rgba(255,255,255,0.8)',
                  border:
                    '1px solid ' +
                    (errors.password ? 'rgba(23,23,23,0.55)' : 'rgba(23,23,23,0.12)'),
                  outlineColor: fg,
                  transitionTimingFunction: EASE,
                }"
                :aria-invalid="errors.password ? 'true' : 'false'"
                :aria-describedby="errors.password ? 'password-error' : undefined"
              />
              <p
                v-if="errors.password"
                id="password-error"
                class="mt-[7px] flex items-center gap-[7px]"
                :style="{ fontSize: '15px' }"
              >
                <IconAlertCircle class="h-4 w-4 shrink-0" aria-hidden="true" />{{ errors.password }}
              </p>
            </div>

            <div class="mt-[16px] flex items-center gap-[12px] px-[7px]">
              <Checkbox
                id="show-password"
                v-model="showPassword"
                :disabled="busy"
                :style="{ accentColor: fg }"
              />
              <Label for="show-password" :style="{ fontSize: '15px', color: muted }"
                >Show password</Label
              >
            </div>

            <Button
              type="submit"
              class="mt-[21px] flex h-12 w-full items-center justify-center gap-[12px] rounded-full px-[21px] font-medium transition-[opacity,transform] duration-200 hover:opacity-90 active:scale-[0.99] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 motion-reduce:transition-none"
              :style="{
                backgroundColor: fg,
                color: bg,
                fontSize: '16px',
                outlineColor: fg,
                transitionTimingFunction: EASE,
                opacity: busy ? 0.75 : 1,
              }"
              :disabled="busy"
            >
              <span
                v-if="busy"
                aria-hidden="true"
                class="h-4 w-4 animate-spin rounded-full motion-reduce:animate-none"
                :style="{ border: '2px solid rgba(243,243,241,0.35)', borderTopColor: bg }"
              ></span>
              {{ submitLabel }}
            </Button>

            <p
              class="mt-[16px] text-center"
              :style="{ fontSize: '15px', color: muted, lineHeight: 1.5 }"
            >
              <template v-if="isSignUp">
                A new account starts with no shelves. You make the first one after signing up.
              </template>
              <template v-else>
                New here?
                <button
                  type="button"
                  class="rounded-full px-[7px] py-[4px] font-medium underline underline-offset-4 transition-colors duration-200 hover:bg-black/5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 motion-reduce:transition-none"
                  :style="{ color: fg, outlineColor: fg, transitionTimingFunction: EASE }"
                  @click="setMode('signup')"
                >
                  Create an account
                </button>
              </template>
            </p>
          </form>
        </section>

        <!-- Account recovery note: there is no reset flow, and that is deliberate -->
        <div class="mt-[21px] flex items-start gap-[12px] px-[21px]">
          <IconAlertCircle
            class="mt-[2px] h-4 w-4 shrink-0"
            aria-hidden="true"
            :style="{ color: muted }"
          />
          <p :style="{ fontSize: '15px', color: muted, lineHeight: 1.5 }">
            book2 vue springboot sends no email, so there is no password reset. Keep your password
            in a password manager.
          </p>
        </div>
      </div>
    </main>

    <!-- Footer -->
    <footer class="w-full">
      <div class="mx-auto w-full max-w-[1040px] px-[21px] pb-[36px] pt-[16px]">
        <div :style="{ borderTop: '1px solid ' + hairline }"></div>
        <p class="mt-[16px]" :style="{ fontSize: '15px', color: muted }">
          book2 vue springboot. Shelves and books stay on your own account, up to 50 books a shelf.
        </p>
      </div>
    </footer>
  </div>
</template>
