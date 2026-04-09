<script setup lang="ts">
import { useWechatAuth } from "@/hooks/use-wechat-auth";
import { formatError } from "@/utils/fmt";
import { onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { toast } from "vue-sonner";

const route = useRoute();
const router = useRouter();
const { exchangeCode } = useWechatAuth();

onMounted(async () => {
  const code = route.query.code as string | undefined;
  if (!code) {
    toast.error("微信授权失败：未获取到 code");
    await router.replace("/auth/login");
    return;
  }

  const result = await exchangeCode.mutateAsync(code);
  if (result.error) {
    toast.error(formatError(result.error));
    await router.replace("/auth/login");
    return;
  }

  toast.success("微信登录成功");
  await router.replace("/dashboard");
});
</script>

<template>
  <div class="flex min-h-screen items-center justify-center">
    <p class="text-muted-foreground text-sm">正在处理微信登录…</p>
  </div>
</template>
