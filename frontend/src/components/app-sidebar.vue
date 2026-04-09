<script setup lang="ts">
import type { SidebarProps } from "@/components/ui/sidebar";
import {
  Sidebar,
  SidebarContent,
  SidebarGroup,
  SidebarGroupContent,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
  SidebarRail,
} from "@/components/ui/sidebar";
import { Building2 } from "lucide-vue-next";
import type { Component } from "vue";
import { useI18n } from "vue-i18n";
import { RouterLink, useRoute } from "vue-router";

interface NavItem {
  title: string;
  url: string;
  icon?: Component;
  items?: NavItem[];
}

interface Props extends SidebarProps {
  items?: NavItem[];
}

const props = withDefaults(defineProps<Props>(), {
  items: () => [],
});

const { t } = useI18n();
const route = useRoute();

function isActive(url: string) {
  if (url === "/admin") return route.path === url;
  return route.path === url || route.path.startsWith(url + "/");
}
</script>

<template>
  <Sidebar v-bind="props">
    <SidebarHeader class="px-3 py-3">
      <RouterLink
        to="/dashboard"
        class="flex items-center gap-3 rounded-lg px-2 py-1.5 hover:bg-sidebar-accent transition-colors"
      >
        <div
          class="flex size-9 shrink-0 items-center justify-center rounded-xl bg-gradient-to-br from-primary to-primary/80 text-primary-foreground shadow-md"
        >
          <Building2 class="size-4" />
        </div>

        <div class="flex flex-col leading-none">
          <span class="text-sm font-bold tracking-tight">
            {{ t("appname") }}
          </span>

          <span class="text-[10px] text-muted-foreground font-medium uppercase tracking-wider"
            >Management</span
          >
        </div>
      </RouterLink>
    </SidebarHeader>

    <SidebarContent>
      <SidebarGroup>
        <SidebarGroupContent>
          <SidebarMenu>
            <SidebarMenuItem v-for="item in props.items" :key="item.url">
              <SidebarMenuButton as-child :is-active="isActive(item.url)" class="gap-3 h-9 px-3">
                <RouterLink :to="item.url" class="flex items-center gap-2.5">
                  <div
                    class="flex size-6 shrink-0 items-center justify-center rounded-md transition-colors"
                    :class="isActive(item.url) ? 'bg-primary/15 dark:bg-primary/25' : ''"
                  >
                    <component v-if="item.icon" :is="item.icon" class="size-3.5 shrink-0" />
                  </div>
                  <span>{{ item.title }}</span>
                </RouterLink>
              </SidebarMenuButton>
            </SidebarMenuItem>
          </SidebarMenu>
        </SidebarGroupContent>
      </SidebarGroup>
    </SidebarContent>

    <SidebarRail />
  </Sidebar>
</template>
