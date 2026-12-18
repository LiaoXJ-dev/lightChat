import userMessageSummaryApi from "../../apis/userMessageSummary"
import userFriend from "../../apis/userFriend"

/**
 * @typedef {import("../../modules/user/userMessageCount").MessageSummary} MessageSummary
 */
/**
 * @typedef {import("../../modules/user/userMessageCount").userFriend} userFriend
 */

Page({
  data: {
    /** 当前 tab：message 消息 / contact 联系人 */
    activeTab: "message",

    /** swiper 当前页：0 消息，1 联系人 */
    swiperCurrent: 0,

    /** 消息汇总 */
    messageSummary: {},

    /** 搜索关键词 */
    keyword: "",

    /** 联系人列表（页面渲染用） */
    contactList: [],

    /** 原始联系人列表，用于搜索过滤 */
    allContactList: [],

    /** 联系人加载状态 */
    contactLoading: false
  },

  onLoad() {
    console.log("message page onLoad")
    // 先加载一次联系人，切到联系人 tab 时也会刷新
    this.getFriends()
  },

  onShow() {
    this.getMessageCount()
    this.goMessageCount()
  },

  /**
   * 点击顶部 tab 切换
   */
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    const current = tab === "contact" ? 1 : 0

    this.setData({
      activeTab: tab,
      swiperCurrent: current
    })

    // 切换到联系人时，重新拉取最新好友列表
    if (tab === "contact") {
      this.getFriends()
    }
  },

  /**
   * 左右滑动 swiper 切换页面
   */
  onSwiperChange(e) {
    const current = e.detail.current
    const tab = current === 1 ? "contact" : "message"

    this.setData({
      swiperCurrent: current,
      activeTab: tab
    })

    // 滑动到联系人时刷新列表
    if (tab === "contact") {
      this.getFriends()
    }
  },

  /**
   * 获取联系人列表
   * 后端 /user/friend/list 直接返回 List<FriendVO>
   * 所以 res.data 就是数组（若项目有统一封装，也兼容 res.data.data）
   */
  async getFriends() {
    if (this.data.contactLoading) return

    this.setData({ contactLoading: true })

    try {
      const res = await userFriend.getList()
      console.log("联系人列表", res)

      // 兼容三种返回结构：
      // 1. 后端直接返回数组：res.data = [...]
      // 2. 统一 Result 包装：res.data.data = [...]
      // 3. 分页结构：res.data.rows = [...]
      let list = []

      if (Array.isArray(res.data)) {
        list = res.data
      } else if (res.data && Array.isArray(res.data.data)) {
        list = res.data.data
      } else if (Array.isArray(res.data?.rows)) {
        list = res.data.rows
      }

      // 字段兜底，防止后端字段名不一致
      const formattedList = list.map(item => ({
        friendId: item.friendId ?? item.id,
        username: item.username ?? item.nickname ?? "",
        remark: item.remark ?? "",
        phone: item.phone ?? "",
        tags: item.tags ?? "",
        image: item.image ?? item.avatar ?? ""
      }))

      this.setData({
        contactList: formattedList,
        allContactList: formattedList
      })
    } catch (error) {
      console.error("获取联系人列表失败", error)
      wx.showToast({
        title: "联系人加载失败",
        icon: "none"
      })
    } finally {
      this.setData({ contactLoading: false })
    }
  },

  /**
   * 搜索联系人
   */
  onSearchInput(e) {
    const keyword = e.detail.value.trim()

    this.setData({
      keyword
    })

    const list = this.data.allContactList.filter(item => {
      const name = item.remark || item.username || ""
      const phone = item.phone || ""
      const tags = item.tags || ""

      return (
        name.includes(keyword) ||
        phone.includes(keyword) ||
        tags.includes(keyword)
      )
    })

    this.setData({
      contactList: list
    })
  },
   
  /**
   * 点击联系人，进入好友资料页
   */
  goChat(e) {
    const { friendId } = e.currentTarget.dataset

    if (!friendId) {
      wx.showToast({
        title: "缺少好友ID",
        icon: "none"
      })
      return
    }
    wx.navigateTo({
      url: `../friends/friendDetail/friendDetail?friendId=${friendId}`,
    })
    
  },

  /**
   * 获取消息汇总
   */
  async getMessageCount() {
    console.log("到这里了")

    const userInfo = wx.getStorageSync("userInfo")

    if (!userInfo || !userInfo.id) {
      console.warn("用户未登录或 userInfo 不存在")
      return
    }

    try {
      const res = await userMessageSummaryApi.getCurrentSummary()
      console.log("消息汇总结果", res)

      const data = res.data?.data ?? res.data

      if (!data) {
        return
      }

      // 兼容后端下划线字段，并统一转换成页面使用的驼峰字段
      this.setData({
        messageSummary: {
          id: data.id ?? 0,
          userId: data.userId ?? 0,
          commentCount: data.commentCount ?? 0,
          likeCount: data.likeCount ?? 0,
          followerCount: data.followerCount ?? 0,
          messageCount: data.messageCount ?? 0,
          friendApplyCount: data.friendApplyCount ?? 0,
          createdAt: data.createdAt ?? "",
          updatedAt: data.updatedAt ?? ""
        }
      })
    } catch (error) {
      console.error("获取消息汇总失败", error)
    }
  },

  /**
   * 获取未读消息数量
   */
  async goMessageCount() {
    try {
      const res = await userMessageSummaryApi.getMessageCount()
      console.log("未读消息数量", res.data.data)

      this.setData({
        "messageSummary.messageCount": res.data.data
      })
    } catch (error) {
      console.error("获取未读消息数量失败", error)
    }
  },

  goSystem() {
    wx.showToast({
      title: "进入系统通知",
      icon: "none"
    })
  },

  goFriendApply() {
    wx.showToast({
      title: "进入新朋友申请",
      icon: "none"
    })
  },

  goPrivateMsg() {
    wx.navigateTo({
      url: "/pages/Mymessage/message-list/list"
    })
  },

  goFansDetail() {
    wx.navigateTo({
      url: "../notify/newfans/newfans"
    })
  },

  goComment() {
    wx.showToast({
      title: "进入互动评论",
      icon: "none"
    })
  },

  goLike() {
    wx.showToast({
      title: "进入收到的赞",
      icon: "none"
    })
  }
})
