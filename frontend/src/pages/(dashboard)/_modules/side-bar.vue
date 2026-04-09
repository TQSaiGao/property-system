<script setup lang="ts">
import AppSidebar from "@/components/app-sidebar.vue";
import { useUserRouteItem } from "@/hooks/use-user-route-item";

const { items } = useUserRouteItem();
</script>

<template>
  <AppSidebar :items="items" />
</template>
