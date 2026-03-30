import request from './request'

export interface ForumPost {
  id: number
  userId: number
  title: string
  content: string
  postType?: string
  coverImageUrl?: string
  createdAt?: string
  likeCount?: number
}

export interface ForumComment {
  id: number
  postId: number
  userId: number
  content: string
  parentId?: number
  createdAt?: string
}

export const getForumPosts = (page = 0, size = 10) =>
  request.get<
    any,
    {
      data: {
        content: ForumPost[]
        totalElements: number
        userNames: Record<number, string>
        likedPostIds: number[]
      }
    }
  >('/forum/posts', { params: { page, size } })

export const getForumPost = (id: number) =>
  request.get<
    any,
    {
      data: {
        post: ForumPost
        comments: ForumComment[]
        userNames: Record<number, string>
        liked: boolean
      }
    }
  >(`/forum/posts/${id}`)

export const toggleForumPostLike = (id: number) =>
  request.post<any, { data: { liked: boolean; likeCount: number } }>(`/forum/posts/${id}/like`)

export const createForumPost = (data: {
  title: string
  content: string
  postType?: string
  coverImageUrl?: string
}) => request.post<any, { data: ForumPost }>('/forum/posts', data)

export const deleteForumPost = (id: number) => request.delete(`/forum/posts/${id}`)

export const addForumComment = (postId: number, data: { content: string; parentId?: number }) =>
  request.post<any, { data: ForumComment }>(`/forum/posts/${postId}/comments`, data)

export const deleteForumComment = (id: number) => request.delete(`/forum/comments/${id}`)

export const uploadForumCover = (file: File) => {
  const body = new FormData()
  body.append('file', file)
  return request.post<any, { data: string }>('/forum/upload-cover', body)
}
