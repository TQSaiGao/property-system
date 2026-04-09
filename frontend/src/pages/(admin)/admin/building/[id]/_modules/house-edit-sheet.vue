<script setup lang="ts">
import { Button } from "@/components/ui/button";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
} from "@/components/ui/sheet";
import { Separator } from "@/components/ui/separator";
import { toTypedSchema } from "@vee-validate/zod";
import { useForm } from "vee-validate";
import { watch } from "vue";
import { User } from "lucide-vue-next";
import z from "zod";

interface HouseResponse {
  id: number;
  buildingId: number;
  floorNo: number;
  houseNo: string;
  area?: number;
  status: string;
  ownerId?: number;
  ownerName?: string;
  ownerPhone?: string;
}

const props = defineProps<{
  open: boolean;
  house: HouseResponse | null;
  loading: boolean;
}>();

const emit = defineEmits<{
  "update:open": [value: boolean];
  "unbind-owner": [];
  submit: [data: { area?: number; status?: string }];
}>();

const schema = z.object({
  area: z.coerce.number().positive().optional().or(z.literal("")),
  status: z.string().min(1),
});

const form = useForm({ validationSchema: toTypedSchema(schema) });

watch(
  () => props.house,
  (house) => {
    if (house) {
      form.setValues({
        area: house.area ?? "",
        status: house.status,
      });
    } else {
      form.resetForm();
    }
  },
  { immediate: true },
);

const onSubmit = form.handleSubmit((values) => {
  emit("submit", {
    area: values.area ? Number(values.area) : undefined,
    status: values.status,
  });
});
</script>

<template>
  <Sheet :open="props.open" @update:open="emit('update:open', $event)">
    <SheetContent class="sm:max-w-md overflow-y-auto flex flex-col gap-0">
      <SheetHeader class="pb-4">
        <SheetTitle>
          {{ $t("admin.house.edit-title") }}
          <span class="text-muted-foreground ml-1 text-base font-normal" v-if="house">
            {{ house.houseNo }}
          </span>
        </SheetTitle>
        <SheetDescription>{{ $t("admin.house.edit-description") }}</SheetDescription>
      </SheetHeader>
      <!-- Owner info (read-only) -->
      <div
        v-if="house?.ownerName"
        class="mx-4 mb-2 rounded-lg border bg-muted/40 px-4 py-3 flex items-center gap-3"
      >
        <div class="flex size-8 shrink-0 items-center justify-center rounded-full bg-primary/10">
          <User class="size-4 text-primary" />
        </div>
        <div class="min-w-0 flex-1">
          <p class="text-sm font-medium leading-none">{{ house.ownerName }}</p>
          <p v-if="house.ownerPhone" class="text-xs text-muted-foreground mt-1">
            {{ house.ownerPhone }}
          </p>
        </div>
        <Button
          type="button"
          variant="outline"
          size="sm"
          :disabled="loading"
          @click="emit('unbind-owner')"
        >
          {{ $t("admin.house.unbind-owner") }}
        </Button>
      </div>
      <div
        v-else-if="house"
        class="mx-4 mb-2 rounded-lg border border-dashed px-4 py-3 text-sm text-muted-foreground"
      >
        {{ $t("admin.house.no-owner") }}
      </div>

      <Separator class="mb-2" />

      <form @submit.prevent="onSubmit" class="flex flex-col gap-4 px-4 pb-6">
        <FormField v-slot="{ componentField }" name="area">
          <FormItem>
            <FormLabel>{{ $t("admin.house.area") }}</FormLabel>
            <FormControl>
              <Input type="number" step="0.01" v-bind="componentField" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="status">
          <FormItem>
            <FormLabel>{{ $t("admin.house.status.label") }}</FormLabel>
            <Select v-bind="componentField">
              <FormControl>
                <SelectTrigger class="w-full">
                  <SelectValue />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                <SelectItem value="VACANT">{{ $t("admin.house.status.vacant") }}</SelectItem>
                <SelectItem value="OCCUPIED">{{ $t("admin.house.status.occupied") }}</SelectItem>
                <SelectItem value="RESERVED">{{ $t("admin.house.status.reserved") }}</SelectItem>
              </SelectContent>
            </Select>
            <FormMessage />
          </FormItem>
        </FormField>

        <div class="flex gap-2 pt-2">
          <Button
            type="button"
            variant="outline"
            class="flex-1"
            @click="emit('update:open', false)"
          >
            {{ $t("admin.house.cancel") }}
          </Button>
          <Button type="submit" class="flex-1" :disabled="loading">
            {{ $t("admin.house.save") }}
          </Button>
        </div>
      </form>
    </SheetContent>
  </Sheet>
</template>
