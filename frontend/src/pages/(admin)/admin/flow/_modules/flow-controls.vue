<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { useVueFlow } from "@vue-flow/core";
import { Maximize2, RefreshCw, ZoomIn, ZoomOut } from "lucide-vue-next";

defineProps<{ loading: boolean }>();
const emit = defineEmits<{ refresh: [] }>();

const { fitView, zoomIn, zoomOut } = useVueFlow();
</script>

<template>
  <div class="absolute bottom-4 right-4 z-10 flex flex-col gap-1.5">
    <Button
      size="icon"
      variant="outline"
      class="size-8 bg-background shadow-sm"
      :title="$t('admin.flow.controls-fit')"
      @click="fitView({ duration: 300, padding: 0.1 })"
    >
      <Maximize2 class="size-3.5" />
    </Button>

    <Button
      size="icon"
      variant="outline"
      class="size-8 bg-background shadow-sm"
      :title="$t('admin.flow.controls-zoom-in')"
      @click="zoomIn({ duration: 200 })"
    >
      <ZoomIn class="size-3.5" />
    </Button>

    <Button
      size="icon"
      variant="outline"
      class="size-8 bg-background shadow-sm"
      :title="$t('admin.flow.controls-zoom-out')"
      @click="zoomOut({ duration: 200 })"
    >
      <ZoomOut class="size-3.5" />
    </Button>

    <Button
      size="icon"
      variant="outline"
      class="size-8 bg-background shadow-sm"
      :title="$t('admin.flow.controls-refresh')"
      :disabled="loading"
      @click="emit('refresh')"
    >
      <RefreshCw :class="['size-3.5', loading && 'animate-spin']" />
    </Button>
  </div>
</template>
