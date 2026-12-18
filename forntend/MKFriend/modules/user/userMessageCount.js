/**
 * 消息汇总数据
 * 数据库 message_summary 表对应的实体
 */
/**
 * @typedef {Object} MessageSummary
 * @property {number} id 主键 ID
 * @property {number} userId 用户 ID，关联 user 表 id
 * @property {number} commentCount 评论数
 * @property {number} likeCount 点赞数
 * @property {number} followerCount 粉丝数
 * @property {number} messageCount 私信消息数
 * @property {number} friendApplyCount 好友申请数
 * @property {string} createdAt 创建时间
 * @property {string} updatedAt 更新时间
 */

module.exports = {}
