import { computed } from "vue";
import { useI18n } from "vue-i18n";
import {
  Bell,
  Bot,
  Building2,
  Car,
  CreditCard,
  GitBranch,
  Home,
  ImageIcon,
  LayoutDashboard,
  MessageSquare,
  Settings,
  Shield,
  Users,
  Vote,
  Wrench,
} from "lucide-vue-next";

export const useAdminRouteItem = () => {
  const { t } = useI18n();

  const items = computed(() => [
    {
      title: t("sidebar.admin.menu.overview"),
      url: "/admin",
      icon: Shield,
      items: [
        {
          title: t("sidebar.admin.menu.overview"),
          url: "/admin",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.user"),
      url: "/admin/user",
      icon: Users,
      items: [
        {
          title: t("sidebar.admin.menu.user"),
          url: "/admin/user",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.building"),
      url: "/admin/building",
      icon: Building2,
      items: [
        {
          title: t("sidebar.admin.menu.building"),
          url: "/admin/building",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.owner"),
      url: "/admin/owner",
      icon: Home,
      items: [
        {
          title: t("sidebar.admin.menu.owner"),
          url: "/admin/owner",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.fee"),
      url: "/admin/fee",
      icon: CreditCard,
      items: [
        {
          title: t("sidebar.admin.menu.fee"),
          url: "/admin/fee",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.repair"),
      url: "/admin/repair",
      icon: Wrench,
      items: [
        {
          title: t("sidebar.admin.menu.repair"),
          url: "/admin/repair",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.announcement"),
      url: "/admin/announcement",
      icon: Bell,
      items: [
        {
          title: t("sidebar.admin.menu.announcement"),
          url: "/admin/announcement",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.images"),
      url: "/admin/images",
      icon: ImageIcon,
      items: [
        {
          title: t("sidebar.admin.menu.images"),
          url: "/admin/images",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.vehicle"),
      url: "/admin/vehicles",
      icon: Car,
      items: [
        {
          title: t("sidebar.admin.menu.vehicle"),
          url: "/admin/vehicles",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.survey"),
      url: "/admin/surveys",
      icon: Vote,
      items: [
        {
          title: t("sidebar.admin.menu.survey"),
          url: "/admin/surveys",
        },
      ],
    },
    {
      title: "AI 调试",
      url: "/admin/ai",
      icon: Bot,
      items: [
        {
          title: "AI 调试",
          url: "/admin/ai",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.otp"),
      url: "/admin/otp",
      icon: MessageSquare,
      items: [
        {
          title: t("sidebar.admin.menu.otp"),
          url: "/admin/otp",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.flow"),
      url: "/admin/flow",
      icon: GitBranch,
      items: [
        {
          title: t("sidebar.admin.menu.flow"),
          url: "/admin/flow",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.config"),
      url: "/admin/config",
      icon: Settings,
      items: [
        {
          title: t("sidebar.admin.menu.config"),
          url: "/admin/config",
        },
      ],
    },
    {
      title: t("sidebar.admin.menu.user-dashboard"),
      url: "/dashboard",
      icon: LayoutDashboard,
      items: [
        {
          title: t("sidebar.admin.menu.user-dashboard"),
          url: "/dashboard",
        },
      ],
    },
  ]);

  return {
    items,
  };
};
