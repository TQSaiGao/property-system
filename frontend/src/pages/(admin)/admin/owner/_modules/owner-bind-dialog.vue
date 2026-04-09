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
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { useUsers } from "@/hooks/use-users";
import { Link } from "lucide-vue-next";
import { ref, watch } from "vue";

const props = defineProps<{
  open: boolean;
  owner: { id: number; name: string; userId?: number } | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  confirm: [userId: number];
}>();

const { users } = useUsers();
const selectedUserId = ref<number | null>(null);

watch(
  () => props.owner,
  (owner) => {
    selectedUserId.value = owner?.userId ?? null;
  },
  { immediate: true },
);
</script>

<template>
  <Dialog :open="props.open" @update:open="emit('update:open', $event)">
    <DialogContent class="max-w-sm">
      <DialogHeader>
        <div class="flex items-center gap-3">
          <div class="flex size-10 items-center justify-center rounded-full bg-primary/10 shrink-0">
            <Link class="size-5 text-primary" />
          </div>
          <div>
            <DialogTitle>{{ $t("admin.owner.bind.title") }}</DialogTitle>
          </div>
        </div>
        <DialogDescription class="pt-1">
          {{ $t("admin.owner.bind.description", { name: owner?.name }) }}
        </DialogDescription>
      </DialogHeader>

      <div class="py-2">
        <Select
          :model-value="selectedUserId ? String(selectedUserId) : undefined"
          @update:model-value="(v) => (selectedUserId = v ? Number(v) : null)"
        >
          <SelectTrigger class="w-full">
            <SelectValue :placeholder="$t('admin.owner.bind.user-placeholder')" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem v-for="u in users.data.value" :key="u.id" :value="String(u.id)">
              {{ u.username
              }}{{
                u.firstName || u.lastName
                  ? ` (${[u.firstName, u.lastName].filter(Boolean).join(" ")})`
                  : ""
              }}
            </SelectItem>
          </SelectContent>
        </Select>
      </div>

      <DialogFooter>
        <Button variant="outline" @click="emit('update:open', false)">
          {{ $t("admin.owner.bind.cancel") }}
        </Button>
        <Button
          :disabled="loading || !selectedUserId"
          @click="selectedUserId && emit('confirm', selectedUserId)"
        >
          {{ $t("admin.owner.bind.confirm") }}
        </Button>
      </DialogFooter>
    </DialogContent>
  </Dialog>
</template>
