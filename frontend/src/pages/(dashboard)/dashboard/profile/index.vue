<script setup lang="ts">
import { changePassword, type ChangePasswordRequest } from "@/client";
import { Avatar } from "@/components/ui/avatar";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Separator } from "@/components/ui/separator";
import { Skeleton } from "@/components/ui/skeleton";
import { useAuth } from "@/hooks/use-auth";
import { useProfile } from "@/hooks/use-profile";
import { formatError } from "@/utils/fmt";
import { zChangePasswordRequest } from "@/client/zod.gen";
import { toTypedSchema } from "@vee-validate/zod";
import { CalendarDays, Clock, KeyRound, Mail, Pencil, Phone, Shield, User } from "lucide-vue-next";
import { useMutation } from "@tanstack/vue-query";
import { useForm } from "vee-validate";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";
import z from "zod";

const { t } = useI18n();
const { authStorage } = useAuth();
const { profile, updateProfile } = useProfile();

const editOpen = ref(false);

const formSchema = z.object({
  firstName: z.string().max(50).optional(),
  lastName: z.string().max(50).optional(),
  email: z.string().email(t("profile.email-invalid")).or(z.literal("")).optional(),
});

const form = useForm({
  validationSchema: toTypedSchema(formSchema),
});

watch(
  () => profile.data.value,
  (data) => {
    if (data) {
      form.setValues({
        firstName: data.firstName ?? "",
        lastName: data.lastName ?? "",
        email: data.email ?? "",
      });
    }
  },
  { immediate: true },
);

const fullName = computed(() => {
  const u = profile.data.value;
  if (!u) return authStorage.value?.username ?? "";
  const parts = [u.firstName, u.lastName].filter(Boolean);
  return parts.length > 0 ? parts.join(" ") : u.username;
});

const avatarFallback = computed(() => {
  const u = profile.data.value;
  if (!u) return authStorage.value?.username ?? "?";
  const parts = [u.firstName, u.lastName].filter(Boolean);
  return parts.length > 0 ? parts.join(" ") : u.username;
});

function formatDate(dateStr?: string) {
  if (!dateStr) return "—";
  return new Date(dateStr).toLocaleDateString(undefined, {
    year: "numeric",
    month: "long",
    day: "numeric",
  });
}

function openEdit() {
  if (profile.data.value) {
    form.setValues({
      firstName: profile.data.value.firstName ?? "",
      lastName: profile.data.value.lastName ?? "",
      email: profile.data.value.email ?? "",
    });
  }
  editOpen.value = true;
}

// ── Change password ──────────────────────────────────────────────
const pwOpen = ref(false);

const pwSchema = zChangePasswordRequest
  .extend({
    confirmPassword: z.string(),
  })
  .refine((d) => d.newPassword === d.confirmPassword, {
    message: t("profile.passwords-not-match"),
    path: ["confirmPassword"],
  });

const pwForm = useForm({ validationSchema: toTypedSchema(pwSchema) });

const changePasswordMutation = useMutation({
  mutationFn: (body: ChangePasswordRequest) => changePassword({ body }),
});

const onChangePw = pwForm.handleSubmit(async (values) => {
  try {
    const result: Awaited<ReturnType<typeof changePassword>> =
      await changePasswordMutation.mutateAsync({
        currentPassword: values.currentPassword,
        newPassword: values.newPassword,
      });
    if ("error" in result && result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("profile.change-password-success"));
    pwOpen.value = false;
    pwForm.resetForm();
  } catch (error) {
    toast.error(formatError(error));
  }
});

// ── Edit profile ─────────────────────────────────────────────────
const onSubmit = form.handleSubmit(async (values) => {
  if (!profile.data.value) return;
  try {
    const result = await updateProfile.mutateAsync({
      email: values.email || undefined,
      firstName: values.firstName || undefined,
      lastName: values.lastName || undefined,
    });
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    toast.success(t("profile.update-success"));
    editOpen.value = false;
  } catch (error) {
    toast.error(formatError(error));
  }
});
</script>

<template>
  <div class="container max-w-4xl mx-auto p-4 sm:p-6 space-y-6">
    <!-- Hero Card -->
    <div
      class="rounded-xl border border-primary/10 bg-gradient-to-br from-primary/5 via-background to-background p-6"
    >
      <div class="flex flex-col sm:flex-row items-center sm:items-start gap-5">
        <!-- Avatar -->
        <div class="shrink-0">
          <Avatar :fallback="avatarFallback" size="xl" class="ring-4 ring-background shadow-md" />
        </div>

        <!-- Info -->
        <div class="flex-1 text-center sm:text-left min-w-0">
          <div v-if="profile.isPending.value" class="space-y-2">
            <Skeleton class="h-8 w-48 mx-auto sm:mx-0" />
            <Skeleton class="h-5 w-32 mx-auto sm:mx-0" />
            <div class="flex gap-2 justify-center sm:justify-start">
              <Skeleton class="h-6 w-16 rounded-full" />
              <Skeleton class="h-6 w-16 rounded-full" />
            </div>
          </div>
          <template v-else>
            <h2 class="text-2xl font-bold tracking-tight">{{ fullName }}</h2>
            <p class="text-muted-foreground text-sm mt-0.5">
              @{{ profile.data.value?.username ?? authStorage?.username }}
            </p>
            <div class="flex flex-wrap gap-2 justify-center sm:justify-start mt-3">
              <Badge variant="outline" class="gap-1.5">
                <Shield class="size-3" />
                {{ profile.data.value?.role ?? authStorage?.role }}
              </Badge>
              <Badge
                :variant="profile.data.value?.enabled !== false ? 'default' : 'secondary'"
                class="gap-1.5"
              >
                <div
                  :class="[
                    'size-1.5 rounded-full',
                    profile.data.value?.enabled !== false ? 'bg-white' : 'bg-muted-foreground',
                  ]"
                />
                {{
                  profile.data.value?.enabled !== false
                    ? $t("profile.status-active")
                    : $t("profile.status-inactive")
                }}
              </Badge>
            </div>
          </template>
        </div>

        <!-- Edit button -->
        <Button
          variant="outline"
          size="sm"
          class="shrink-0 gap-1.5"
          :disabled="profile.isPending.value"
          @click="openEdit"
        >
          <Pencil class="size-3.5" />
          {{ $t("profile.edit") }}
        </Button>
      </div>
    </div>

    <!-- Info cards -->
    <div class="grid gap-4 sm:grid-cols-2">
      <!-- Account info -->
      <Card>
        <CardHeader class="pb-3">
          <CardTitle class="text-base flex items-center gap-2">
            <div class="flex size-7 items-center justify-center rounded-lg bg-primary/10">
              <User class="size-3.5 text-primary" />
            </div>
            {{ $t("profile.account-info") }}
          </CardTitle>
        </CardHeader>
        <CardContent class="space-y-3">
          <template v-if="profile.isPending.value">
            <Skeleton v-for="i in 3" :key="i" class="h-12 w-full rounded-lg" />
          </template>
          <template v-else>
            <div class="flex items-center gap-3 p-3 rounded-lg bg-muted/40">
              <div
                class="flex size-8 items-center justify-center rounded-md bg-background border shrink-0"
              >
                <User class="size-3.5 text-muted-foreground" />
              </div>
              <div class="min-w-0">
                <p class="text-xs text-muted-foreground">
                  {{ $t("profile.username") }}
                </p>
                <p class="text-sm font-medium truncate">
                  {{ profile.data.value?.username ?? "—" }}
                </p>
              </div>
            </div>

            <div class="flex items-center gap-3 p-3 rounded-lg bg-muted/40">
              <div
                class="flex size-8 items-center justify-center rounded-md bg-background border shrink-0"
              >
                <Mail class="size-3.5 text-muted-foreground" />
              </div>
              <div class="min-w-0 flex-1">
                <p class="text-xs text-muted-foreground">
                  {{ $t("profile.email") }}
                </p>
                <p class="text-sm font-medium truncate">
                  {{ profile.data.value?.email || $t("profile.no-email") }}
                </p>
              </div>
            </div>

            <div class="flex items-center gap-3 p-3 rounded-lg bg-muted/40">
              <div
                class="flex size-8 items-center justify-center rounded-md bg-background border shrink-0"
              >
                <Phone class="size-3.5 text-muted-foreground" />
              </div>
              <div class="min-w-0">
                <p class="text-xs text-muted-foreground">
                  {{ $t("profile.phone") }}
                </p>
                <p class="text-sm font-medium truncate">
                  {{ authStorage?.phone || $t("profile.no-phone") }}
                </p>
              </div>
            </div>
          </template>
        </CardContent>
      </Card>

      <!-- Dates & activity -->
      <Card>
        <CardHeader class="pb-3">
          <CardTitle class="text-base flex items-center gap-2">
            <div class="flex size-7 items-center justify-center rounded-lg bg-primary/10">
              <CalendarDays class="size-3.5 text-primary" />
            </div>
            {{ $t("profile.account-info-description") }}
          </CardTitle>
        </CardHeader>
        <CardContent class="space-y-3">
          <template v-if="profile.isPending.value">
            <Skeleton v-for="i in 2" :key="i" class="h-12 w-full rounded-lg" />
          </template>
          <template v-else>
            <div class="flex items-center gap-3 p-3 rounded-lg bg-muted/40">
              <div
                class="flex size-8 items-center justify-center rounded-md bg-background border shrink-0"
              >
                <CalendarDays class="size-3.5 text-muted-foreground" />
              </div>
              <div class="min-w-0">
                <p class="text-xs text-muted-foreground">
                  {{ $t("profile.member-since") }}
                </p>
                <p class="text-sm font-medium">
                  {{ formatDate(profile.data.value?.createdAt) }}
                </p>
              </div>
            </div>

            <div class="flex items-center gap-3 p-3 rounded-lg bg-muted/40">
              <div
                class="flex size-8 items-center justify-center rounded-md bg-background border shrink-0"
              >
                <Clock class="size-3.5 text-muted-foreground" />
              </div>
              <div class="min-w-0">
                <p class="text-xs text-muted-foreground">
                  {{ $t("profile.last-updated") }}
                </p>
                <p class="text-sm font-medium">
                  {{ formatDate(profile.data.value?.updatedAt) }}
                </p>
              </div>
            </div>

            <Separator />

            <div class="px-1 space-y-1.5">
              <p class="text-xs text-muted-foreground">
                {{ $t("profile.personal-info-description") }}
              </p>
              <div class="flex gap-2 flex-wrap">
                <Button
                  variant="ghost"
                  size="sm"
                  class="h-7 text-xs px-2 gap-1.5 -ml-2"
                  @click="openEdit"
                >
                  <Pencil class="size-3" />
                  {{ $t("profile.edit") }}
                </Button>
                <Button
                  variant="ghost"
                  size="sm"
                  class="h-7 text-xs px-2 gap-1.5"
                  @click="pwOpen = true"
                >
                  <KeyRound class="size-3" />
                  {{ $t("profile.change-password") }}
                </Button>
              </div>
            </div>
          </template>
        </CardContent>
      </Card>
    </div>
  </div>

  <!-- Change Password Dialog -->
  <Dialog v-model:open="pwOpen">
    <DialogContent class="max-w-sm">
      <DialogHeader>
        <DialogTitle>{{ $t("profile.change-password") }}</DialogTitle>
      </DialogHeader>
      <form @submit.prevent="onChangePw" class="space-y-4 pt-1">
        <FormField v-slot="{ componentField }" name="currentPassword">
          <FormItem>
            <FormLabel>{{ $t("profile.current-password") }}</FormLabel>
            <FormControl>
              <Input type="password" v-bind="componentField" autocomplete="current-password" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="newPassword">
          <FormItem>
            <FormLabel>{{ $t("profile.new-password") }}</FormLabel>
            <FormControl>
              <Input type="password" v-bind="componentField" autocomplete="new-password" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <FormField v-slot="{ componentField }" name="confirmPassword">
          <FormItem>
            <FormLabel>{{ $t("profile.confirm-password") }}</FormLabel>
            <FormControl>
              <Input type="password" v-bind="componentField" autocomplete="new-password" />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <DialogFooter>
          <Button type="button" variant="outline" @click="pwOpen = false">
            {{ $t("profile.cancel") }}
          </Button>
          <Button type="submit" :disabled="changePasswordMutation.isPending.value">
            {{ $t("profile.save") }}
          </Button>
        </DialogFooter>
      </form>
    </DialogContent>
  </Dialog>

  <!-- Edit Dialog -->
  <Dialog v-model:open="editOpen">
    <DialogContent class="max-w-sm">
      <DialogHeader>
        <DialogTitle>{{ $t("profile.personal-info") }}</DialogTitle>
      </DialogHeader>

      <form @submit.prevent="onSubmit" class="space-y-4 pt-1">
        <div class="grid grid-cols-2 gap-3">
          <FormField v-slot="{ componentField }" name="firstName">
            <FormItem>
              <FormLabel>{{ $t("profile.first-name") }}</FormLabel>
              <FormControl>
                <Input v-bind="componentField" :placeholder="$t('profile.first-name')" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>

          <FormField v-slot="{ componentField }" name="lastName">
            <FormItem>
              <FormLabel>{{ $t("profile.last-name") }}</FormLabel>
              <FormControl>
                <Input v-bind="componentField" :placeholder="$t('profile.last-name')" />
              </FormControl>
              <FormMessage />
            </FormItem>
          </FormField>
        </div>

        <FormField v-slot="{ componentField }" name="email">
          <FormItem>
            <FormLabel>{{ $t("profile.email") }}</FormLabel>
            <FormControl>
              <Input
                type="email"
                v-bind="componentField"
                :placeholder="$t('profile.email-placeholder')"
              />
            </FormControl>
            <FormMessage />
          </FormItem>
        </FormField>

        <DialogFooter>
          <Button type="button" variant="outline" @click="editOpen = false">
            {{ $t("profile.cancel") }}
          </Button>
          <Button
            type="submit"
            :disabled="updateProfile.isPending.value || profile.isPending.value"
          >
            {{ $t("profile.save") }}
          </Button>
        </DialogFooter>
      </form>
    </DialogContent>
  </Dialog>
</template>
