import {
  getDashboard,
  getMonthlyFeeStats,
  getOverview,
  getRepairStatusStats,
} from "@/client/sdk.gen";
import type {
  AnnouncementDashboardInfo,
  FeeDashboardInfo,
  MonthlyFeeStats,
  OverviewStats,
  OwnerDashboardInfo,
  RepairDashboardInfo,
  RepairStatusStats,
  UserDashboardSummary,
} from "@/client/types.gen";
import { useQuery } from "@tanstack/vue-query";

export type {
  AnnouncementDashboardInfo,
  FeeDashboardInfo,
  MonthlyFeeStats,
  OverviewStats,
  OwnerDashboardInfo,
  RepairDashboardInfo,
  RepairStatusStats,
  UserDashboardSummary,
};

export const useStatsOverview = () =>
  useQuery({
    queryKey: ["stats-overview"],
    queryFn: async () => {
      const res = await getOverview();

      return (res.data ?? null) as OverviewStats | null;
    },
  });

export const useStatsFees = () =>
  useQuery({
    queryKey: ["stats-fees"],
    queryFn: async () => {
      const res = await getMonthlyFeeStats();

      return (res.data ?? []) as MonthlyFeeStats[];
    },
  });

export const useStatsRepairs = () =>
  useQuery({
    queryKey: ["stats-repairs"],
    queryFn: async () => {
      const res = await getRepairStatusStats();

      return (res.data ?? []) as RepairStatusStats[];
    },
  });

export const useUserDashboard = () =>
  useQuery({
    queryKey: ["me-dashboard"],
    queryFn: async () => {
      const res = await getDashboard();

      return (res.data ?? null) as UserDashboardSummary | null;
    },
  });
