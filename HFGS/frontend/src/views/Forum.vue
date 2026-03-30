<template>
  <div class="forum-page">
    <section class="fr-hero">
      <div class="fr-hero__glow" aria-hidden="true" />
      <div class="fr-hero__inner">
        <div class="fr-hero__badge">Community · 健康交流</div>
        <h1 class="fr-hero__title">健康论坛</h1>
        <p class="fr-hero__sub">分享饮食心得、运动与养生话题，与同路人一起成长。</p>
      </div>
    </section>

    <section class="fr-panel">
      <div class="fr-toolbar">
        <div class="fr-toolbar__left">
          <span class="fr-toolbar__title">全部帖子</span>
          <span v-if="total > 0" class="fr-toolbar__count">共 {{ total }} 条</span>
        </div>
        <el-button type="primary" class="fr-btn-emerald" @click="openCreate">
          <el-icon class="fr-ico"><Plus /></el-icon>
          发帖
        </el-button>
      </div>

      <div class="fr-list">
        <div
          v-for="p in posts"
          :key="p.id"
          class="fr-post-card"
          @click="openDetail(p.id)"
        >
          <img v-if="p.coverImageUrl" class="fr-post-card__cover" :src="p.coverImageUrl" alt="" />
          <div v-else class="fr-post-card__ph" aria-hidden="true">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <div class="fr-post-card__main">
            <div class="fr-post-card__top">
              <el-tag size="small" effect="light" class="fr-tag">{{ p.postType || '讨论' }}</el-tag>
              <span class="fr-post-card__title">{{ p.title }}</span>
            </div>
            <div class="fr-post-card__meta">
              {{ userNames[p.userId] || '用户' }} · {{ formatTime(p.createdAt) }}
            </div>
          </div>
          <div class="fr-post-card__side" @click.stop>
            <el-button
              class="fr-like"
              :class="{ 'is-liked': isPostLiked(p.id) }"
              link
              @click="toggleLikeOnList(p)"
            >
              <span class="fr-like__ico">{{ isPostLiked(p.id) ? '❤️' : '🤍' }}</span>
              <span>{{ p.likeCount ?? 0 }}</span>
            </el-button>
            <el-button
              v-if="canDelete(p)"
              type="danger"
              link
              size="small"
              @click="removePost(p.id)"
            >删除</el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!posts.length" description="暂无帖子，来发第一条吧" class="fr-empty" />
      <el-pagination
        v-if="total > pageSize"
        v-model:current-page="page"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        class="fr-pager"
        @current-change="load"
      />
    </section>

    <el-dialog
      v-model="createVisible"
      title="发布帖子"
      width="560px"
      class="hr-dialog"
      align-center
      destroy-on-close
      @close="resetCreate"
    >
      <el-form label-width="88px">
        <el-form-item label="类型">
          <el-select v-model="createForm.postType" style="width:100%">
            <el-option label="讨论" value="讨论" />
            <el-option v-if="isAdmin" label="新闻" value="新闻" />
            <el-option v-if="isAdmin" label="公告" value="公告" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="createForm.title" />
        </el-form-item>
        <el-form-item label="封面图">
          <input type="file" accept="image/*" @change="onCoverFile" />
          <span v-if="createForm.coverImageUrl" class="cover-url">{{ createForm.coverImageUrl }}</span>
        </el-form-item>
        <el-form-item label="正文">
          <el-input v-model="createForm.content" type="textarea" :rows="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" class="fr-btn-emerald" :loading="submitting" @click="submitPost">发布</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailVisible"
      title="帖子详情"
      width="640px"
      class="hr-dialog forum-detail-dlg"
      align-center
      destroy-on-close
    >
      <div v-if="detailPost" class="fr-detail">
        <img v-if="detailPost.coverImageUrl" class="fr-detail__cover" :src="detailPost.coverImageUrl" alt="" />
        <h3 class="fr-detail__title">{{ detailPost.title }}</h3>
        <p class="fr-detail__meta">{{ detailUserNames[detailPost.userId] }} · {{ formatTime(detailPost.createdAt) }}</p>
        <div class="fr-detail__body">{{ detailPost.content }}</div>
        <div class="fr-detail__like">
          <el-button
            round
            :class="detailLiked ? 'fr-like-pill is-on' : 'fr-like-pill'"
            @click="toggleLikeDetail"
          >
            {{ detailLiked ? '❤️ 已赞' : '🤍 点赞' }}
            <span class="fr-like-pill__n">{{ detailPost.likeCount ?? 0 }}</span>
          </el-button>
        </div>
        <div class="fr-comments-head">
          <span class="fr-comments-head__line" aria-hidden="true" />
          <span class="fr-comments-head__text">评论</span>
          <span class="fr-comments-head__line" aria-hidden="true" />
        </div>
        <div class="comment-tree">
          <ForumCommentItem
            v-for="root in commentTree"
            :key="root.id"
            :node="root"
            :user-names="detailUserNames"
            :can-delete="canDeleteComment"
            @reply="startReply"
            @delete="removeComment"
          />
        </div>
        <p v-if="replyTarget" class="reply-hint">
          回复 @{{ detailUserNames[replyTarget.userId] }}
          <el-button link type="primary" size="small" @click="replyTarget = null">取消</el-button>
        </p>
        <el-input
          v-model="commentText"
          type="textarea"
          :rows="2"
          :placeholder="replyTarget ? '回复评论…' : '写评论…'"
          class="fr-comment-input"
        />
        <el-button type="primary" class="fr-btn-emerald fr-send-btn" @click="sendComment">发送</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus, ChatDotRound } from '@element-plus/icons-vue'
import ForumCommentItem from '@/components/ForumCommentItem.vue'
import {
  getForumPosts,
  getForumPost,
  createForumPost,
  deleteForumPost,
  addForumComment,
  deleteForumComment,
  uploadForumCover,
  toggleForumPostLike,
  type ForumPost,
  type ForumComment
} from '@/api/forum'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const store = useUserStore()
const isAdmin = computed(() => store.isAdmin())
const currentUserId = computed(() => store.userInfo?.id)

const posts = ref<ForumPost[]>([])
const likedPostIdSet = ref<Set<number>>(new Set())
const userNames = ref<Record<number, string>>({})
const page = ref(1)
const pageSize = 10
const total = ref(0)

const createVisible = ref(false)
const submitting = ref(false)
const createForm = reactive({
  title: '',
  content: '',
  postType: '讨论',
  coverImageUrl: '' as string
})

const detailVisible = ref(false)
const detailPost = ref<ForumPost | null>(null)
const detailComments = ref<ForumComment[]>([])
const detailUserNames = ref<Record<number, string>>({})
const detailLiked = ref(false)
const commentText = ref('')
const replyTarget = ref<ForumComment | null>(null)

const formatTime = (t?: string) => (t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '')

type CommentNode = ForumComment & { children: CommentNode[] }

function buildCommentTree(flat: ForumComment[]): CommentNode[] {
  const sorted = [...flat].sort((a, b) => {
    const ta = a.createdAt ? new Date(a.createdAt).getTime() : 0
    const tb = b.createdAt ? new Date(b.createdAt).getTime() : 0
    return ta - tb
  })
  const map = new Map<number, CommentNode>()
  sorted.forEach(c => {
    map.set(c.id, { ...c, children: [] })
  })
  const roots: CommentNode[] = []
  sorted.forEach(c => {
    const node = map.get(c.id)!
    if (c.parentId == null) {
      roots.push(node)
    } else {
      const parent = map.get(c.parentId)
      if (parent) parent.children.push(node)
      else roots.push(node)
    }
  })
  return roots
}

const commentTree = computed(() => buildCommentTree(detailComments.value))

const isPostLiked = (postId: number) => likedPostIdSet.value.has(postId)

const load = async () => {
  const r = await getForumPosts(page.value - 1, pageSize)
  const d = (r as {
    data: {
      content: ForumPost[]
      totalElements: number
      userNames: Record<number, string>
      likedPostIds?: number[]
    }
  }).data
  posts.value = d.content || []
  total.value = d.totalElements || 0
  userNames.value = d.userNames || {}
  const lids = d.likedPostIds
  likedPostIdSet.value = new Set(Array.isArray(lids) ? lids : [])
}

const toggleLikeOnList = async (p: ForumPost) => {
  try {
    const r = await toggleForumPostLike(p.id)
    const { liked, likeCount } = (r as { data: { liked: boolean; likeCount: number } }).data
    p.likeCount = likeCount
    if (liked) likedPostIdSet.value.add(p.id)
    else likedPostIdSet.value.delete(p.id)
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const toggleLikeDetail = async () => {
  if (!detailPost.value) return
  try {
    const r = await toggleForumPostLike(detailPost.value.id)
    const { liked, likeCount } = (r as { data: { liked: boolean; likeCount: number } }).data
    detailLiked.value = liked
    detailPost.value.likeCount = likeCount
    if (liked) likedPostIdSet.value.add(detailPost.value.id)
    else likedPostIdSet.value.delete(detailPost.value.id)
    const row = posts.value.find(x => x.id === detailPost.value!.id)
    if (row) row.likeCount = likeCount
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const startReply = (c: ForumComment) => {
  replyTarget.value = c
}

const canDelete = (p: ForumPost) => isAdmin.value || p.userId === currentUserId.value

const removePost = async (id: number) => {
  await ElMessageBox.confirm('确定删除该帖？')
  await deleteForumPost(id)
  ElMessage.success('已删除')
  load()
}

const openCreate = () => {
  resetCreate()
  createVisible.value = true
}

const resetCreate = () => {
  createForm.title = ''
  createForm.content = ''
  createForm.postType = '讨论'
  createForm.coverImageUrl = ''
}

const onCoverFile = async (e: Event) => {
  const input = e.target as HTMLInputElement
  const f = input.files?.[0]
  if (!f) return
  const r = await uploadForumCover(f)
  createForm.coverImageUrl = (r as { data: string }).data
  ElMessage.success('封面上传成功')
}

const submitPost = async () => {
  if (!createForm.title.trim() || !createForm.content.trim()) {
    ElMessage.warning('请填写标题和正文')
    return
  }
  submitting.value = true
  try {
    await createForumPost({
      title: createForm.title,
      content: createForm.content,
      postType: createForm.postType,
      coverImageUrl: createForm.coverImageUrl || undefined
    })
    ElMessage.success('发布成功')
    createVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const openDetail = async (id: number) => {
  const r = await getForumPost(id)
  const d = (r as {
    data: {
      post: ForumPost
      comments: ForumComment[]
      userNames: Record<number, string>
      liked: boolean
    }
  }).data
  detailPost.value = d.post
  detailComments.value = d.comments || []
  detailUserNames.value = d.userNames || {}
  detailLiked.value = d.liked ?? false
  commentText.value = ''
  replyTarget.value = null
  detailVisible.value = true
}

const canDeleteComment = (c: ForumComment) => isAdmin.value || c.userId === currentUserId.value

const removeComment = async (id: number) => {
  await ElMessageBox.confirm('删除该评论？')
  await deleteForumComment(id)
  ElMessage.success('已删除')
  if (detailPost.value) openDetail(detailPost.value.id)
}

const sendComment = async () => {
  if (!detailPost.value || !commentText.value.trim()) return
  await addForumComment(detailPost.value.id, {
    content: commentText.value.trim(),
    parentId: replyTarget.value?.id
  })
  commentText.value = ''
  replyTarget.value = null
  ElMessage.success('已发送')
  openDetail(detailPost.value.id)
}

onMounted(async () => {
  await store.fetchUserInfo()
  load()
})
</script>

<style scoped>
.forum-page {
  max-width: 1100px;
  margin: 0 auto;
  padding-bottom: 32px;
}

/* Hero — 与健康记录页 hr-hero 同系配色 */
.fr-hero {
  position: relative;
  border-radius: 20px;
  padding: 36px 40px 40px;
  margin-bottom: 24px;
  overflow: hidden;
  background: linear-gradient(135deg, #0d4a3c 0%, #1a6b52 35%, #2d8a6e 70%, #3daf8a 100%);
  box-shadow:
    0 4px 24px rgba(13, 74, 60, 0.35),
    0 0 0 1px rgba(255, 255, 255, 0.08) inset;
}
.fr-hero__glow {
  position: absolute;
  inset: -40% -20% auto auto;
  width: 70%;
  height: 120%;
  background: radial-gradient(ellipse at center, rgba(255, 255, 255, 0.22) 0%, transparent 65%);
  pointer-events: none;
}
.fr-hero__inner {
  position: relative;
  z-index: 1;
}
.fr-hero__badge {
  display: inline-block;
  font-size: 12px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.75);
  margin-bottom: 10px;
  padding: 4px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.2);
}
.fr-hero__title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.04em;
  text-shadow: 0 2px 16px rgba(0, 0, 0, 0.15);
}
.fr-hero__sub {
  margin: 12px 0 0;
  max-width: 520px;
  font-size: 14px;
  line-height: 1.65;
  color: rgba(255, 255, 255, 0.88);
}

/* 主面板 */
.fr-panel {
  background: linear-gradient(180deg, #ffffff 0%, #f9fcfa 100%);
  border-radius: 20px;
  border: 1px solid rgba(26, 95, 74, 0.1);
  box-shadow: 0 4px 32px rgba(26, 95, 74, 0.08);
  padding: 16px 20px 24px;
}

.fr-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
  padding: 4px 0;
}
.fr-toolbar__left {
  display: flex;
  align-items: baseline;
  gap: 12px;
}
.fr-toolbar__title {
  font-size: 16px;
  font-weight: 700;
  color: #1a5f4a;
  letter-spacing: 0.03em;
}
.fr-toolbar__count {
  font-size: 13px;
  color: #909399;
}

.fr-btn-emerald {
  background: linear-gradient(135deg, #1a6b52 0%, #2a9575 100%) !important;
  border-color: transparent !important;
  box-shadow: 0 4px 14px rgba(26, 107, 82, 0.35);
}
.fr-btn-emerald:hover {
  filter: brightness(1.06);
}
.fr-ico {
  margin-right: 4px;
  vertical-align: middle;
}

.fr-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.fr-post-card {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 14px 16px;
  border-radius: 14px;
  cursor: pointer;
  border: 1px solid rgba(26, 95, 74, 0.08);
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.98) 0%, rgba(248, 252, 250, 0.95) 100%);
  box-shadow: 0 2px 12px rgba(26, 95, 74, 0.06);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.fr-post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(26, 95, 74, 0.12);
  border-color: rgba(26, 95, 74, 0.15);
}
.fr-post-card__cover {
  width: 88px;
  height: 66px;
  object-fit: cover;
  border-radius: 10px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}
.fr-post-card__ph {
  width: 88px;
  height: 66px;
  border-radius: 10px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(145deg, #e8f5f0, #d4ebe0);
  color: #1a5f4a;
  font-size: 28px;
  opacity: 0.85;
}
.fr-post-card__main {
  flex: 1;
  min-width: 0;
}
.fr-post-card__top {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.fr-tag {
  border: none !important;
  background: rgba(26, 95, 74, 0.1) !important;
  color: #1a5f4a !important;
}
.fr-post-card__title {
  font-weight: 700;
  font-size: 15px;
  color: #303133;
  line-height: 1.4;
}
.fr-post-card__meta {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
.fr-post-card__side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
  flex-shrink: 0;
}
.fr-like {
  font-size: 13px;
  color: #606266;
}
.fr-like.is-liked {
  color: #f56c6c;
}
.fr-like__ico {
  margin-right: 4px;
}

.fr-empty {
  padding: 24px 0;
}
.fr-pager {
  margin-top: 20px;
  justify-content: center;
}

.cover-url {
  font-size: 12px;
  color: #67c23a;
  margin-left: 8px;
}

/* 详情弹窗内 */
.fr-detail__cover {
  width: 100%;
  max-height: 220px;
  object-fit: cover;
  border-radius: 12px;
  margin-bottom: 14px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}
.fr-detail__title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #1a5f4a;
  letter-spacing: 0.02em;
}
.fr-detail__meta {
  font-size: 13px;
  color: #909399;
  margin: 8px 0 0;
}
.fr-detail__body {
  white-space: pre-wrap;
  line-height: 1.65;
  margin: 16px 0;
  padding: 14px 16px;
  border-radius: 12px;
  background: rgba(240, 248, 244, 0.6);
  border: 1px solid rgba(26, 95, 74, 0.08);
  color: #303133;
}
.fr-detail__like {
  margin: 8px 0 20px;
}
.fr-like-pill {
  border: 1px solid rgba(26, 95, 74, 0.2) !important;
  background: #fff !important;
  color: #606266 !important;
}
.fr-like-pill.is-on {
  border-color: rgba(245, 108, 108, 0.45) !important;
  background: linear-gradient(180deg, #fff5f5 0%, #fff 100%) !important;
  color: #c45656 !important;
}
.fr-like-pill__n {
  margin-left: 6px;
  font-weight: 600;
}

.fr-comments-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 8px 0 14px;
}
.fr-comments-head__line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(26, 95, 74, 0.2), transparent);
}
.fr-comments-head__text {
  font-size: 14px;
  font-weight: 700;
  color: #1a5f4a;
  letter-spacing: 0.08em;
}

.reply-hint {
  font-size: 13px;
  color: #1a5f4a;
  margin: 10px 0 8px;
}
.fr-comment-input {
  margin-top: 4px;
}
.fr-send-btn {
  margin-top: 10px;
}
</style>

<style>
/* 与健康记录页 hr-dialog 一致（弹窗挂到 body） */
.hr-dialog.el-dialog {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 24px 48px rgba(26, 95, 74, 0.18);
}
.hr-dialog .el-dialog__header {
  padding: 18px 20px 12px;
  margin: 0;
  background: linear-gradient(180deg, #f6fbf9 0%, #fff 100%);
  border-bottom: 1px solid rgba(26, 95, 74, 0.08);
}
.hr-dialog .el-dialog__title {
  font-weight: 700;
  font-size: 17px;
  color: #1a5f4a;
}
.forum-detail-dlg .el-dialog__body {
  padding-top: 12px;
}
</style>
