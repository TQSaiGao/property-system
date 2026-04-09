<script setup lang="ts">
import Badge from "@/components/ui/badge/Badge.vue";
import { Button } from "@/components/ui/button";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
  DropdownMenuLabel,
  DropdownMenuGroup,
  DropdownMenuSeparator,
  DropdownMenuSub,
  DropdownMenuSubTrigger,
  DropdownMenuSubContent,
  DropdownMenuPortal,
} from "@/components/ui/dropdown-menu";
import { AppTheme, useAppTheme } from "@/hooks/use-app-theme";
import { useAuth } from "@/hooks/use-auth";
import { useLockFn } from "@/hooks/use-lock-fn";
import { useProfile } from "@/hooks/use-profile";
import { ChevronDown } from "lucide-vue-next";
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

const router = useRouter();

const { logout } = useAuth();

const handleLogout = useLockFn(async () => {
  await logout.mutateAsync();
  await router.push("/auth/login");
});

const { profile } = useProfile();

const { t, locale } = useI18n();

const languages = [
  { label: "English", value: "en" },
  { label: "简体中文", value: "zh-cn" },
];

const { themMode } = useAppTheme();

const themeModes = [
  { label: t("sidebar.user.profile.theme-mode-light"), value: "light" },
  { label: t("sidebar.user.profile.theme-mode-dark"), value: "dark" },
  { label: t("sidebar.user.profile.theme-mode-system"), value: "system" },
];

// Only admin and manager can access the admin dashboard
const isAdmin = computed(() =>
  ["admin", "manager"].includes(profile.data.value?.role?.toLocaleLowerCase() ?? ""),
);
</script>

<template>
  <DropdownMenu>
    <DropdownMenuTrigger as-child>
      <Button variant="ghost" class="h-9 gap-2 px-2.5 rounded-lg">
        <div
          class="flex size-7 items-center justify-center rounded-full bg-primary text-primary-foreground text-xs font-bold shrink-0"
        >
          {{ (profile.data.value?.username ?? "?").slice(0, 1).toUpperCase() }}
        </div>
        <span class="text-sm font-medium hidden sm:inline-block max-w-24 truncate">
          {{ profile.data.value?.username }}
        </span>
        <ChevronDown class="size-3.5 text-muted-foreground" />
      </Button>
    </DropdownMenuTrigger>

    <DropdownMenuContent class="w-56" align="start">
      <DropdownMenuLabel class="flex flex-col gap-0.5">
        <div class="flex justify-between items-center">
          <span>{{ profile.data.value?.username || "Unknown" }}</span>

          <Badge variant="outline" size="xs">
            {{ profile.data.value?.role || "Unknown" }}
          </Badge>
        </div>

        <div class="text-xs text-muted-foreground">
          {{ profile.data.value?.email || "No email" }}
        </div>
      </DropdownMenuLabel>

      <DropdownMenuSeparator />

      <DropdownMenuGroup>
        <DropdownMenuItem as-child>
          <RouterLink to="/dashboard/profile">
            {{ $t("sidebar.user.profile.profile") }}
          </RouterLink>
        </DropdownMenuItem>
      </DropdownMenuGroup>

      <DropdownMenuSeparator />

      <DropdownMenuLabel>
        {{ $t("sidebar.user.profile.ui-settings") }}
      </DropdownMenuLabel>

      <DropdownMenuSub>
        <DropdownMenuSubTrigger>{{ $t("sidebar.user.profile.language") }}</DropdownMenuSubTrigger>

        <DropdownMenuPortal>
          <DropdownMenuSubContent>
            <template v-for="language in languages" :key="language.value">
              <DropdownMenuItem @click="locale = language.value">{{
                language.label
              }}</DropdownMenuItem>
            </template>
          </DropdownMenuSubContent>
        </DropdownMenuPortal>
      </DropdownMenuSub>

      <DropdownMenuSub>
        <DropdownMenuSubTrigger>{{ $t("sidebar.user.profile.theme-mode") }}</DropdownMenuSubTrigger>

        <DropdownMenuPortal>
          <DropdownMenuSubContent>
            <template v-for="theme in themeModes" :key="theme.value">
              <DropdownMenuItem @click="() => (themMode = theme.value as AppTheme)">
                {{ theme.label }}
              </DropdownMenuItem>
            </template>
          </DropdownMenuSubContent>
        </DropdownMenuPortal>
      </DropdownMenuSub>

      <DropdownMenuSeparator />

      <DropdownMenuItem v-if="isAdmin" as-child>
        <RouterLink to="/admin">
          {{ $t("sidebar.user.profile.admin-dashboard") }}
        </RouterLink>
      </DropdownMenuItem>

      <DropdownMenuItem @click="handleLogout">
        <span>{{ $t("sidebar.user.profile.logout") }}</span>
      </DropdownMenuItem>
    </DropdownMenuContent>
  </DropdownMenu>
</template>
