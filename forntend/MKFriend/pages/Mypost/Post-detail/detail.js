import instance from "../../../utils/reqeust"

/**
 * @typedef {import('../../../modules/mypost/types').Post} Post
 */

/**
 * @typedef {import("../../../modules/postComment/postComment").PostCommentVO} PostCommentVO
 */

Page({
  data: {
    postId: null,

    imgList: [
      "../../staic/ttjlxj.jpg",
      "../../staic/1.png",
      "../../staic/2.png"
    ],

    /** @type {Post} 帖子详情 */
    postDetail: {},

    /** @type {PostCommentVO[]} 评论列表 */
    commentList: [],
    // 子评论展开状态：{ 评论id: true/false }
    expandedMap: {
      1: true
    },

    // 当前回复信息
    replyInfo: {
      parentId: 0,
      replyUserId: null,
      replyUsername: ""
    },
    isFollow: false
  },

  onLoad(options) {
    console.log("路由参数：", options)
    console.log("帖子 id：", options.id)

    const id = options.id

    this.setData({
      postId: id
    })

    this.getPostDetail(id)
    // 测试死数据时先注释下面这行，避免接口数据覆盖死数据
    this.getCommonList(id)
  },

  async getPostDetail(id) {
    const res = await instance.get(`/post/${id}`)
    const detail = res.data.data

    this.setData({
      postDetail: detail
    })

    console.log(this.data.postDetail)
    this.getFollowStatus()

  },

  goBack() {
    wx.navigateBack()
  },

  follow() {
    wx.showToast({
      title: "已关注",
      icon: "success"
    })
  },

  onFocus(){
    console.log('聚焦了')
  },
  onBlur(){
    console.log("失焦了")
  },

  async getCommonList(id) {
    const res = await instance.get("/post/comment/list", {
      postId: id
    })

    const commentList = res.data || []

    // 默认展开所有有子评论的一级评论
    const expandedMap = {}
    commentList.forEach(comment => {
      if (comment.children && comment.children.length > 0) {
        expandedMap[comment.id] = true
      }
    })

    this.setData({
      commentList,
      expandedMap
    })

    console.log(this.data.commentList)
  },

  /**
   * 展开或收起子评论
   */
  toggleChildren(e) {
    const id = e.currentTarget.dataset.id
    const expandedMap = { ...this.data.expandedMap }

    expandedMap[id] = !expandedMap[id]

    this.setData({
      expandedMap
    })
  },

  /**
   * 点击回复评论
   */
  openReplyInput(e) {
    const { id, parentId, userId, username } = e.currentTarget.dataset

    this.setData({
      replyInfo: {
        parentId: parentId || id,
        replyUserId: userId,
        replyUsername: username
      }
    })

    wx.showToast({
      title: `回复 ${username}`,   
      icon: "none"
    })
  },
  // 关注
  async follow() {
    const userId = wx.getStorageSync("userInfo").id 
    if(!userId){ 
      wx.showToast({
        title: '请登录后再操作',
        icon:"none"
      })
    }   
    const targetUserId = this.data.postDetail.userId
    const res = await instance.post("/user/follow", {
      targetUserId:targetUserId
    })
  
    const data = res.data.data

    this.setData({
      "postDetail.followed": data.followed,
      "postDetail.mutualFollow": data.mutualFollow
    })
    wx.showToast({
      title: data.mutualFollow ? "已经互关" : "关注成功",
      icon: "none"
    })
  },


  //  取消关注
  async unfollow (){

    const userId = wx.getStorageSync("userInfo").id
    if(!userId){ 
      wx.showToast({
        title: '请登录后再操作',
        icon:"none"
      })
    }  

    const targetUserId = this.data.postDetail.userId
    const res = await instance.delete("/user/follow",{
      targetUserId: targetUserId
    })
    const data = res.data.data

    this.setData({
      "postDetail.followed": data.followed,
      "postDetail.mutualFollow": data.mutualFollow
    })
  },

  // 查询关注状态
  async getFollowStatus() {
    const userId  = wx.getStorageSync('userInfo').id
    if(!userId){
      return
    }

  
    const targetUserId = this.data.postDetail.userId

    const res = await instance.get("/user/follow/status", {
      targetUserId: targetUserId
    })
    const data = res.data.data

    this.setData({
      "postDetail.followed": data.followed,
      "postDetail.mutualFollow": data.mutualFollow
    })
  }
  
})
