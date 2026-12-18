/**
 * 帖子媒体资源
 * 后端存储图片/视频 URL 数组
 */
/**
 * @typedef {string[]} PostMedia
 */

/**
 * 帖子状态  
 * 0 草稿，1 正常，2 审核中，3 下架，4 删除
 */
/**
 * @typedef {0 | 1 | 2 | 3 | 4} PostStatus
 */

/**
 * 是否置顶
 * 0 否，1 是
 */
/**
 * @typedef {0 | 1} IsTop
 */

/**
 * 数据库 post 表对应的帖子实体
 *
 * @typedef {Object} Post
 * @property {number} id 帖子主键 ID
 * @property {number} userId 发布者用户 ID，关联 user 表 id
 * @property {string} username 发布者昵称
 * @property {number | null} circleId 圈子 ID，为空代表公开广场帖子
 * @property {string} title 帖子标题
 * @property {string} avatar 作者头像
 * @property {string} content 帖子正文内容
 * @property {PostMedia} media 图片/视频资源数组，存 URL
 * @property {number} viewCount 浏览量
 * @property {number} likeCount 点赞数
 * @property {number} commentCount 评论数
 * @property {number} collectCount 收藏数
 * @property {PostStatus} status 状态：0 草稿，1 正常，2 审核中，3 下架，4 删除
 * @property {IsTop} isTop 是否置顶：0 否，1 是
 * @property {string} createdAt 创建时间
 * @property {string} updatedAt 更新时间
 */

module.exports = {}
