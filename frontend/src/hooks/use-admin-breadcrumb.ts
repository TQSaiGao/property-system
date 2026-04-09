import { useBuildings } from "@/hooks/use-buildings";
import { useAdminRouteItem } from "@/hooks/use-admin-route-item";
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute } from "vue-router";

interface BreadcrumbItem {
  title: string;
  url: string;
}

interface DynamicMatcher {
  /** RegExp pattern for the route path */
  pattern: RegExp;
  /** URL of the parent item (must exist in useAdminRouteItem items) */
  parentUrl: string;
  /** Derive the leaf crumb title from the regex match */
  getTitle: (match: RegExpMatchArray) => string;
}

export const useAdminBreadcrumb = () => {
  const { t } = useI18n();
  const route = useRoute();
  const { items } = useAdminRouteItem();
  const { buildings } = useBuildings();

  /**
   * Dynamic matchers handle parameterized routes that are not in the static
   * items tree.  Add new entries here when new detail pages are introduced.
   */
  const dynamicMatchers = computed((): DynamicMatcher[] => [
    {
      pattern: /^\/admin\/building\/(\d+)$/,
      parentUrl: "/admin/building",
      getTitle: ([, id]) => {
        const building = buildings.data.value?.find((b) => b.id === Number(id));
        return building
          ? `${building.communityName} ${building.buildingNo}`
          : t("admin.house.title");
      },
    },
  ]);

  const breadcrumbItems = computed((): BreadcrumbItem[] => {
    const currentPath = route.path.replace(/\/$/, "") || "/";

    // 1. Try dynamic matchers first (parameterized routes)
    for (const matcher of dynamicMatchers.value) {
      const match = currentPath.match(matcher.pattern);
      if (match) {
        const parentItem = items.value.find((i) => i.url === matcher.parentUrl);
        return [
          { title: parentItem?.title ?? matcher.parentUrl, url: matcher.parentUrl },
          { title: matcher.getTitle(match), url: currentPath },
        ];
      }
    }

    // 2. Static item matching (exact path)
    for (const item of items.value) {
      const parentPath = item.url.replace(/\/$/, "") || "/";
      const parentCrumb: BreadcrumbItem = { title: item.title, url: item.url };

      if (parentPath === currentPath) {
        return [parentCrumb];
      }

      for (const child of item.items) {
        const childPath = child.url.replace(/\/$/, "") || "/";
        if (childPath === currentPath) {
          if (parentPath === childPath) return [parentCrumb];
          return [parentCrumb, { title: child.title, url: child.url }];
        }
      }
    }

    // 3. Fallback: show raw path (shouldn't normally be reached)
    return [{ title: currentPath, url: route.path }];
  });

  return { breadcrumbItems };
};
