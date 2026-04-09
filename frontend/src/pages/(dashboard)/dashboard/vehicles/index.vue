<script setup lang="ts">
import { Card, CardContent } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { useUserVehicles } from "@/hooks/use-user-vehicles";
import { Car } from "lucide-vue-next";
import { useI18n } from "vue-i18n";

const { locale } = useI18n();
const { vehicles } = useUserVehicles();

function fmtDate(s: string) {
  return new Date(s).toLocaleDateString(locale.value);
}
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-sky-200/60 bg-gradient-to-br from-sky-50/60 via-background to-background p-6 dark:border-sky-500/20 dark:from-sky-500/10"
    >
      <div class="flex items-center gap-3">
        <div
          class="flex size-10 items-center justify-center rounded-xl bg-sky-50 dark:bg-sky-500/20"
        >
          <Car class="size-5 text-sky-600 dark:text-sky-400" />
        </div>
        <div>
          <h1 class="text-2xl font-bold tracking-tight">{{ $t("user-vehicles.title") }}</h1>
          <p class="text-muted-foreground text-sm mt-0.5">{{ $t("user-vehicles.description") }}</p>
        </div>
      </div>
    </div>

    <template v-if="vehicles.isLoading.value">
      <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <Skeleton v-for="i in 3" :key="i" class="h-32 w-full rounded-lg" />
      </div>
    </template>

    <div
      v-else-if="!vehicles.data.value?.length"
      class="flex flex-col items-center justify-center py-16 gap-3 text-center"
    >
      <div
        class="flex size-20 items-center justify-center rounded-2xl bg-muted/60 border-2 border-dashed border-muted-foreground/20"
      >
        <Car class="size-8 text-muted-foreground/40" />
      </div>
      <p class="text-muted-foreground font-medium">{{ $t("user-vehicles.no-data") }}</p>
      <p class="text-sm text-muted-foreground">{{ $t("user-vehicles.no-data-hint") }}</p>
    </div>

    <div v-else class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
      <Card
        v-for="v in vehicles.data.value"
        :key="v.id"
        class="hover:shadow-md hover:-translate-y-0.5 transition-all overflow-hidden"
      >
        <div class="h-1 bg-gradient-to-r from-sky-500 to-sky-400" />
        <CardContent class="pt-5">
          <div class="flex items-start gap-3">
            <div
              class="flex size-10 items-center justify-center rounded-full bg-primary/10 shrink-0"
            >
              <Car class="size-5 text-primary" />
            </div>
            <div class="flex-1 min-w-0 space-y-1">
              <p class="font-bold text-lg">{{ v.plateNo }}</p>
              <p class="text-sm text-muted-foreground">
                {{ v.brand || "—" }}
                <span v-if="v.color"> · {{ v.color }}</span>
              </p>
              <p class="text-sm">
                <span class="text-muted-foreground">{{ $t("user-vehicles.parking-no") }}：</span>
                <span class="font-medium">
                  {{ v.parkingNo || $t("user-vehicles.no-parking") }}
                </span>
              </p>
              <p class="text-xs text-muted-foreground">
                {{ $t("user-vehicles.created-at") }}：{{ fmtDate(v.createdAt) }}
              </p>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  </div>
</template>
