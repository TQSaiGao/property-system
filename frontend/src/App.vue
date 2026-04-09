<script setup lang="ts">
import { Toaster } from "@/components/ui/sonner";
import { useAppConfig } from "@/hooks/use-app-config";
import { useTitle } from "@vueuse/core";
import { Loader2 } from "lucide-vue-next";
import "vue-sonner/style.css";
import { watch } from "vue";
import { useI18n } from "vue-i18n";
import { RouterView } from "vue-router";
import { AppTheme, useAppTheme } from "./hooks/use-app-theme";

const title = useTitle();

const { t, locale } = useI18n();

watch(
  locale,
  () => {
    title.value = t("appname");
  },
  {
    immediate: true,
  },
);

const { config } = useAppConfig();

const { theme } = useAppTheme();

watch(
  theme,
  (newTheme) => {
    if (newTheme === AppTheme.Dark) {
      document.documentElement.classList.add("dark");
    } else {
      document.documentElement.classList.remove("dark");
    }
  },
  {
    immediate: true,
  },
);
</script>

<template>
  <RouterView v-if="config" />

  <div v-else class="flex h-screen items-center justify-center">
    <div class="flex flex-col items-center justify-center gap-2">
      <Loader2 class="size-10 animate-spin" />
      <p class="text-sm text-muted-foreground">Loading...</p>
    </div>
  </div>

  <Toaster position="top-center" />
</template>
