<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { useAppConfig } from "@/hooks/use-app-config";
import { formatError } from "@/utils/fmt";
import { RefreshCw, Settings } from "lucide-vue-next";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

const { t } = useI18n();
const { config, query, updateConfig } = useAppConfig();

async function toggle(key: string, currentValue: boolean) {
  try {
    const result = await updateConfig.mutateAsync({ key, value: !currentValue });
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("admin-config.update-success"));
  } catch (error) {
    toast.error(formatError(error));
  }
}

const configItems = [
  { key: "allow_phone_register", field: "allowPhoneRegister" as const },
  { key: "allow_username_register", field: "allowUsernameRegister" as const },
  { key: "allow_account_recovery", field: "allowAccountRecovery" as const },
  { key: "allow_wechat_login", field: "allowWechatLogin" as const },
];
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <div
      class="rounded-xl border border-violet-200/60 bg-gradient-to-br from-violet-50/60 via-background to-background p-6 dark:border-violet-500/20 dark:from-violet-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-violet-50 dark:bg-violet-500/20"
          >
            <Settings class="size-5 text-violet-600 dark:text-violet-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin-config.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">{{ $t("admin-config.description") }}</p>
          </div>
        </div>
        <Button
          variant="outline"
          size="icon"
          :disabled="query.isFetching.value"
          @click="query.refetch()"
        >
          <RefreshCw :class="['size-4', query.isFetching.value && 'animate-spin']" />
        </Button>
      </div>
    </div>

    <div v-if="query.isPending.value" class="flex flex-col gap-3">
      <div v-for="i in 3" :key="i" class="rounded-lg border bg-card p-5 h-24 animate-pulse" />
    </div>

    <div v-else class="flex flex-col gap-3">
      <div
        v-for="item in configItems"
        :key="item.key"
        class="rounded-lg border bg-card p-5 flex items-center justify-between gap-4"
      >
        <div class="flex flex-col gap-0.5">
          <p class="font-medium">{{ $t(`admin-config.items.${item.key}.title`) }}</p>
          <p class="text-sm text-muted-foreground">
            {{ $t(`admin-config.items.${item.key}.description`) }}
          </p>
          <code class="text-xs text-muted-foreground/60 mt-1">{{ item.key }}</code>
        </div>
        <Button
          :variant="config?.[item.field] ? 'default' : 'outline'"
          size="sm"
          :disabled="updateConfig.isPending.value"
          class="shrink-0 min-w-16"
          @click="toggle(item.key, config?.[item.field] ?? false)"
        >
          {{ config?.[item.field] ? $t("admin-config.enabled") : $t("admin-config.disabled") }}
        </Button>
      </div>
    </div>
  </div>
</template>
