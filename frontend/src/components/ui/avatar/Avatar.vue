<script setup lang="ts">
import { cn } from "@/lib/utils";
import { computed } from "vue";
import type { HTMLAttributes } from "vue";

const props = defineProps<{
  class?: HTMLAttributes["class"];
  src?: string;
  alt?: string;
  fallback?: string;
  size?: "sm" | "md" | "lg" | "xl";
}>();

const sizeClasses: Record<string, string> = {
  sm: "size-8 text-xs",
  md: "size-10 text-sm",
  lg: "size-16 text-lg",
  xl: "size-24 text-2xl",
};

const initials = computed(() => {
  if (!props.fallback) return "?";
  return props.fallback
    .split(" ")
    .map((w) => w[0])
    .slice(0, 2)
    .join("")
    .toUpperCase();
});
</script>

<template>
  <div
    data-slot="avatar"
    :class="
      cn(
        'relative inline-flex items-center justify-center rounded-full bg-muted overflow-hidden shrink-0',
        sizeClasses[size ?? 'md'],
        props.class,
      )
    "
  >
    <img v-if="src" :src="src" :alt="alt" class="size-full object-cover" />
    <span v-else class="font-semibold text-muted-foreground select-none">{{ initials }}</span>
  </div>
</template>
