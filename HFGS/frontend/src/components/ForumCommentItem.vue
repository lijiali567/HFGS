<template>
  <div class="fc-node">
    <div class="fc-bubble">
      <div class="fc-bubble__inner">
        <span v-if="node.parentId" class="fc-reply-tag">回复</span>
        <strong class="fc-user">{{ userNames[node.userId] || '用户' }}</strong>
        <span class="fc-content">{{ node.content }}</span>
        <div class="fc-actions">
          <el-button type="primary" link size="small" class="fc-link" @click="$emit('reply', node)">回复</el-button>
          <el-button
            v-if="canDelete(node)"
            type="danger"
            link
            size="small"
            @click="$emit('delete', node.id)"
          >删</el-button>
        </div>
      </div>
    </div>
    <div v-if="node.children.length" class="fc-children">
      <ForumCommentItem
        v-for="ch in node.children"
        :key="ch.id"
        :node="ch"
        :user-names="userNames"
        :can-delete="canDelete"
        @reply="$emit('reply', $event)"
        @delete="$emit('delete', $event)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import type { ForumComment } from '@/api/forum'
import ForumCommentItem from './ForumCommentItem.vue'

export type CommentNode = ForumComment & { children: CommentNode[] }

defineProps<{
  node: CommentNode
  userNames: Record<number, string>
  canDelete: (c: ForumComment) => boolean
}>()

defineEmits<{
  reply: [c: ForumComment]
  delete: [id: number]
}>()
</script>

<style scoped>
.fc-node {
  margin-bottom: 8px;
}
.fc-bubble {
  border-radius: 12px;
  padding: 2px;
  background: linear-gradient(135deg, rgba(26, 107, 82, 0.18) 0%, rgba(45, 143, 112, 0.08) 100%);
}
.fc-bubble__inner {
  padding: 10px 12px;
  border-radius: 10px;
  background: linear-gradient(180deg, #f9fdfb 0%, #f4faf7 100%);
  border: 1px solid rgba(26, 95, 74, 0.1);
  font-size: 13px;
  line-height: 1.55;
}
.fc-reply-tag {
  display: inline-block;
  font-size: 11px;
  color: #1a5f4a;
  background: rgba(26, 95, 74, 0.1);
  padding: 2px 8px;
  border-radius: 999px;
  margin-right: 8px;
  vertical-align: middle;
}
.fc-user {
  color: #1a5f4a;
  font-weight: 700;
  margin-right: 4px;
}
.fc-content {
  color: #303133;
  word-break: break-word;
}
.fc-actions {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed rgba(26, 95, 74, 0.12);
}
.fc-link {
  font-weight: 600;
}
.fc-children {
  margin: 8px 0 0 0;
  padding: 4px 0 4px 16px;
  border-left: 3px solid rgba(42, 149, 117, 0.45);
  border-radius: 0 0 0 4px;
}
</style>
