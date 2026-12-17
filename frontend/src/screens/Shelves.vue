<script setup>
import { ref, computed, onMounted } from "vue";
import { Button, Input, Label, Badge, Empty } from "@/lib/ui";
import { Icons } from "@/lib/icons";
import { brand } from "@/lib/brand";
import { useNavigate } from "@/lib/navigate";
import { api } from "@/api/client";
import { clearSessionToken } from "@/lib/api";

const {
  IconPlus,
  IconX,
  IconChevronRight,
  IconClock,
  IconTrash,
  IconEdit,
  IconAlertCircle,
  IconCheckCircle,
} = Icons;
const navigate = useNavigate();

const MAX_NAME = 100;
const MAX_BOOKS_PER_SHELF = 50;
const account = "susan.raya@quorq.ai";

const hair = "rgba(23,23,23,0.12)";
const glass = "rgba(255,255,255,0.55)";
const glassStrong = "rgba(255,255,255,0.78)";
const lift = "rgba(0, 0, 0, 0.05) 0px 1px 2px 0px, rgba(255, 255, 255, 0.35) 0px 1px 0px 0px inset";
const ease =
  "transition-all duration-[360ms] ease-[cubic-bezier(0.2,0.75,0.2,1)] motion-reduce:transition-none";
const focusRing =
  "outline-none focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2";

const shelves = ref([]);

const isLoading = ref(true);
const loadError = ref("");
const stale = ref(false);
const syncedLabel = ref("09:12 this morning");
const query = ref("");
const draftName = ref("");
const createError = ref("");
const flash = ref("");
const notice = ref("");
const editingId = ref(null);
const editName = ref("");
const editError = ref("");
const confirmId = ref(null);
const enteringId = ref(null);
const nameInput = ref(null);

// My shelves only ever lists the signed-in user's own shelves: the server scopes the
// list to the caller, so there is nothing to filter here. AC-016, AC-017.
async function load() {
  isLoading.value = true;
  loadError.value = "";
  const { data, error } = await api.GET("/api/shelves");
  if (error) {
    loadError.value = "Something went wrong loading your shelves. Try again.";
    isLoading.value = false;
    return;
  }
  shelves.value = (data ?? []).map((s) => ({
    id: s.shelfId ?? "",
    name: s.name ?? "",
    bookCount: 0,
    createdAt: "",
  }));
  isLoading.value = false;
}

onMounted(load);

const filtered = computed(() => {
  const q = query.value.trim().toLowerCase();
  if (!q) return shelves.value;
  return shelves.value.filter((s) => s.name.toLowerCase().includes(q));
});

function basicNameProblem(name) {
  const trimmed = name.trim();
  if (!trimmed) return "Enter a name for the shelf.";
  if (trimmed.length > MAX_NAME)
    return "Keep the name to " + MAX_NAME + " characters. That one is " + trimmed.length + ".";
  return "";
}

// Creating a shelf goes through the API so a name already used by the signed-in user is
// rejected server-side: a successful creation still adds the new shelf locally. AC-014.
async function createShelf() {
  notice.value = "";
  const trimmed = draftName.value.trim();
  const problem = basicNameProblem(draftName.value);
  createError.value = problem;
  if (problem) return;

  const { data, error } = await api.POST("/api/shelves", { body: { name: trimmed } });
  if (error) {
    createError.value =
      error.code === "SHELF_NAME_ALREADY_USED"
        ? 'That name is taken. You already have a shelf called "' + trimmed + '".'
        : "Something went wrong creating the shelf. Try again.";
    return;
  }

  createError.value = "";
  const shelf = {
    id: data?.shelfId ?? Date.now(),
    name: data?.name ?? trimmed,
    bookCount: 0,
    createdAt: "16 Dec 2026",
  };
  shelves.value = [shelf, ...shelves.value];
  enteringId.value = shelf.id;
  requestAnimationFrame(() =>
    requestAnimationFrame(() => {
      enteringId.value = null;
    }),
  );
  flash.value = 'Shelf "' + shelf.name + '" created. It is empty for now.';
  draftName.value = "";
}

function startRename(shelf) {
  confirmId.value = null;
  editingId.value = shelf.id;
  editName.value = shelf.name;
  editError.value = "";
}

// Renaming goes through the API so a name already used by another of the user's
// shelves, or one that is empty or too long, is rejected server-side with the
// matching message. AC-018, AC-019, AC-020.
async function saveRename(shelf) {
  const problem = basicNameProblem(editName.value);
  editError.value = problem;
  if (problem) return;

  const trimmed = editName.value.trim();
  const { data, error } = await api.PATCH("/api/shelves/{shelfId}", {
    params: { path: { shelfId: shelf.id } },
    body: { name: trimmed },
  });
  if (error) {
    editError.value =
      error.code === "SHELF_NAME_ALREADY_USED"
        ? 'That name is taken. You already have a shelf called "' + trimmed + '".'
        : error.message || "Something went wrong renaming the shelf. Try again.";
    return;
  }

  const old = shelf.name;
  shelf.name = data?.name ?? trimmed;
  editingId.value = null;
  editError.value = "";
  flash.value = 'Renamed "' + old + '" to "' + shelf.name + '".';
}

function askDelete(shelf) {
  editingId.value = null;
  confirmId.value = shelf.id;
  flash.value = "";
}

// Deleting a shelf goes through the API: a successful delete removes the shelf (and so
// its books) from the displayed list without touching any other shelf. AC-021, AC-022.
async function deleteShelf(shelf) {
  const { error } = await api.DELETE("/api/shelves/{shelfId}", {
    params: { path: { shelfId: shelf.id } },
  });
  confirmId.value = null;
  if (error) {
    notice.value =
      error.code === "SHELF_NOT_FOUND"
        ? '"' +
          shelf.name +
          '" was already gone. It was deleted from another sign-in, so there was nothing to find. Your list is up to date now.'
        : "Something went wrong deleting the shelf. Try again.";
    if (error.code === "SHELF_NOT_FOUND") {
      shelves.value = shelves.value.filter((s) => s.id !== shelf.id);
    }
    flash.value = "";
    return;
  }

  shelves.value = shelves.value.filter((s) => s.id !== shelf.id);
  notice.value = "";
  flash.value =
    'Deleted "' +
    shelf.name +
    '" and its ' +
    shelf.bookCount +
    " " +
    (shelf.bookCount === 1 ? "book" : "books") +
    ".";
}

async function refresh() {
  stale.value = false;
  syncedLabel.value = "just now";
  notice.value = "";
  await load();
}

function focusNameField() {
  const el = nameInput.value;
  const node = el && el.$el ? el.$el : el;
  if (node && node.focus) node.focus();
}

// Signing out ends the session server-side and clears the locally stored token before
// returning to the sign-in page, whatever the server answers with. AC-006.
async function signOut() {
  try {
    await api.POST("/api/auth/logout");
  } finally {
    clearSessionToken();
    navigate("sign-in");
  }
}
</script>

<template>
  <div
    class="min-h-full w-full"
    :style="{
      backgroundColor: brand.backgroundColor,
      color: brand.primaryColor,
      fontFamily: brand.fontBody,
    }"
  >
    <div class="mx-auto w-full max-w-[880px] px-[21px] pb-[36px] pt-[35px]">
      <header class="flex flex-wrap items-end justify-between gap-[16px]">
        <div>
          <h1
            class="text-[36px] font-semibold leading-[1.1] tracking-[-0.02em]"
            :style="{ fontFamily: brand.fontHeading }"
          >
            My shelves
          </h1>
          <p class="mt-[7px] text-[15px]" :style="{ color: brand.neutralColor }">
            Signed in as {{ account }}. Only you can see these shelves.
          </p>
        </div>
        <button
          type="button"
          class="h-11 rounded-[99px] px-[21px] text-[15px] font-medium hover:bg-white active:translate-y-[1px] motion-reduce:active:translate-y-0"
          :class="[ease, focusRing]"
          :style="{
            background: glass,
            border: '1px solid ' + hair,
            boxShadow: lift,
            outlineColor: brand.accentColor,
          }"
          data-testid="sign-out-btn"
          @click="signOut"
        >
          Sign out
        </button>
      </header>

      <!-- stale / offline, calm -->
      <p
        v-if="stale"
        class="mt-[21px] flex flex-wrap items-center gap-[12px] rounded-[99px] px-[21px] py-[12px] text-[15px]"
        :style="{ border: '1px dashed ' + hair, color: brand.neutralColor }"
      >
        <IconClock class="h-4 w-4 shrink-0" aria-hidden="true" />
        <span>Working from a saved copy. Last synced {{ syncedLabel }}.</span>
        <button
          type="button"
          class="font-medium underline underline-offset-4 rounded-[99px] px-[7px]"
          :class="focusRing"
          :style="{ color: brand.primaryColor, outlineColor: brand.accentColor }"
          @click="refresh"
        >
          Sync now
        </button>
      </p>

      <!-- create a shelf: the primary action -->
      <section
        class="mt-[21px] rounded-[99px] px-[35px] py-[21px]"
        :style="{ background: glassStrong, border: '1px solid ' + hair, boxShadow: lift }"
        aria-labelledby="create-heading"
      >
        <h2 id="create-heading" class="text-[16px] font-semibold">Start a new shelf</h2>
        <form
          class="mt-[12px] flex flex-wrap items-end gap-[12px]"
          novalidate
          @submit.prevent="createShelf"
        >
          <div class="min-w-[220px] flex-1">
            <Label for="shelf-name" class="block text-[15px] font-medium">Shelf name</Label>
            <Input
              id="shelf-name"
              ref="nameInput"
              v-model="draftName"
              type="text"
              autocomplete="off"
              :aria-invalid="createError ? 'true' : 'false'"
              aria-describedby="shelf-name-help"
              class="mt-[7px] h-11 w-full rounded-[99px] bg-white px-[21px] text-[16px]"
              :class="focusRing"
              :style="{
                border: '1px solid ' + (createError ? brand.primaryColor : hair),
                color: brand.primaryColor,
                outlineColor: brand.accentColor,
              }"
            />
          </div>
          <Button
            type="submit"
            class="h-11 rounded-[99px] px-[35px] text-[15px] font-semibold active:translate-y-[1px] motion-reduce:active:translate-y-0"
            :class="[ease, focusRing]"
            :style="{
              backgroundColor: brand.primaryColor,
              color: brand.backgroundColor,
              outlineColor: brand.accentColor,
              boxShadow: lift,
            }"
          >
            <IconPlus class="mr-[7px] inline h-4 w-4" aria-hidden="true" />Create shelf
          </Button>
        </form>
        <p
          id="shelf-name-help"
          class="mt-[7px] px-[21px] text-[15px]"
          style="font-variant-numeric: tabular-nums"
          :style="{ color: brand.neutralColor }"
        >
          Up to {{ MAX_NAME }} characters, and different from your other shelf names.
          {{ draftName.trim().length }}/{{ MAX_NAME }} used.
        </p>
        <p
          v-if="createError"
          class="mt-[7px] flex items-start gap-[7px] px-[21px] text-[15px] font-medium"
          role="alert"
        >
          <IconAlertCircle class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true" />
          <span>{{ createError }}</span>
        </p>
      </section>

      <p
        v-if="flash"
        class="mt-[16px] flex items-center gap-[12px] rounded-[99px] px-[21px] py-[12px] text-[15px]"
        :class="ease"
        :style="{ background: glass, border: '1px solid ' + hair }"
        role="status"
      >
        <IconCheckCircle class="h-4 w-4 shrink-0" aria-hidden="true" />
        <span class="flex-1">{{ flash }}</span>
        <button
          type="button"
          class="h-11 w-11 shrink-0 rounded-[99px] grid place-items-center"
          :class="focusRing"
          :style="{ outlineColor: brand.accentColor }"
          aria-label="Dismiss this message"
          @click="flash = ''"
        >
          <IconX class="h-4 w-4" aria-hidden="true" />
        </button>
      </p>

      <p
        v-if="notice"
        class="mt-[16px] flex items-start gap-[12px] rounded-[35px] px-[21px] py-[16px] text-[15px]"
        role="alert"
        :style="{ border: '1px solid ' + brand.primaryColor }"
      >
        <IconAlertCircle class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true" />
        <span class="flex-1">{{ notice }}</span>
        <button
          type="button"
          class="h-11 w-11 shrink-0 rounded-[99px] grid place-items-center"
          :class="focusRing"
          :style="{ outlineColor: brand.accentColor }"
          aria-label="Dismiss this notice"
          @click="notice = ''"
        >
          <IconX class="h-4 w-4" aria-hidden="true" />
        </button>
      </p>

      <!-- the shelves -->
      <section class="mt-[36px]" aria-labelledby="list-heading">
        <div class="flex flex-wrap items-end justify-between gap-[12px]">
          <h2
            id="list-heading"
            class="text-[16px] font-semibold"
            style="font-variant-numeric: tabular-nums"
          >
            {{ shelves.length }} {{ shelves.length === 1 ? "shelf" : "shelves" }}
          </h2>
          <div>
            <Label
              for="shelf-filter"
              class="block text-[15px]"
              :style="{ color: brand.neutralColor }"
              >Find a shelf</Label
            >
            <Input
              id="shelf-filter"
              v-model="query"
              type="search"
              class="mt-[7px] h-11 w-[240px] max-w-full rounded-[99px] bg-white px-[21px] text-[15px]"
              :class="focusRing"
              :style="{
                border: '1px solid ' + hair,
                color: brand.primaryColor,
                outlineColor: brand.accentColor,
              }"
            />
          </div>
        </div>

        <!-- loading -->
        <ul v-if="isLoading" class="mt-[16px] space-y-[12px]" aria-hidden="true">
          <li
            v-for="n in 4"
            :key="n"
            class="h-[76px] rounded-[99px] animate-pulse motion-reduce:animate-none"
            :style="{ background: glass, border: '1px solid ' + hair }"
          ></li>
        </ul>
        <p v-if="isLoading" class="sr-only" role="status">Loading your shelves.</p>

        <!-- error loading shelves -->
        <div
          v-else-if="loadError"
          class="mt-[16px] flex flex-wrap items-center gap-[12px] rounded-[35px] px-[21px] py-[16px] text-[15px]"
          role="alert"
          data-testid="shelves-load-error"
          :style="{ border: '1px solid ' + brand.primaryColor }"
        >
          <IconAlertCircle class="h-4 w-4 shrink-0" aria-hidden="true" />
          <span class="flex-1">{{ loadError }}</span>
          <Button
            type="button"
            class="h-11 rounded-[99px] px-[21px] text-[15px] font-medium"
            :class="[ease, focusRing]"
            :style="{
              background: glassStrong,
              border: '1px solid ' + hair,
              color: brand.primaryColor,
              outlineColor: brand.accentColor,
            }"
            @click="load"
            >Try again</Button
          >
        </div>

        <!-- first use -->
        <div
          v-else-if="shelves.length === 0"
          class="mt-[16px] rounded-[35px] px-[21px] py-[36px]"
          :style="{ background: glass, border: '1px solid ' + hair }"
        >
          <Empty
            title="Nothing on the shelves yet"
            description="Shelves are how you group your books: one for the bedside pile, one for what you have finished. Name your first one above."
          >
            <template #action>
              <Button
                class="h-11 rounded-[99px] px-[35px] text-[15px] font-semibold"
                :class="[ease, focusRing]"
                :style="{
                  backgroundColor: brand.primaryColor,
                  color: brand.backgroundColor,
                  outlineColor: brand.accentColor,
                }"
                @click="focusNameField"
                >Name your first shelf</Button
              >
            </template>
          </Empty>
        </div>

        <!-- no results -->
        <div
          v-else-if="filtered.length === 0"
          class="mt-[16px] rounded-[35px] px-[21px] py-[36px]"
          :style="{ background: glass, border: '1px solid ' + hair }"
        >
          <Empty
            title="No shelf matches that"
            :description="
              'None of your shelves have &quot;' +
              query.trim() +
              '&quot; in the name. Try part of a word, or clear the box.'
            "
          >
            <template #action>
              <Button
                class="h-11 rounded-[99px] px-[35px] text-[15px] font-medium"
                :class="[ease, focusRing]"
                :style="{
                  background: glassStrong,
                  border: '1px solid ' + hair,
                  color: brand.primaryColor,
                  outlineColor: brand.accentColor,
                }"
                @click="query = ''"
                >Clear the filter</Button
              >
            </template>
          </Empty>
        </div>

        <!-- rows -->
        <ul v-else class="mt-[16px] space-y-[12px]">
          <li
            v-for="s in filtered"
            :key="s.id"
            :class="[
              ease,
              enteringId === s.id ? 'opacity-0 -translate-y-[12px]' : 'opacity-100 translate-y-0',
            ]"
          >
            <div
              class="rounded-[35px]"
              :style="{ background: glass, border: '1px solid ' + hair, boxShadow: lift }"
            >
              <!-- default row -->
              <div
                v-if="editingId !== s.id"
                class="flex flex-wrap items-center gap-[12px] px-[21px] py-[16px]"
              >
                <button
                  type="button"
                  class="flex min-w-0 flex-1 flex-col items-start gap-[2px] rounded-[35px] px-[7px] py-[4px] text-left hover:bg-white/70"
                  :class="[ease, focusRing]"
                  :style="{ outlineColor: brand.accentColor }"
                  @click="navigate('shelf-detail')"
                >
                  <span class="flex items-center gap-[7px] text-[16px] font-medium">
                    {{ s.name }}
                    <IconChevronRight class="h-4 w-4" aria-hidden="true" />
                  </span>
                  <span
                    class="text-[15px]"
                    style="font-variant-numeric: tabular-nums"
                    :style="{ color: brand.neutralColor }"
                  >
                    {{ s.bookCount }} of {{ MAX_BOOKS_PER_SHELF }} books, started {{ s.createdAt }}
                  </span>
                </button>

                <Badge
                  v-if="s.bookCount >= MAX_BOOKS_PER_SHELF"
                  class="rounded-[99px] px-[12px] py-[4px] text-[15px] font-medium"
                  :style="{ backgroundColor: brand.primaryColor, color: brand.backgroundColor }"
                  >Shelf full</Badge
                >

                <span
                  class="hidden h-[3px] w-[64px] overflow-hidden rounded-[99px] sm:block"
                  :style="{ background: hair }"
                  aria-hidden="true"
                >
                  <span
                    class="block h-full rounded-[99px]"
                    :style="{
                      width:
                        Math.max(4, Math.round((s.bookCount / MAX_BOOKS_PER_SHELF) * 100)) + '%',
                      backgroundColor: brand.primaryColor,
                    }"
                  ></span>
                </span>

                <span class="flex items-center gap-[7px]">
                  <button
                    type="button"
                    class="grid h-11 w-11 place-items-center rounded-[99px] hover:bg-white"
                    :class="[ease, focusRing]"
                    :style="{ border: '1px solid ' + hair, outlineColor: brand.accentColor }"
                    :aria-label="'Rename the shelf ' + s.name"
                    @click="startRename(s)"
                  >
                    <IconEdit class="h-4 w-4" aria-hidden="true" />
                  </button>
                  <button
                    type="button"
                    class="grid h-11 w-11 place-items-center rounded-[99px] hover:bg-white"
                    :class="[ease, focusRing]"
                    :style="{ border: '1px solid ' + hair, outlineColor: brand.accentColor }"
                    :aria-label="'Delete the shelf ' + s.name"
                    @click="askDelete(s)"
                  >
                    <IconTrash class="h-4 w-4" aria-hidden="true" />
                  </button>
                </span>
              </div>

              <!-- rename -->
              <form v-else class="px-[21px] py-[16px]" novalidate @submit.prevent="saveRename(s)">
                <Label :for="'rename-' + s.id" class="block text-[15px] font-medium"
                  >New name for "{{ s.name }}"</Label
                >
                <div class="mt-[7px] flex flex-wrap items-center gap-[12px]">
                  <Input
                    :id="'rename-' + s.id"
                    v-model="editName"
                    type="text"
                    autocomplete="off"
                    :aria-invalid="editError ? 'true' : 'false'"
                    class="h-11 min-w-[200px] flex-1 rounded-[99px] bg-white px-[21px] text-[16px]"
                    :class="focusRing"
                    :style="{
                      border: '1px solid ' + (editError ? brand.primaryColor : hair),
                      color: brand.primaryColor,
                      outlineColor: brand.accentColor,
                    }"
                    @keydown.esc="editingId = null"
                  />
                  <Button
                    type="submit"
                    class="h-11 rounded-[99px] px-[21px] text-[15px] font-semibold"
                    :class="[ease, focusRing]"
                    :style="{
                      backgroundColor: brand.primaryColor,
                      color: brand.backgroundColor,
                      outlineColor: brand.accentColor,
                    }"
                    >Save name</Button
                  >
                  <Button
                    type="button"
                    class="h-11 rounded-[99px] px-[21px] text-[15px] font-medium"
                    :class="[ease, focusRing]"
                    :style="{
                      background: glassStrong,
                      border: '1px solid ' + hair,
                      color: brand.primaryColor,
                      outlineColor: brand.accentColor,
                    }"
                    @click="editingId = null"
                    >Keep "{{ s.name }}"</Button
                  >
                </div>
                <p
                  v-if="editError"
                  class="mt-[7px] flex items-start gap-[7px] px-[21px] text-[15px] font-medium"
                  role="alert"
                >
                  <IconAlertCircle class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true" />
                  <span>{{ editError }}</span>
                </p>
              </form>

              <!-- delete confirm -->
              <div
                v-if="confirmId === s.id"
                class="px-[21px] pb-[16px]"
                role="alertdialog"
                :aria-label="'Confirm deleting ' + s.name"
              >
                <div
                  class="rounded-[35px] px-[21px] py-[16px]"
                  :style="{ border: '1px solid ' + brand.primaryColor }"
                >
                  <p class="text-[15px]">
                    Delete "{{ s.name }}"? Its {{ s.bookCount }}
                    {{ s.bookCount === 1 ? "book goes" : "books go" }} with it, and that cannot be
                    undone.
                  </p>
                  <div class="mt-[12px] flex flex-wrap gap-[12px]">
                    <Button
                      class="h-11 rounded-[99px] px-[21px] text-[15px] font-semibold"
                      :class="[ease, focusRing]"
                      :style="{
                        backgroundColor: brand.primaryColor,
                        color: brand.backgroundColor,
                        outlineColor: brand.accentColor,
                      }"
                      @click="deleteShelf(s)"
                      >Delete shelf</Button
                    >
                    <Button
                      class="h-11 rounded-[99px] px-[21px] text-[15px] font-medium"
                      :class="[ease, focusRing]"
                      :style="{
                        background: glassStrong,
                        border: '1px solid ' + hair,
                        color: brand.primaryColor,
                        outlineColor: brand.accentColor,
                      }"
                      @click="confirmId = null"
                      >Cancel</Button
                    >
                  </div>
                </div>
              </div>
            </div>
          </li>
        </ul>
      </section>

      <footer
        class="mt-[36px] border-t pt-[16px] text-[15px]"
        :style="{ borderColor: hair, color: brand.neutralColor }"
      >
        book2 vue springboot. Free to use, every shelf private to your account.
      </footer>
    </div>
  </div>
</template>
