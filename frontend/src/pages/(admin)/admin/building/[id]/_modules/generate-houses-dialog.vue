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
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import z from "zod";

const props = defineProps<{
  open: boolean;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  confirm: [data: { floors: number; unitsPerFloor: number }];
}>();

const schema = z.object({
  floors: z.coerce.number().int().min(1).max(100),
  unitsPerFloor: z.coerce.number().int().min(1).max(50),
});

const form = useForm({ validationSchema: toTypedSchema(schema) });

const onSubmit = form.handleSubmit((values) => {
  emit("confirm", { floors: values.floors, unitsPerFloor: values.unitsPerFloor });
});
</script>

<template>
  <Dialog :open="props.open" @update:open="emit('update:open', $event)">
    <DialogContent class="sm:max-w-sm">
      <DialogHeader>
        <DialogTitle>{{ $t("admin.house.generate-title") }}</DialogTitle>
        <DialogDescription>{{ $t("admin.house.generate-description") }}</DialogDescription>
      </DialogHeader>
      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 py-2">
        <FormField v-slot="{ componentField }" name="floors">
          <FormItem>
            <FormLabel>{{ $t("admin.house.floors") }}</FormLabel>
            <FormControl>
              <Input type="number" min="1" v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>
        <FormField v-slot="{ componentField }" name="unitsPerFloor">
          <FormItem>
            <FormLabel>{{ $t("admin.house.units-per-floor") }}</FormLabel>
            <FormControl>
              <Input type="number" min="1" v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>
        <DialogFooter>
          <Button type="button" variant="outline" @click="emit('update:open', false)">
            {{ $t("admin.house.cancel") }}
          </Button>
          <Button type="submit" :disabled="loading">
            {{ $t("admin.house.generate-confirm") }}
          </Button>
        </DialogFooter>
      </form>
    </DialogContent>
  </Dialog>
</template>
