<script setup lang="ts">
import {
  Breadcrumb,
  BreadcrumbItem,
  BreadcrumbLink,
  BreadcrumbList,
  BreadcrumbPage,
  BreadcrumbSeparator,
} from "@/components/ui/breadcrumb";
import { Separator } from "@/components/ui/separator";
import { SidebarInset, SidebarProvider, SidebarTrigger } from "@/components/ui/sidebar";
import { useAdminBreadcrumb } from "@/hooks/use-admin-breadcrumb";
import { useAuth } from "@/hooks/use-auth";
import { onBeforeMount } from "vue";
import { RouterLink, RouterView, useRouter } from "vue-router";

import AppSidebar from "./_modules/side-bar.vue";

const router = useRouter();

const { isAuthenticated, authStorage } = useAuth();

onBeforeMount(() => {
  if (!isAuthenticated.value) {
    router.push("/auth/login");
  } else if (authStorage.value?.role !== "ADMIN") {
    router.push("/dashboard");
  }
});

const { breadcrumbItems } = useAdminBreadcrumb();
</script>

<template>
  <SidebarProvider>
    <AppSidebar />

    <SidebarInset>
      <header class="flex h-16 shrink-0 items-center gap-2 border-b">
        <div class="flex items-center gap-2 px-3">
          <SidebarTrigger />

          <Separator orientation="vertical" class="mr-2 h-4" />

          <Breadcrumb>
            <BreadcrumbList>
              <template v-for="(crumb, index) in breadcrumbItems" :key="`${crumb.url}-${index}`">
                <BreadcrumbItem>
                  <BreadcrumbLink v-if="index < breadcrumbItems.length - 1" as-child>
                    <RouterLink :to="crumb.url">
                      {{ crumb.title }}
                    </RouterLink>
                  </BreadcrumbLink>

                  <BreadcrumbPage v-else>{{ crumb.title }}</BreadcrumbPage>
                </BreadcrumbItem>

                <BreadcrumbSeparator
                  v-if="index < breadcrumbItems.length - 1"
                  class="hidden md:block"
                />
              </template>
            </BreadcrumbList>
          </Breadcrumb>
        </div>
      </header>

      <main>
        <RouterView />
      </main>
    </SidebarInset>
  </SidebarProvider>
</template>
