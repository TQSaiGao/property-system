<script setup lang="ts">
import "@vue-flow/core/dist/style.css";

import type { BuildingResponse, FeeResponse, OwnerResponse, RepairResponse } from "@/client";
import { useBuildings } from "@/hooks/use-buildings";
import { useFees } from "@/hooks/use-fees";
import { useOwners } from "@/hooks/use-owners";
import { useRepairs } from "@/hooks/use-repairs";
import { formatError } from "@/utils/fmt";
import { VueFlow, type Edge, type Node } from "@vue-flow/core";
import { GitBranch } from "lucide-vue-next";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { toast } from "vue-sonner";

import BuildingFormSheet from "../building/_modules/building-form-sheet.vue";
import FeeFormSheet from "../fee/_modules/fee-form-sheet.vue";
import OwnerFormSheet from "../owner/_modules/owner-form-sheet.vue";
import RepairFormSheet from "../repair/_modules/repair-form-sheet.vue";
import FlowControls from "./_modules/flow-controls.vue";
import FlowDetailPanel from "./_modules/flow-detail-panel.vue";
import FlowNodeBuilding from "./_modules/flow-node-building.vue";
import FlowNodeFee from "./_modules/flow-node-fee.vue";
import FlowNodeOwner from "./_modules/flow-node-owner.vue";
import FlowNodeRepair from "./_modules/flow-node-repair.vue";

const { t } = useI18n();

const { buildings, updateBuilding } = useBuildings();
const { owners, updateOwner } = useOwners();
const { fees, updateFee } = useFees();
const { repairs, updateRepair } = useRepairs();

const NODE_H = 72;
const SLOT = NODE_H + 20;
const BUILDING_X = 20;
const OWNER_X = 320;
const LEAF_X = 620;

const graphData = computed<{ nodes: Node[]; edges: Edge[] }>(() => {
  const bs = buildings.data.value ?? [];
  const os = owners.data.value ?? [];
  const fs = fees.data.value ?? [];
  const rs = repairs.data.value ?? [];

  const ownersByBuilding = new Map<number, OwnerResponse[]>();
  const feesByOwner = new Map<number, FeeResponse[]>();
  const repairsByOwner = new Map<number, RepairResponse[]>();

  for (const o of os) {
    if (o.buildingId) {
      const arr = ownersByBuilding.get(o.buildingId) ?? [];
      arr.push(o);
      ownersByBuilding.set(o.buildingId, arr);
    }
  }
  for (const f of fs) {
    if (f.ownerId) {
      const arr = feesByOwner.get(f.ownerId) ?? [];
      arr.push(f);
      feesByOwner.set(f.ownerId, arr);
    }
  }
  for (const r of rs) {
    if (r.ownerId) {
      const arr = repairsByOwner.get(r.ownerId) ?? [];
      arr.push(r);
      repairsByOwner.set(r.ownerId, arr);
    }
  }

  const nodes: Node[] = [];
  const edges: Edge[] = [];
  let y = 0;

  function addOwnerWithLeaves(owner: OwnerResponse, ownerX: number, buildingId?: number): number {
    const oFees = feesByOwner.get(owner.id) ?? [];
    const oRepairs = repairsByOwner.get(owner.id) ?? [];
    const leaves = [
      ...oFees.map((f) => ({ type: "fee" as const, data: f })),
      ...oRepairs.map((r) => ({ type: "repair" as const, data: r })),
    ];

    let ownerY: number;
    if (leaves.length > 0) {
      const leafStartY = y;
      for (const leaf of leaves) {
        const leafId = `${leaf.type}-${leaf.data.id}`;
        nodes.push({ id: leafId, type: leaf.type, position: { x: LEAF_X, y }, data: leaf.data });
        edges.push({
          id: `e-o${owner.id}-${leafId}`,
          source: `owner-${owner.id}`,
          target: leafId,
          type: "smoothstep",
          style: { stroke: leaf.type === "fee" ? "#f59e0b" : "#ef4444", strokeWidth: 1.5 },
        });
        y += SLOT;
      }
      ownerY = (leafStartY + y - SLOT) / 2;
    } else {
      ownerY = y;
      y += SLOT;
    }

    nodes.push({
      id: `owner-${owner.id}`,
      type: "owner",
      position: { x: ownerX, y: ownerY },
      data: owner,
    });

    if (buildingId !== undefined) {
      edges.push({
        id: `e-b${buildingId}-o${owner.id}`,
        source: `building-${buildingId}`,
        target: `owner-${owner.id}`,
        type: "smoothstep",
        style: { stroke: "#6366f1", strokeWidth: 1.5 },
      });
    }

    y += 12;
    return ownerY;
  }

  for (const building of bs) {
    const bOwners = ownersByBuilding.get(building.id) ?? [];
    const ownerYs: number[] = [];

    for (const owner of bOwners) {
      ownerYs.push(addOwnerWithLeaves(owner, OWNER_X, building.id));
    }

    let buildingY: number;
    if (ownerYs.length > 0) {
      buildingY = ownerYs.reduce((a, b) => a + b, 0) / ownerYs.length;
    } else {
      buildingY = y;
      y += SLOT;
    }

    nodes.push({
      id: `building-${building.id}`,
      type: "building",
      position: { x: BUILDING_X, y: buildingY },
      data: building,
    });
    y += 40;
  }

  for (const owner of os.filter((o) => !o.buildingId)) {
    addOwnerWithLeaves(owner, BUILDING_X, undefined);
  }

  return { nodes, edges };
});

const isLoading = computed(
  () =>
    buildings.isPending.value ||
    owners.isPending.value ||
    fees.isPending.value ||
    repairs.isPending.value,
);

const stats = computed(() => ({
  buildings: buildings.data.value?.length ?? 0,
  owners: owners.data.value?.length ?? 0,
  fees: fees.data.value?.length ?? 0,
  repairs: repairs.data.value?.length ?? 0,
}));

// --- Node selection ---
const selectedNode = ref<{ type: string; data: unknown } | null>(null);

function onNodeClick({ node }: { node: Node }) {
  selectedNode.value = { type: node.type!, data: node.data };
}

function onPaneClick() {
  selectedNode.value = null;
}

// --- Edit form state ---
const editTarget = ref<{ type: string; data: unknown } | null>(null);
const editOpen = ref(false);

function openEdit() {
  if (!selectedNode.value) return;
  editTarget.value = { ...selectedNode.value };
  editOpen.value = true;
}

function closeEdit() {
  editOpen.value = false;
}

const isSaving = computed(
  () =>
    updateBuilding.isPending.value ||
    updateOwner.isPending.value ||
    updateFee.isPending.value ||
    updateRepair.isPending.value,
);

async function handleEditSubmit(formData: Record<string, unknown>) {
  if (!editTarget.value) return;
  const { type, data } = editTarget.value;
  try {
    let result: { error?: unknown };
    if (type === "building") {
      result = await updateBuilding.mutateAsync({
        id: (data as BuildingResponse).id,
        body: formData as any,
      });
      if (!result.error) toast.success(t("admin.building.form.update-success"));
    } else if (type === "owner") {
      result = await updateOwner.mutateAsync({
        id: (data as OwnerResponse).id,
        body: formData as any,
      });
      if (!result.error) toast.success(t("admin.owner.form.update-success"));
    } else if (type === "fee") {
      result = await updateFee.mutateAsync({ id: (data as FeeResponse).id, body: formData as any });
      if (!result.error) toast.success(t("admin.fee.form.update-success"));
    } else if (type === "repair") {
      result = await updateRepair.mutateAsync({
        id: (data as RepairResponse).id,
        body: formData as any,
      });
      if (!result.error) toast.success(t("admin.repair.form.update-success"));
    } else {
      return;
    }
    if (result.error) {
      toast.error(formatError(result.error));
      return;
    }
    editOpen.value = false;
    // Sync selected node data after update (cache is invalidated by the mutation)
    selectedNode.value = null;
  } catch (err) {
    toast.error(formatError(err));
  }
}

function handleRefresh() {
  buildings.refetch();
  owners.refetch();
  fees.refetch();
  repairs.refetch();
}
</script>

<template>
  <div class="flex flex-col" style="height: calc(100vh - 4rem)">
    <!-- Header -->
    <div class="flex items-center justify-between px-6 py-3 border-b bg-background shrink-0">
      <div class="flex items-center gap-3">
        <GitBranch class="size-5 text-muted-foreground" />
        <div>
          <h1 class="text-lg font-semibold">{{ $t("admin.flow.title") }}</h1>
          <p class="text-xs text-muted-foreground">{{ $t("admin.flow.description") }}</p>
        </div>
      </div>
      <div class="hidden sm:flex items-center gap-4 text-xs text-muted-foreground">
        <span class="flex items-center gap-1.5">
          <span class="size-2.5 rounded-sm bg-indigo-500 inline-block" />
          {{ $t("admin.flow.legend-building") }} {{ stats.buildings }}
        </span>
        <span class="flex items-center gap-1.5">
          <span class="size-2.5 rounded-sm bg-emerald-500 inline-block" />
          {{ $t("admin.flow.legend-owner") }} {{ stats.owners }}
        </span>
        <span class="flex items-center gap-1.5">
          <span class="size-2.5 rounded-sm bg-amber-500 inline-block" />
          {{ $t("admin.flow.legend-fee") }} {{ stats.fees }}
        </span>
        <span class="flex items-center gap-1.5">
          <span class="size-2.5 rounded-sm bg-red-500 inline-block" />
          {{ $t("admin.flow.legend-repair") }} {{ stats.repairs }}
        </span>
      </div>
    </div>

    <!-- Canvas area -->
    <div class="relative flex-1 overflow-hidden">
      <VueFlow
        :nodes="graphData.nodes"
        :edges="graphData.edges"
        fit-view-on-init
        :nodes-connectable="false"
        :elements-selectable="true"
        :min-zoom="0.05"
        :max-zoom="2"
        class="bg-muted/10"
        @node-click="onNodeClick"
        @pane-click="onPaneClick"
      >
        <template #node-building="props">
          <FlowNodeBuilding v-bind="props" />
        </template>
        <template #node-owner="props">
          <FlowNodeOwner v-bind="props" />
        </template>
        <template #node-fee="props">
          <FlowNodeFee v-bind="props" />
        </template>
        <template #node-repair="props">
          <FlowNodeRepair v-bind="props" />
        </template>

        <FlowControls :loading="isLoading" @refresh="handleRefresh" />
      </VueFlow>

      <!-- Detail panel overlay -->
      <transition
        enter-active-class="transition-transform duration-200 ease-out"
        enter-from-class="translate-x-full"
        enter-to-class="translate-x-0"
        leave-active-class="transition-transform duration-150 ease-in"
        leave-from-class="translate-x-0"
        leave-to-class="translate-x-full"
      >
        <FlowDetailPanel
          v-if="selectedNode"
          :type="selectedNode.type"
          :data="selectedNode.data"
          class="absolute top-0 right-0 h-full"
          @close="selectedNode = null"
          @edit="openEdit"
        />
      </transition>
    </div>
  </div>

  <!-- Edit sheets (rendered outside the canvas to avoid z-index issues) -->
  <BuildingFormSheet
    v-if="editTarget?.type === 'building'"
    v-model:open="editOpen"
    :building="editTarget.data as BuildingResponse"
    :loading="isSaving"
    @submit="handleEditSubmit"
    @update:open="closeEdit"
  />
  <OwnerFormSheet
    v-if="editTarget?.type === 'owner'"
    v-model:open="editOpen"
    :owner="editTarget.data as OwnerResponse"
    :loading="isSaving"
    @submit="handleEditSubmit"
    @update:open="closeEdit"
  />
  <FeeFormSheet
    v-if="editTarget?.type === 'fee'"
    v-model:open="editOpen"
    :fee="editTarget.data as FeeResponse"
    :loading="isSaving"
    @submit="handleEditSubmit"
    @update:open="closeEdit"
  />
  <RepairFormSheet
    v-if="editTarget?.type === 'repair'"
    v-model:open="editOpen"
    :repair="editTarget.data as RepairResponse"
    :loading="isSaving"
    @submit="handleEditSubmit"
    @update:open="closeEdit"
  />
</template>
