<script setup lang="ts">
import { useAuth } from "@/hooks/use-auth";
import { onBeforeMount } from "vue";
import { useRouter } from "vue-router";

const router = useRouter();

const { isAuthenticated } = useAuth();

onBeforeMount(() => {
  if (isAuthenticated.value) {
    router.push("/dashboard");
  } else {
    router.push("/auth/login");
  }
});
</script>
