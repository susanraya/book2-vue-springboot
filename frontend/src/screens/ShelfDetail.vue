<script setup>
import { ref, reactive, computed, onUnmounted, nextTick } from "vue";
import { Button, Input, Label, Empty } from "@/lib/ui";
import { Icons } from "@/lib/icons";
import { brand } from "@/lib/brand";
import { useNavigate } from "@/lib/navigate";

const {
  IconPlus,
  IconCheck,
  IconClock,
  IconTrash,
  IconArrowLeft,
  IconAlertCircle,
  IconCheckCircle,
} = Icons;
const navigate = useNavigate();

const MAX_BOOKS_PER_SHELF = 50;

const reduce =
  typeof window !== "undefined" &&
  window.matchMedia &&
  window.matchMedia("(prefers-reduced-motion: reduce)").matches;

const ease = reduce ? "none" : "all 200ms cubic-bezier(0.2, 0.75, 0.2, 1)";
const surface = `color-mix(in srgb, white 70%, ${brand.backgroundColor})`;
const surfaceUp = `color-mix(in srgb, white 88%, ${brand.backgroundColor})`;
const hairline = `color-mix(in srgb, ${brand.neutralColor} 24%, transparent)`;
const faint = `color-mix(in srgb, ${brand.primaryColor} 7%, transparent)`;
const glass =
  "rgba(0, 0, 0, 0.05) 0px 1px 2px 0px, rgba(255, 255, 255, 0.35) 0px 1px 0px 0px inset";
const focusStyle = {
  "--tw-ring-color": brand.primaryColor,
  "--tw-ring-offset-color": brand.backgroundColor,
};

const shelf = reactive({ id: "shl_7f21", name: "Winter reading, 2026" });

let seed = 9;
const books = ref([
  {
    id: "bk_8",
    title: "Orbital",
    author: "Samantha Harvey",
    is_read: false,
    created_at: "2026-12-15",
  },
  {
    id: "bk_7",
    title: "The Covenant of Water",
    author: "Abraham Verghese",
    is_read: true,
    created_at: "2026-12-12",
  },
  {
    id: "bk_6",
    title: "Birnam Wood",
    author: "Eleanor Catton",
    is_read: false,
    created_at: "2026-12-09",
  },
  { id: "bk_5", title: "Trust", author: "Hernan Diaz", is_read: true, created_at: "2026-12-05" },
  {
    id: "bk_4",
    title: "The Wager",
    author: "David Grann",
    is_read: true,
    created_at: "2026-11-28",
  },
  {
    id: "bk_3",
    title: "Piranesi",
    author: "Susanna Clarke",
    is_read: false,
    created_at: "2026-11-21",
  },
  {
    id: "bk_2",
    title: "Checkout 19",
    author: "Claire-Louise Bennett",
    is_read: true,
    created_at: "2026-11-14",
  },
  {
    id: "bk_1",
    title: "Small Things Like These",
    author: "Claire Keegan",
    is_read: false,
    created_at: "2026-11-02",
  },
]);

const title = ref("");
const author = ref("");
const errors = reactive({ title: "", author: "", form: "" });
const filter = ref("all");
const status = ref("ready");
const entering = ref(null);
const confirmId = ref(null);
const notice = ref("");
const syncedAt = ref("09:12");

const timers = [];
function later(fn, ms) {
  const t = setTimeout(fn, ms);
  timers.push(t);
  return t;
}
onUnmounted(() => timers.forEach(clearTimeout));

const readCount = computed(() => books.value.filter((b) => b.is_read).length);
const unreadCount = computed(() => books.value.length - readCount.value);
const atCapacity = computed(() => books.value.length >= MAX_BOOKS_PER_SHELF);
const fillPercent = computed(() =>
  Math.max(3, Math.round((books.value.length / MAX_BOOKS_PER_SHELF) * 100)),
);

const visible = computed(() => {
  if (filter.value === "read") return books.value.filter((b) => b.is_read);
  if (filter.value === "unread") return books.value.filter((b) => !b.is_read);
  return books.value;
});

const filters = computed(() => [
  { key: "all", label: "All books", count: books.value.length },
  { key: "unread", label: "Unread", count: unreadCount.value },
  { key: "read", label: "Read", count: readCount.value },
]);

const MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
function added(iso) {
  const [y, m, d] = iso.split("-");
  return `Added ${Number(d)} ${MONTHS[Number(m) - 1]} ${y}`;
}

function focusTitle() {
  const el = document.getElementById("book-title");
  if (el) el.focus();
}

function addBook() {
  errors.title = "";
  errors.author = "";
  errors.form = "";
  const t = title.value.trim();
  const a = author.value.trim();
  if (!t) errors.title = "A title is required.";
  if (!a) errors.author = "An author is required.";
  if (errors.title || errors.author) {
    notice.value = "";
    return;
  }
  if (atCapacity.value) {
    errors.form = `This shelf is full. It holds ${MAX_BOOKS_PER_SHELF} books and that is the limit. Delete a book to make room for "${t}".`;
    return;
  }
  const book = {
    id: "bk_" + seed++,
    title: t,
    author: a,
    is_read: false,
    created_at: "2026-12-16",
  };
  books.value.unshift(book);
  filter.value = "all";
  notice.value = `Added "${t}" to ${shelf.name}. It starts as unread.`;
  title.value = "";
  author.value = "";
  if (reduce) {
    entering.value = null;
  } else {
    entering.value = book.id;
    nextTick(() => later(() => (entering.value = null), 30));
  }
  nextTick(focusTitle);
}

function toggleRead(book) {
  book.is_read = !book.is_read;
  notice.value = book.is_read
    ? `"${book.title}" is marked read.`
    : `"${book.title}" is back on the unread pile.`;
}

function removeBook(book) {
  books.value = books.value.filter((b) => b.id !== book.id);
  confirmId.value = null;
  notice.value = `Deleted "${book.title}" from ${shelf.name}.`;
}

function refresh() {
  status.value = "loading";
  notice.value = "";
  later(() => {
    status.value = "ready";
    syncedAt.value = "09:41";
  }, 900);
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
    <div class="mx-auto w-full max-w-[880px] px-[16px] py-[36px] sm:px-[21px]">
      <!-- Header -->
      <header class="mb-[36px]">
        <Button
          class="inline-flex h-11 items-center gap-[7px] rounded-full px-[16px] text-[15px] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
          :style="{
            ...focusStyle,
            border: `1px solid ${hairline}`,
            backgroundColor: surface,
            color: brand.neutralColor,
            transition: ease,
            boxShadow: glass,
          }"
          @click="navigate('shelves')"
        >
          <IconArrowLeft class="h-4 w-4" aria-hidden="true" />
          All shelves
        </Button>

        <h1 class="mt-[21px] text-[32px] font-semibold leading-[1.2] tracking-[-0.02em]">
          {{ shelf.name }}
        </h1>

        <div class="mt-[12px] flex flex-wrap items-center gap-x-[16px] gap-y-[7px]">
          <p
            class="text-[15px]"
            :style="{ color: brand.neutralColor, fontVariantNumeric: 'tabular-nums' }"
          >
            {{ books.length }} of {{ MAX_BOOKS_PER_SHELF }} books, newest added first.
          </p>
          <span class="text-[15px]" :style="{ color: brand.neutralColor }" aria-hidden="true"
            >|</span
          >
          <p
            class="flex items-center gap-[7px] text-[15px]"
            :style="{ color: brand.neutralColor, fontVariantNumeric: 'tabular-nums' }"
          >
            <IconClock class="h-4 w-4" aria-hidden="true" />
            Saved at {{ syncedAt }}
          </p>
          <Button
            class="inline-flex h-11 items-center gap-[7px] rounded-full px-[16px] text-[15px] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 disabled:opacity-50"
            :style="{
              ...focusStyle,
              border: `1px solid ${hairline}`,
              backgroundColor: 'transparent',
              color: brand.primaryColor,
              transition: ease,
            }"
            :disabled="status === 'loading'"
            @click="refresh"
          >
            {{ status === "loading" ? "Refreshing" : "Refresh list" }}
          </Button>
        </div>

        <!-- Capacity meter: the shelf board -->
        <div class="mt-[21px]">
          <div
            class="h-[10px] w-full overflow-hidden rounded-full"
            :style="{ backgroundColor: faint, border: `1px solid ${hairline}` }"
            role="img"
            :aria-label="`Shelf capacity: ${books.length} of ${MAX_BOOKS_PER_SHELF} books used`"
          >
            <div
              class="h-full rounded-full"
              :style="{
                width: fillPercent + '%',
                backgroundColor: brand.primaryColor,
                transition: ease,
              }"
            ></div>
          </div>
        </div>
      </header>

      <!-- Add a book: the one thing this screen is for -->
      <section
        class="rounded-[36px] px-[21px] py-[21px] sm:px-[36px] sm:py-[36px]"
        :style="{ backgroundColor: surfaceUp, border: `1px solid ${hairline}`, boxShadow: glass }"
        aria-labelledby="add-book-heading"
      >
        <h2 id="add-book-heading" class="text-[16px] font-semibold">Add a book to this shelf</h2>
        <p class="mt-[7px] text-[15px]" :style="{ color: brand.neutralColor }">
          Title and author are kept exactly as you type them. After that, only the read state
          changes.
        </p>

        <form class="mt-[21px]" novalidate @submit.prevent="addBook">
          <div class="grid gap-[16px] sm:grid-cols-2">
            <div>
              <Label for="book-title" class="mb-[7px] block text-[15px] font-medium">Title</Label>
              <Input
                id="book-title"
                v-model="title"
                placeholder="The Hunter"
                class="h-12 w-full rounded-full px-[21px] text-[16px] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
                :style="{
                  ...focusStyle,
                  backgroundColor: surface,
                  border: `1px solid ${errors.title ? brand.primaryColor : hairline}`,
                  color: brand.primaryColor,
                  transition: ease,
                }"
                :aria-invalid="errors.title ? 'true' : 'false'"
                aria-describedby="title-error"
              />
              <p
                v-if="errors.title"
                id="title-error"
                class="mt-[7px] flex items-center gap-[7px] text-[15px] font-medium"
              >
                <IconAlertCircle class="h-4 w-4" aria-hidden="true" />{{ errors.title }}
              </p>
            </div>

            <div>
              <Label for="book-author" class="mb-[7px] block text-[15px] font-medium">Author</Label>
              <Input
                id="book-author"
                v-model="author"
                placeholder="Tana French"
                class="h-12 w-full rounded-full px-[21px] text-[16px] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
                :style="{
                  ...focusStyle,
                  backgroundColor: surface,
                  border: `1px solid ${errors.author ? brand.primaryColor : hairline}`,
                  color: brand.primaryColor,
                  transition: ease,
                }"
                :aria-invalid="errors.author ? 'true' : 'false'"
                aria-describedby="author-error"
              />
              <p
                v-if="errors.author"
                id="author-error"
                class="mt-[7px] flex items-center gap-[7px] text-[15px] font-medium"
              >
                <IconAlertCircle class="h-4 w-4" aria-hidden="true" />{{ errors.author }}
              </p>
            </div>
          </div>

          <p
            v-if="errors.form"
            class="mt-[16px] flex items-start gap-[7px] rounded-[21px] px-[16px] py-[12px] text-[15px]"
            :style="{ border: `1px solid ${brand.primaryColor}`, backgroundColor: faint }"
            role="alert"
          >
            <IconAlertCircle class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true" />
            <span>{{ errors.form }}</span>
          </p>

          <div class="mt-[21px] flex flex-wrap items-center gap-[12px]">
            <Button
              type="submit"
              class="inline-flex h-12 items-center gap-[7px] rounded-full px-[36px] text-[16px] font-medium focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 disabled:opacity-50"
              :style="{
                ...focusStyle,
                backgroundColor: brand.primaryColor,
                color: brand.backgroundColor,
                transition: ease,
                boxShadow: glass,
              }"
              :disabled="atCapacity"
            >
              <IconPlus class="h-4 w-4" aria-hidden="true" />
              Add book
            </Button>
            <p
              class="text-[15px]"
              :style="{ color: brand.neutralColor, fontVariantNumeric: 'tabular-nums' }"
            >
              {{
                atCapacity
                  ? "Shelf is full."
                  : `Room for ${MAX_BOOKS_PER_SHELF - books.length} more on this shelf.`
              }}
            </p>
          </div>
        </form>
      </section>

      <!-- Live region for toggles, adds and deletes -->
      <p
        v-if="notice"
        class="mt-[21px] flex items-center gap-[7px] rounded-full px-[21px] py-[12px] text-[15px]"
        :style="{ backgroundColor: faint, border: `1px solid ${hairline}`, transition: ease }"
        role="status"
      >
        <IconCheckCircle class="h-4 w-4 shrink-0" aria-hidden="true" />
        {{ notice }}
      </p>

      <!-- Filter -->
      <div class="mt-[36px] flex flex-wrap items-center gap-[7px]">
        <h2 class="mr-[12px] text-[16px] font-semibold">Books on this shelf</h2>
        <Button
          v-for="f in filters"
          :key="f.key"
          class="inline-flex h-11 items-center gap-[7px] rounded-full px-[16px] text-[15px] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
          :style="{
            ...focusStyle,
            transition: ease,
            border: `1px solid ${filter === f.key ? brand.primaryColor : hairline}`,
            backgroundColor: filter === f.key ? brand.primaryColor : 'transparent',
            color: filter === f.key ? brand.backgroundColor : brand.neutralColor,
          }"
          :aria-pressed="filter === f.key ? 'true' : 'false'"
          @click="filter = f.key"
        >
          {{ f.label }}
          <span :style="{ fontVariantNumeric: 'tabular-nums' }">{{ f.count }}</span>
        </Button>
      </div>

      <!-- Loading -->
      <ul v-if="status === 'loading'" class="mt-[21px] space-y-[12px]" aria-busy="true">
        <li
          v-for="n in 4"
          :key="n"
          class="animate-pulse rounded-full px-[21px] py-[16px]"
          :style="{ backgroundColor: surface, border: `1px solid ${hairline}` }"
        >
          <div class="h-[16px] w-[220px] rounded-full" :style="{ backgroundColor: faint }"></div>
          <div
            class="mt-[7px] h-[12px] w-[140px] rounded-full"
            :style="{ backgroundColor: faint }"
          ></div>
        </li>
        <li class="sr-only">Fetching the books on {{ shelf.name }}.</li>
      </ul>

      <!-- Empty: no books at all -->
      <div
        v-else-if="books.length === 0"
        class="mt-[21px] rounded-[36px] px-[21px] py-[36px]"
        :style="{ backgroundColor: surface, border: `1px solid ${hairline}`, boxShadow: glass }"
      >
        <Empty
          title="This shelf has no books yet"
          description="Add the first title and author above. New books land here newest first and start as unread."
        >
          <template #action>
            <Button
              class="inline-flex h-12 items-center gap-[7px] rounded-full px-[21px] text-[16px] font-medium focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
              :style="{
                ...focusStyle,
                backgroundColor: brand.primaryColor,
                color: brand.backgroundColor,
                transition: ease,
              }"
              @click="focusTitle"
            >
              <IconPlus class="h-4 w-4" aria-hidden="true" />
              Add the first book
            </Button>
          </template>
        </Empty>
      </div>

      <!-- Empty: filter matches nothing -->
      <div
        v-else-if="visible.length === 0"
        class="mt-[21px] rounded-[36px] px-[21px] py-[36px] text-center"
        :style="{ backgroundColor: surface, border: `1px solid ${hairline}` }"
      >
        <p class="text-[16px] font-semibold">
          {{
            filter === "read" ? "Nothing marked read on this shelf yet" : "Every book here is read"
          }}
        </p>
        <p
          class="mx-auto mt-[7px] max-w-[420px] text-[15px]"
          :style="{ color: brand.neutralColor }"
        >
          {{
            filter === "read"
              ? "Mark a book read when you finish it and it will show up here."
              : "Good run. Add another book above, or switch back to all books."
          }}
        </p>
        <Button
          class="mt-[16px] inline-flex h-11 items-center rounded-full px-[21px] text-[15px] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
          :style="{
            ...focusStyle,
            border: `1px solid ${hairline}`,
            color: brand.primaryColor,
            transition: ease,
          }"
          @click="filter = 'all'"
        >
          Show all books
        </Button>
      </div>

      <!-- The list -->
      <ul v-else class="mt-[21px] space-y-[12px]">
        <li
          v-for="book in visible"
          :key="book.id"
          class="flex flex-wrap items-center gap-[16px] rounded-[36px] px-[21px] py-[16px] sm:rounded-full"
          :style="{
            backgroundColor: book.is_read ? faint : surface,
            border: `1px solid ${hairline}`,
            boxShadow: glass,
            transition: ease,
            opacity: entering === book.id ? 0 : 1,
            transform: entering === book.id ? 'translateY(-8px)' : 'none',
          }"
        >
          <div class="min-w-[180px] flex-1">
            <p class="text-[16px] font-semibold leading-[1.4]">{{ book.title }}</p>
            <p
              class="mt-[2px] text-[15px] leading-[1.5]"
              :style="{ color: brand.neutralColor, fontVariantNumeric: 'tabular-nums' }"
            >
              {{ book.author }}. {{ added(book.created_at) }}
            </p>
          </div>

          <template v-if="confirmId === book.id">
            <div class="flex flex-wrap items-center gap-[12px]" @keydown.esc="confirmId = null">
              <p class="text-[15px] font-medium">Delete this book?</p>
              <Button
                class="inline-flex h-11 items-center rounded-full px-[21px] text-[15px] font-medium focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
                :style="{
                  ...focusStyle,
                  backgroundColor: brand.primaryColor,
                  color: brand.backgroundColor,
                  transition: ease,
                }"
                @click="removeBook(book)"
              >
                Yes, delete
              </Button>
              <Button
                class="inline-flex h-11 items-center rounded-full px-[21px] text-[15px] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
                :style="{
                  ...focusStyle,
                  border: `1px solid ${hairline}`,
                  color: brand.primaryColor,
                  transition: ease,
                }"
                @click="confirmId = null"
              >
                Keep it
              </Button>
            </div>
          </template>

          <template v-else>
            <span
              class="inline-flex h-9 items-center gap-[7px] rounded-full px-[16px] text-[15px] font-medium"
              :style="{
                border: `1px solid ${book.is_read ? brand.primaryColor : hairline}`,
                color: book.is_read ? brand.primaryColor : brand.neutralColor,
              }"
            >
              <IconCheck v-if="book.is_read" class="h-4 w-4" aria-hidden="true" />
              <IconClock v-else class="h-4 w-4" aria-hidden="true" />
              {{ book.is_read ? "Read" : "Unread" }}
            </span>

            <Button
              class="inline-flex h-11 items-center rounded-full px-[21px] text-[15px] font-medium focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
              :style="{
                ...focusStyle,
                border: `1px solid ${hairline}`,
                backgroundColor: surfaceUp,
                color: brand.primaryColor,
                transition: ease,
              }"
              @click="toggleRead(book)"
            >
              {{ book.is_read ? "Mark unread" : "Mark read" }}
            </Button>

            <Button
              class="inline-flex h-11 w-11 items-center justify-center rounded-full focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2"
              :style="{
                ...focusStyle,
                border: `1px solid ${hairline}`,
                color: brand.neutralColor,
                transition: ease,
              }"
              :aria-label="`Delete ${book.title}`"
              @click="confirmId = book.id"
            >
              <IconTrash class="h-4 w-4" aria-hidden="true" />
            </Button>
          </template>
        </li>
      </ul>

      <footer
        class="mt-[36px] border-t pt-[21px] text-[15px]"
        :style="{ borderColor: hairline, color: brand.neutralColor }"
      >
        <p :style="{ fontVariantNumeric: 'tabular-nums' }">
          Only you can see or change this shelf. Every book on it is shown here, no paging, up to
          {{ MAX_BOOKS_PER_SHELF }} per shelf.
        </p>
      </footer>
    </div>
  </div>
</template>
