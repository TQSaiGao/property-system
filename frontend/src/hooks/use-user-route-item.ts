import { computed } from "vue";
import { useI18n } from "vue-i18n";
import {
  Car,
  ClipboardList,
  CreditCard,
  LayoutDashboard,
  Shield,
  User,
  Vote,
} from "lucide-vue-next";

import { useAuth } from "./use-auth";

export const useUserRouteItem = () => {
  const { t } = useI18n();

  const { authStorage } = useAuth();

  const items = computed(() => {
    const baseItems = [
      {
        title: t("sidebar.user.menu.dashboard"),
        url: "/dashboard",
        icon: LayoutDashboard,
        items: [
          {
            title: t("sidebar.user.menu.dashboard"),
            url: "/dashboard",
          },
        ],
      },
      {
        title: t("sidebar.user.menu.fees"),
        url: "/dashboard/fees",
        icon: CreditCard,
        items: [
          {
            title: t("sidebar.user.menu.fees"),
            url: "/dashboard/fees",
          },
        ],
      },
      {
        title: t("sidebar.user.menu.repairs"),
        url: "/dashboard/repairs",
        icon: ClipboardList,
        items: [
          {
            title: t("sidebar.user.menu.repairs"),
            url: "/dashboard/repairs",
          },
        ],
      },
      {
        title: t("sidebar.user.menu.vehicles"),
        url: "/dashboard/vehicles",
        icon: Car,
        items: [
          {
            title: t("sidebar.user.menu.vehicles"),
            url: "/dashboard/vehicles",
          },
        ],
      },
      {
        title: t("sidebar.user.menu.surveys"),
        url: "/dashboard/surveys",
        icon: Vote,
        items: [
          {
            title: t("sidebar.user.menu.surveys"),
            url: "/dashboard/surveys",
          },
        ],
      },
      {
        title: t("sidebar.user.menu.profile"),
        url: "/dashboard/profile",
        icon: User,
        items: [
          {
            title: t("sidebar.user.menu.profile"),
            url: "/dashboard/profile",
          },
        ],
      },
    ];

    if (authStorage.value?.role.toLowerCase() === "admin") {
      baseItems.push({
        title: t("sidebar.user.menu.admin"),
        url: "/admin",
        icon: Shield,
        items: [
          {
            title: t("sidebar.user.menu.admin"),
            url: "/admin",
          },
        ],
      });
    }

    return baseItems;
  });

  return {
    items,
  };
};
