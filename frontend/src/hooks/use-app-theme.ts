import { useLocalStorage } from "@vueuse/core";
import { computed } from "vue";

export enum AppTheme {
  Light = "light",
  Dark = "dark",
  System = "system",
}

export const useAppTheme = () => {
  const themMode = useLocalStorage<AppTheme>("app-theme", AppTheme.System);

  const theme = computed<Omit<AppTheme, AppTheme.System>>(() => {
    if (themMode.value === AppTheme.System) {
      return window.matchMedia("(prefers-color-scheme: dark)").matches
        ? AppTheme.Dark
        : AppTheme.Light;
    } else {
      return themMode.value;
    }
  });

  return {
    theme,
    themMode,
  };
};
