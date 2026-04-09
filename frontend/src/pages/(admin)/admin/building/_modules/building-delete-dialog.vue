<script setup lang="ts">
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { AlertTriangle } from "lucide-vue-next";

interface BuildingResponse {
  id: number;
  communityName: string;
  buildingNo: string;
}

const props = defineProps<{
  open: boolean;
  building: BuildingResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  confirm: [];
}>();
</script>

<template>
  <Dialog :open="props.open" @update:open="emit('update:open', $event)">
    <DialogContent class="max-w-sm">
      <DialogHeader>
        <div class="flex items-center gap-3">
          <div
            class="flex size-10 items-center justify-center rounded-full bg-destructive/10 shrink-0"
          >
            <AlertTriangle class="size-5 text-destructive" />
          </div>
          <div>
            <DialogTitle>{{ $t("admin.building.delete.title") }}</DialogTitle>
          </div>
        </div>
        <DialogDescription class="pt-1">
          {{
            $t("admin.building.delete.description", {
              name: building ? `${building.communityName} ${building.buildingNo}` : "",
            })
          }}
        </DialogDescription>
      </DialogHeader>
      <DialogFooter>
        <Button variant="outline" @click="emit('update:open', false)">
          {{ $t("admin.building.delete.cancel") }}
        </Button>
        <Button variant="destructive" :disabled="loading" @click="emit('confirm')">
          {{ $t("admin.building.delete.confirm") }}
        </Button>
      </DialogFooter>
    </DialogContent>
  </Dialog>
</template>
