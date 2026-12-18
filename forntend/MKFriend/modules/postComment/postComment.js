/**
 * 评论列表展示对象
 * @typedef {Object} PostCommentVO
 * @property {number} id 评论ID
 * @property {number} postId 帖子ID
 * @property {number} userId 评论用户ID
 * @property {number} parentId 父评论ID，0表示一级评论
 * @property {number|null} replyUserId 被回复用户ID
 * @property {string} content 评论内容
 * @property {number} likeCount 评论点赞数
 * @property {string} createdAt 创建时间
 * @property {string} username 评论人昵称
 * @property {string} avatar 评论人头像
 * @property {string|null} replyUsername 被回复人昵称
 * @property {PostCommentVO[]} children 子评论列表
 */

module.exports = {}
