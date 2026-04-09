<script setup lang="ts">
import { useAuth } from "@/hooks/use-auth";
import { useUserDashboard } from "@/hooks/use-stats";
import { ClipboardList, CreditCard, Home, Vote } from "lucide-vue-next";
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { RouterLink } from "vue-router";

import AnnouncementList from "./_modules/announcement-list.vue";
import FeeList from "./_modules/fee-list.vue";
import OwnerCard from "./_modules/owner-card.vue";
import RepairList from "./_modules/repair-list.vue";

useI18n();

const { authStorage } = useAuth();
const dashboard = useUserDashboard();

const displayName = computed(() => authStorage.value?.username ?? "Resident");

const quickActions = [
  { title: "dashboard.recent-fees", to: "/dashboard/fees", icon: CreditCard },
  { title: "dashboard.recent-repairs", to: "/dashboard/repairs", icon: ClipboardList },
  { title: "sidebar.user.menu.surveys", to: "/dashboard/surveys", icon: Vote },
];
</script>

<template>
  <div class="mx-auto flex w-full max-w-7xl flex-col gap-4 px-4 pb-4 pt-4 md:gap-6 md:px-6 md:pb-6">
    <section
      class="relative overflow-hidden rounded-3xl border border-primary/15 bg-gradient-to-br from-primary/15 via-background to-background p-5 shadow-sm md:p-6"
    >
      <div
        class="pointer-events-none absolute -right-8 -top-8 size-32 rounded-full bg-primary/10 blur-2xl"
      />
      <div
        class="pointer-events-none absolute -bottom-10 left-2 size-24 rounded-full bg-primary/10 blur-xl"
      />

      <div class="relative flex items-start gap-3">
        <div
          class="flex size-11 shrink-0 items-center justify-center rounded-2xl bg-primary text-primary-foreground shadow"
        >
          <Home class="size-5" />
        </div>
        <div class="min-w-0">
          <h1 class="truncate text-xl font-bold tracking-tight md:text-2xl">
            {{ $t("dashboard.welcome") }}, {{ displayName }}
          </h1>
          <p class="mt-1 text-sm text-muted-foreground">
            {{ $t("dashboard.title") }}
          </p>
        </div>
      </div>

      <div class="relative mt-4 grid grid-cols-3 gap-2 md:gap-3">
        <RouterLink
          v-for="action in quickActions"
          :key="action.to"
          :to="action.to"
          class="flex flex-col items-center gap-1.5 rounded-2xl border border-border/70 bg-background/70 px-2 py-3 text-center transition-colors hover:bg-background"
        >
          <component :is="action.icon" class="size-4 text-primary" />
          <span class="line-clamp-2 text-[11px] font-medium leading-tight md:text-xs">
            {{ $t(action.title) }}
          </span>
        </RouterLink>
      </div>
    </section>

    <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
      <OwnerCard :owner="dashboard.data.value?.owner" :loading="dashboard.isPending.value" />
      <AnnouncementList
        :announcements="dashboard.data.value?.latestAnnouncements"
        :loading="dashboard.isPending.value"
      />
    </div>

    <FeeList :fees="dashboard.data.value?.recentFees" :loading="dashboard.isPending.value" />

    <RepairList
      :repairs="dashboard.data.value?.recentRepairs"
      :loading="dashboard.isPending.value"
    />
  </div>
</template>
