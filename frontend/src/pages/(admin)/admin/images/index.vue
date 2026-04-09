<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { usePagination } from "@/hooks/use-pagination";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { deleteImageAdmin, listImagesAdmin, uploadImageAdmin } from "@/client";
import type { ImageInfoResponse } from "@/client";
import { formatError } from "@/utils/fmt";
import { useMutation, useQuery, useQueryClient } from "@tanstack/vue-query";
import {
  Check,
  ChevronLeft,
  ChevronRight,
  Copy,
  ImageIcon,
  RefreshCw,
  Trash2,
  Upload,
} from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

const { t } = useI18n();
const queryClient = useQueryClient();

const imagesQuery = useQuery({
  queryKey: ["admin", "images"],
  queryFn: async () => {
    const res = await listImagesAdmin();
    if (res.error) throw res.error;
    return res.data ?? [];
  },
});

const deleteImageMutation = useMutation({
  mutationFn: (filename: string) => deleteImageAdmin({ path: { filename } }),
  onSuccess: () => {
    queryClient.invalidateQueries({ queryKey: ["admin", "images"] });
    toast.success(t("admin.images.delete.success"));
    deleteOpen.value = false;
    selectedImage.value = null;
  },
  onError: (e) => toast.error(formatError(e)),
});

const uploadImageMutation = useMutation({
  mutationFn: (file: File) => uploadImageAdmin({ body: { file } }),
  onSuccess: (res) => {
    if (res.error) {
      toast.error(formatError(res.error));
      return;
    }
    queryClient.invalidateQueries({ queryKey: ["admin", "images"] });
    toast.success(t("admin.images.upload.success"));
  },
  onError: (e) => toast.error(formatError(e)),
});

const deleteOpen = ref(false);
const selectedImage = ref<ImageInfoResponse | null>(null);
const copiedFilename = ref<string | null>(null);
const uploadInputRef = ref<HTMLInputElement | null>(null);

const totalImages = computed(() => imagesQuery.data.value?.length ?? 0);
const pagination = usePagination(totalImages, 12);
const pagedImages = computed(() =>
  (imagesQuery.data.value ?? []).slice(pagination.start.value, pagination.end.value),
);

function openDelete(image: ImageInfoResponse) {
  selectedImage.value = image;
  deleteOpen.value = true;
}

async function confirmDelete() {
  if (!selectedImage.value) return;
  await deleteImageMutation.mutateAsync(selectedImage.value.filename);
}

async function copyUrl(image: ImageInfoResponse) {
  try {
    await navigator.clipboard.writeText(image.url);
    copiedFilename.value = image.filename;
    setTimeout(() => {
      if (copiedFilename.value === image.filename) copiedFilename.value = null;
    }, 2000);
  } catch {
    toast.error(t("admin.images.copy-failed"));
  }
}

function triggerUpload() {
  uploadInputRef.value?.click();
}

async function handleUploadChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  input.value = "";
  if (!file) return;
  await uploadImageMutation.mutateAsync(file);
}

function formatSize(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`;
}

function formatDate(iso: string): string {
  return new Date(iso).toLocaleString();
}

const totalSize = () => (imagesQuery.data.value ?? []).reduce((acc, img) => acc + img.size, 0);
</script>

<template>
  <div class="flex flex-col gap-6 p-6 max-w-7xl mx-auto w-full">
    <!-- Header -->
    <div
      class="rounded-xl border border-blue-200/60 bg-gradient-to-br from-blue-50/60 via-background to-background p-6 dark:border-blue-500/20 dark:from-blue-500/10"
    >
      <div class="flex items-center justify-between gap-4 flex-wrap">
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-xl bg-blue-50 dark:bg-blue-500/20"
          >
            <ImageIcon class="size-5 text-blue-600 dark:text-blue-400" />
          </div>
          <div>
            <h1 class="text-2xl font-bold tracking-tight">{{ $t("admin.images.title") }}</h1>
            <p class="text-muted-foreground text-sm mt-0.5">{{ $t("admin.images.description") }}</p>
          </div>
        </div>
        <div class="flex items-center gap-2">
          <Button :disabled="uploadImageMutation.isPending.value" @click="triggerUpload">
            <Upload class="size-4" />
            {{
              uploadImageMutation.isPending.value
                ? $t("admin.images.upload.uploading")
                : $t("admin.images.upload.button")
            }}
          </Button>
          <input
            ref="uploadInputRef"
            type="file"
            accept="image/jpeg,image/png,image/gif,image/webp"
            class="hidden"
            @change="handleUploadChange"
          />
          <Button
            variant="outline"
            size="icon"
            :disabled="imagesQuery.isFetching.value"
            @click="imagesQuery.refetch()"
          >
            <RefreshCw :class="['size-4', imagesQuery.isFetching.value && 'animate-spin']" />
          </Button>
        </div>
      </div>
    </div>

    <!-- Stats -->
    <div class="grid grid-cols-2 gap-4">
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-blue-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-blue-50 dark:bg-blue-500/20 mb-3"
        >
          <ImageIcon class="size-4 text-blue-600 dark:text-blue-400" />
        </div>
        <p class="text-2xl font-bold">{{ totalImages }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">{{ $t("admin.images.stats.total") }}</p>
      </div>
      <div class="rounded-lg border bg-card p-5 border-l-4 border-l-indigo-500">
        <div
          class="flex size-8 items-center justify-center rounded-lg bg-indigo-50 dark:bg-indigo-500/20 mb-3"
        >
          <ImageIcon class="size-4 text-indigo-600 dark:text-indigo-400" />
        </div>
        <p class="text-2xl font-bold">{{ formatSize(totalSize()) }}</p>
        <p class="text-xs text-muted-foreground mt-0.5">
          {{ $t("admin.images.stats.total-size") }}
        </p>
      </div>
    </div>

    <!-- Loading skeleton -->
    <div
      v-if="imagesQuery.isPending.value"
      class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4"
    >
      <div v-for="i in 8" :key="i" class="rounded-lg border bg-card animate-pulse">
        <div class="aspect-video bg-muted rounded-t-lg" />
        <div class="p-3 flex flex-col gap-1.5">
          <div class="h-3 bg-muted rounded w-3/4" />
          <div class="h-3 bg-muted rounded w-1/2" />
        </div>
      </div>
    </div>

    <!-- Empty state -->
    <div
      v-else-if="totalImages === 0"
      class="rounded-lg border bg-card p-12 text-center text-muted-foreground"
    >
      <ImageIcon class="size-10 mx-auto mb-3 opacity-30" />
      <p>{{ $t("admin.images.no-data") }}</p>
    </div>

    <!-- Image grid -->
    <div v-else class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">
      <div
        v-for="image in pagedImages"
        :key="image.filename"
        class="rounded-lg border bg-card overflow-hidden group hover:shadow-md transition-shadow"
      >
        <!-- Preview -->
        <div class="aspect-video bg-muted relative overflow-hidden">
          <img
            :src="image.url"
            :alt="image.filename"
            class="w-full h-full object-cover"
            loading="lazy"
          />
        </div>

        <!-- Info + actions -->
        <div class="p-3 flex flex-col gap-2">
          <p class="text-xs font-mono text-muted-foreground truncate" :title="image.filename">
            {{ image.filename }}
          </p>
          <div class="flex items-center justify-between gap-1 text-xs text-muted-foreground">
            <span>{{ formatSize(image.size) }}</span>
            <span>{{ formatDate(image.createdAt) }}</span>
          </div>
          <div class="flex gap-1.5">
            <Button
              variant="outline"
              size="sm"
              class="flex-1 h-7 text-xs gap-1"
              @click="copyUrl(image)"
            >
              <Check v-if="copiedFilename === image.filename" class="size-3 text-green-500" />
              <Copy v-else class="size-3" />
              {{
                copiedFilename === image.filename
                  ? $t("admin.images.copied")
                  : $t("admin.images.copy-url")
              }}
            </Button>
            <Button
              variant="ghost"
              size="sm"
              class="h-7 px-2 text-destructive hover:text-destructive hover:bg-destructive/10"
              @click="openDelete(image)"
            >
              <Trash2 class="size-3" />
            </Button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="totalImages > 0" class="rounded-lg border bg-card px-4 py-3">
      <div class="flex flex-col sm:flex-row items-center justify-between gap-3">
        <p class="text-sm text-muted-foreground">
          {{
            $t("admin.images.pagination.summary", {
              start: totalImages === 0 ? 0 : pagination.start.value + 1,
              end: pagination.end.value,
              total: totalImages,
              current: pagination.currentPage.value,
              pages: pagination.totalPages.value,
            })
          }}
        </p>
        <div class="flex items-center gap-2">
          <Button
            variant="outline"
            size="icon"
            class="size-8"
            :disabled="pagination.currentPage.value === 1"
            @click="pagination.prev"
          >
            <ChevronLeft class="size-4" />
          </Button>
          <Button
            variant="outline"
            size="icon"
            class="size-8"
            :disabled="pagination.currentPage.value === pagination.totalPages.value"
            @click="pagination.next"
          >
            <ChevronRight class="size-4" />
          </Button>
        </div>
      </div>
    </div>
  </div>

  <!-- Delete Dialog -->
  <Dialog v-model:open="deleteOpen">
    <DialogContent>
      <DialogHeader>
        <DialogTitle>{{ $t("admin.images.delete.title") }}</DialogTitle>
        <DialogDescription>
          {{ $t("admin.images.delete.description", { filename: selectedImage?.filename }) }}
        </DialogDescription>
      </DialogHeader>
      <DialogFooter>
        <Button variant="outline" @click="deleteOpen = false">
          {{ $t("admin.images.delete.cancel") }}
        </Button>
        <Button
          variant="destructive"
          :disabled="deleteImageMutation.isPending.value"
          @click="confirmDelete"
        >
          {{ $t("admin.images.delete.confirm") }}
        </Button>
      </DialogFooter>
    </DialogContent>
  </Dialog>
</template>
