<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { useAuth } from "@/hooks/use-auth";
import { useHealth } from "@/hooks/use-health";
import { GalleryVerticalEnd } from "lucide-vue-next";
import { onBeforeMount } from "vue";
import { RouterView, useRouter } from "vue-router";

const router = useRouter();

const { isAuthenticated } = useAuth();

onBeforeMount(() => {
  if (isAuthenticated.value) {
    router.push("/dashboard");
  } else {
    router.push("/auth/login");
  }
});

const { health } = useHealth();
</script>

<template>
  <div
    class="bg-muted flex min-h-svh flex-col items-center justify-center gap-6 p-6 md:p-10"
    data-slot-id="auth"
  >
    <div class="absolute top-2 right-2">
      <Badge
        variant="outline"
        :class="
          health.data?.value?.status === 'UP'
            ? 'border-emerald-500/50 bg-emerald-500/10 text-emerald-600'
            : 'border-destructive/50 bg-destructive/10 text-destructive'
        "
      >
        {{ health.data?.value?.status || "Unknown" }}
      </Badge>
    </div>

    <div class="flex w-full max-w-sm flex-col gap-6">
      <a href="#" class="flex items-center gap-2 self-center font-medium">
        <div
          class="bg-primary text-primary-foreground flex size-6 items-center justify-center rounded-md"
        >
          <GalleryVerticalEnd class="size-4" />
        </div>
        {{ $t("appname") }}
      </a>

      <RouterView />
    </div>
  </div>
</template>
