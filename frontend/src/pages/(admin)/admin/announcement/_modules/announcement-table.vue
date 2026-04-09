<script setup lang="ts">
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Pencil, Trash2 } from "lucide-vue-next";

interface AnnouncementResponse {
  id: number;
  title: string;
  content: string;
  type: string;
  publishedAt?: string;
  expiresAt?: string;
  authorId?: number;
  authorName?: string;
  createdAt: string;
  updatedAt: string;
}

defineProps<{
  announcements: AnnouncementResponse[];
  loading: boolean;
}>();

const emit = defineEmits<{
  edit: [announcement: AnnouncementResponse];
  delete: [announcement: AnnouncementResponse];
}>();

function formatDate(date: string) {
  return new Date(date).toLocaleDateString();
}

function typeVariant(type: string): "default" | "secondary" | "destructive" | "outline" {
  if (type === "URGENT") return "destructive";
  if (type === "EVENT") return "secondary";
  return "outline";
}
</script>

<template>
  <div class="overflow-hidden">
    <div class="overflow-x-auto">
      <table class="w-full text-sm">
        <thead class="bg-muted/50 border-b">
          <tr>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-16"
            >
              {{ $t("admin.announcement.columns.id") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.announcement.columns.title") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-20"
            >
              {{ $t("admin.announcement.columns.type") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide"
            >
              {{ $t("admin.announcement.columns.author") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-32"
            >
              {{ $t("admin.announcement.columns.published-at") }}
            </th>
            <th
              class="px-4 py-3 text-left text-xs font-semibold text-muted-foreground uppercase tracking-wide w-32"
            >
              {{ $t("admin.announcement.columns.expires-at") }}
            </th>
            <th
              class="px-4 py-3 text-right text-xs font-semibold text-muted-foreground uppercase tracking-wide w-24"
            >
              {{ $t("admin.announcement.columns.actions") }}
            </th>
          </tr>
        </thead>
        <tbody class="divide-y">
          <template v-if="loading">
            <tr v-for="i in 6" :key="i">
              <td v-for="j in 7" :key="j" class="px-4 py-3">
                <Skeleton class="h-4 w-full" />
              </td>
            </tr>
          </template>

          <tr v-else-if="announcements.length === 0">
            <td colspan="7" class="px-4 py-12 text-center text-muted-foreground">
              {{ $t("admin.announcement.no-data") }}
            </td>
          </tr>

          <tr
            v-else
            v-for="announcement in announcements"
            :key="announcement.id"
            class="hover:bg-muted/30 transition-colors"
          >
            <td class="px-4 py-3">
              <span
                class="text-muted-foreground font-mono text-xs bg-muted/60 px-1.5 py-0.5 rounded"
                >{{ announcement.id }}</span
              >
            </td>
            <td class="px-4 py-3 font-medium max-w-xs truncate">{{ announcement.title }}</td>
            <td class="px-4 py-3">
              <Badge :variant="typeVariant(announcement.type)" class="text-xs">
                {{ $t(`admin.announcement.type.${announcement.type.toLowerCase()}`) }}
              </Badge>
            </td>
            <td class="px-4 py-3 text-muted-foreground">{{ announcement.authorName || "—" }}</td>
            <td class="px-4 py-3 text-muted-foreground text-xs">
              {{ announcement.publishedAt ? formatDate(announcement.publishedAt) : "—" }}
            </td>
            <td class="px-4 py-3 text-muted-foreground text-xs">
              {{ announcement.expiresAt ? formatDate(announcement.expiresAt) : "—" }}
            </td>
            <td class="px-4 py-3">
              <div class="flex items-center justify-end gap-1">
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 hover:bg-primary/10 hover:text-primary"
                  @click="emit('edit', announcement)"
                >
                  <Pencil class="size-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  class="size-8 text-destructive hover:text-destructive hover:bg-destructive/10"
                  @click="emit('delete', announcement)"
                >
                  <Trash2 class="size-3.5" />
                </Button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
