<script setup lang="ts">
import { EditorContent, useEditor } from "@tiptap/vue-3";
import Image from "@tiptap/extension-image";
import StarterKit from "@tiptap/starter-kit";
import { uploadImageAdmin } from "@/client";
import { formatError } from "@/utils/fmt";
import { useMutation } from "@tanstack/vue-query";
import { Bold, ImagePlus, Italic, List, ListOrdered } from "lucide-vue-next";
import { ref, watch } from "vue";
import { toast } from "vue-sonner";

const props = withDefaults(
  defineProps<{
    modelValue?: string;
  }>(),
  {
    modelValue: "",
  },
);

const emit = defineEmits<{
  "update:modelValue": [value: string];
}>();

const fileInput = ref<HTMLInputElement>();
const uploading = ref(false);
const uploadImageMutation = useMutation({
  mutationFn: (file: File) => uploadImageAdmin({ body: { file } }),
});

// editor 先声明，handlePaste/handleDrop 通过闭包引用 insertImage（函数声明会提升）
const editor = useEditor({
  content: props.modelValue,
  extensions: [StarterKit, Image],
  editorProps: {
    attributes: {
      class:
        "min-h-[120px] px-3 py-2 text-sm focus:outline-none prose prose-sm max-w-none dark:prose-invert",
    },
    handlePaste(_, event) {
      const items = event.clipboardData?.items;
      if (!items) return false;
      for (const item of items) {
        if (item.type.startsWith("image/")) {
          const file = item.getAsFile();
          if (file) {
            insertImage(file);
            return true;
          }
        }
      }
      return false;
    },
    handleDrop(_, event, __, moved) {
      if (moved) return false;
      const file = event.dataTransfer?.files?.[0];
      if (file?.type.startsWith("image/")) {
        insertImage(file);
        return true;
      }
      return false;
    },
  },
  onUpdate: ({ editor }) => {
    const html = editor.getHTML();
    const text = editor.getText();
    emit("update:modelValue", text.trim() ? html : "");
  },
});

watch(
  () => props.modelValue,
  (val) => {
    if (!editor.value) return;
    const current = editor.value.getHTML();
    const currentText = editor.value.getText();
    const incoming = val ?? "";
    if (incoming === current) return;
    if (incoming === "" && !currentText.trim()) return;
    editor.value.commands.setContent(incoming, { emitUpdate: false });
  },
);

// insertImage 在 editor 之后声明，editor.value 引用顺序正确
async function insertImage(file: File) {
  uploading.value = true;
  try {
    const response = await uploadImageMutation.mutateAsync(file);
    if (response.data?.url) {
      editor.value?.chain().focus().setImage({ src: response.data.url }).run();
    } else if (response.error) {
      toast.error(formatError(response.error));
    }
  } catch (e) {
    toast.error(formatError(e));
  } finally {
    uploading.value = false;
  }
}

function triggerImageUpload() {
  fileInput.value?.click();
}

async function handleFileChange(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0];
  if (!file) return;
  (e.target as HTMLInputElement).value = "";
  await insertImage(file);
}
</script>

<template>
  <div class="rounded-md border border-input bg-transparent shadow-xs overflow-hidden">
    <!-- Toolbar -->
    <div class="flex items-center gap-0.5 px-2 py-1.5 border-b border-border bg-muted/30">
      <button
        type="button"
        class="p-1.5 rounded hover:bg-accent transition-colors"
        :class="{ 'bg-accent': editor?.isActive('bold') }"
        @click="editor?.chain().focus().toggleBold().run()"
        title="加粗"
      >
        <Bold class="size-3.5" />
      </button>
      <button
        type="button"
        class="p-1.5 rounded hover:bg-accent transition-colors"
        :class="{ 'bg-accent': editor?.isActive('italic') }"
        @click="editor?.chain().focus().toggleItalic().run()"
        title="斜体"
      >
        <Italic class="size-3.5" />
      </button>
      <div class="w-px h-4 bg-border mx-1" />
      <button
        type="button"
        class="p-1.5 rounded hover:bg-accent transition-colors"
        :class="{ 'bg-accent': editor?.isActive('bulletList') }"
        @click="editor?.chain().focus().toggleBulletList().run()"
        title="无序列表"
      >
        <List class="size-3.5" />
      </button>
      <button
        type="button"
        class="p-1.5 rounded hover:bg-accent transition-colors"
        :class="{ 'bg-accent': editor?.isActive('orderedList') }"
        @click="editor?.chain().focus().toggleOrderedList().run()"
        title="有序列表"
      >
        <ListOrdered class="size-3.5" />
      </button>
      <div class="w-px h-4 bg-border mx-1" />
      <button
        type="button"
        class="p-1.5 rounded hover:bg-accent transition-colors flex items-center gap-1 text-xs"
        :disabled="uploading"
        @click="triggerImageUpload"
        title="插入图片"
      >
        <ImagePlus class="size-3.5" />
        <span v-if="uploading" class="text-muted-foreground">上传中…</span>
      </button>
      <input
        ref="fileInput"
        type="file"
        accept="image/jpeg,image/png,image/gif,image/webp"
        class="hidden"
        @change="handleFileChange"
      />
    </div>

    <!-- Editor area -->
    <EditorContent :editor="editor" />
  </div>
</template>
