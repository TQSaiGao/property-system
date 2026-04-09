<script setup lang="ts">
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import type { OwnerDashboardInfo } from "@/hooks/use-stats";
import { Building2, Home } from "lucide-vue-next";

defineProps<{
  owner: OwnerDashboardInfo | null | undefined;
  loading: boolean;
}>();
</script>

<template>
  <Card class="border-l-4 border-l-blue-500">
    <CardHeader class="pb-2">
      <CardTitle class="text-base flex items-center gap-2">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-blue-50 dark:bg-blue-500/20"
        >
          <Home class="size-4 text-blue-600 dark:text-blue-400" />
        </div>
        {{ $t("dashboard.owner-info") }}
      </CardTitle>
    </CardHeader>
    <CardContent>
      <div v-if="loading" class="space-y-2">
        <Skeleton class="h-5 w-40" />
        <Skeleton class="h-4 w-32" />
        <Skeleton class="h-4 w-28" />
      </div>

      <div v-else-if="!owner" class="text-sm text-muted-foreground space-y-1">
        <p>{{ $t("dashboard.no-owner") }}</p>
        <p class="text-xs">{{ $t("dashboard.no-owner-hint") }}</p>
      </div>

      <div v-else class="space-y-2">
        <p class="text-lg font-semibold">{{ owner.name }}</p>

        <div class="flex items-center gap-1.5 text-sm text-muted-foreground">
          <Building2 class="size-3.5" />
          <span>
            {{ owner.communityName ?? "" }}
            {{ owner.buildingNo ? $t("dashboard.building-label", { no: owner.buildingNo }) : "" }}
          </span>
        </div>
      </div>
    </CardContent>
  </Card>
</template>
