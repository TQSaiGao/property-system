<script setup lang="ts">
import AppSidebar from "@/components/app-sidebar.vue";
import { useAdminRouteItem } from "@/hooks/use-admin-route-item";

const { items } = useAdminRouteItem();
</script>

<template>
  <AppSidebar :items="items" />
</template>
