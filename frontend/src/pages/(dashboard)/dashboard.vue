<script setup lang="ts">
import ChatWidget from "@/components/chat-widget.vue";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { SidebarProvider, SidebarTrigger } from "@/components/ui/sidebar";
import { useAuth } from "@/hooks/use-auth";
import { useUserRouteItem } from "@/hooks/use-user-route-item";
import { Building2, Search } from "lucide-vue-next";
import { computed, onBeforeMount, ref, watch } from "vue";
import { RouterLink, RouterView, useRoute, useRouter } from "vue-router";

import ProfileMenu from "./_modules/profile-menu.vue";
import AppSidebar from "./_modules/side-bar.vue";

const router = useRouter();
const route = useRoute();

const { isAuthenticated } = useAuth();

onBeforeMount(() => {
  if (!isAuthenticated.value) {
    router.push("/auth/login");
  }
});

const { items } = useUserRouteItem();

function normalizePath(path: string) {
  return path.replace(/\/$/, "") || "/";
}

function isRouteActive(targetPath: string) {
  const currentPath = normalizePath(route.path);
  const normalizedTarget = normalizePath(targetPath);

  if (normalizedTarget === "/dashboard") {
    return currentPath === normalizedTarget;
  }

  return currentPath === normalizedTarget || currentPath.startsWith(`${normalizedTarget}/`);
}

const currentRouteItem = computed(() => {
  const currentPath = normalizePath(route.path);

  for (const item of items.value) {
    const targetPath = normalizePath(item.url);
    if (targetPath === currentPath || currentPath.startsWith(`${targetPath}/`)) {
      return item;
    }
  }

  return null;
});

const mobileTabs = computed(() => items.value.filter((item) => item.url !== "/admin"));
const headerSearch = ref("");

watch(
  () => route.query.q,
  (value) => {
    headerSearch.value = typeof value === "string" ? value : "";
  },
  { immediate: true },
);

function goSearch() {
  const q = headerSearch.value.trim();
  router.push({
    path: "/dashboard/search",
    query: q ? { q } : {},
  });
}

const pageTitle = computed(() => {
  if (route.path.startsWith("/dashboard/search")) {
    return "全局搜索";
  }

  return currentRouteItem.value?.title ?? "Dashboard";
});
</script>

<template>
  <SidebarProvider>
    <div class="flex min-h-svh w-full bg-gradient-to-b from-muted/40 via-background to-background">
      <AppSidebar class="hidden md:flex" />

      <div class="flex min-h-svh flex-1 flex-col">
        <header
          class="sticky top-0 z-30 border-b border-border/60 bg-background/90 px-4 backdrop-blur supports-[backdrop-filter]:bg-background/70 md:px-6"
        >
          <div
            class="mx-auto flex h-[calc(3.5rem+env(safe-area-inset-top))] w-full max-w-7xl items-end pb-2 md:h-16 md:items-center md:pb-0"
          >
            <div class="hidden md:flex md:items-center md:gap-2">
              <SidebarTrigger class="-ml-1" />
            </div>

            <div class="flex min-w-0 flex-1 items-center gap-3">
              <div
                class="flex size-9 shrink-0 items-center justify-center rounded-2xl bg-primary text-primary-foreground shadow-sm md:hidden"
              >
                <Building2 class="size-4" />
              </div>
              <div class="min-w-0">
                <p class="truncate text-sm font-semibold tracking-tight md:text-base">
                  {{ pageTitle }}
                </p>
                <p class="text-[11px] text-muted-foreground md:hidden">
                  {{ $t("appname") }}
                </p>
              </div>
            </div>

            <form
              class="hidden w-full max-w-sm items-center gap-2 md:flex"
              @submit.prevent="goSearch"
            >
              <div class="relative w-full">
                <Search
                  class="pointer-events-none absolute left-2.5 top-1/2 size-4 -translate-y-1/2 text-muted-foreground"
                />
                <Input
                  v-model="headerSearch"
                  class="pl-8"
                  placeholder="全局搜索：公告 / 报修 / 费用"
                />
              </div>
            </form>

            <Button variant="ghost" size="icon" class="md:hidden" @click="goSearch">
              <Search class="size-4" />
            </Button>

            <ProfileMenu />
          </div>
        </header>

        <main class="flex-1 pb-[calc(5rem+env(safe-area-inset-bottom))] md:pb-6">
          <RouterView />
        </main>
      </div>
    </div>

    <nav
      class="fixed inset-x-0 bottom-0 z-40 border-t border-border/70 bg-background/95 px-2 pb-[max(env(safe-area-inset-bottom),0.5rem)] pt-2 backdrop-blur supports-[backdrop-filter]:bg-background/80 md:hidden"
    >
      <div class="mx-auto grid max-w-lg grid-cols-6 gap-1">
        <RouterLink
          v-for="item in mobileTabs"
          :key="item.url"
          :to="item.url"
          class="flex min-w-0 flex-col items-center gap-1 rounded-xl px-1 py-2 text-[11px] font-medium transition-colors"
          :class="
            isRouteActive(item.url)
              ? 'bg-primary/12 text-primary'
              : 'text-muted-foreground hover:text-foreground'
          "
        >
          <component
            :is="item.icon"
            class="size-4 shrink-0"
            :class="isRouteActive(item.url) ? 'text-primary' : ''"
          />
          <span class="w-full truncate text-center">{{ item.title }}</span>
        </RouterLink>
      </div>
    </nav>

    <ChatWidget />
  </SidebarProvider>
</template>
