import instance from "../../../utils/reqeust"

Page({
  data: {
    messageList: [],
    loading: false,
    statusBarHeight: 20
  },

  onLoad() {
    // 获取手机状态栏高度，适配自定义导航栏
    const systemInfo = wx.getSystemInfoSync()
    this.setData({
      statusBarHeight: systemInfo.statusBarHeight || 20
    })

    this.getMessageList()
  },

  onPullDownRefresh() {
    this.getMessageList().finally(() => {
      wx.stopPullDownRefresh()
    })
  },

  /**
   * 返回上一页
   */
  goBack() {
    const pages = getCurrentPages()

    if (pages.length > 1) {
      wx.navigateBack({
        delta: 1
      })
    } else {
      // 如果当前页面没有上一页，例如直接打开，就回到首页
      wx.switchTab({
        url: "/pages/index/index",
        fail: () => {
          wx.reLaunch({
            url: "/pages/index/index"
          })
        }
      })
    }
  },

  /**
   * 获取消息列表
   */
  async getMessageList() {
    this.setData({ loading: true })

    try {
      // 接口成功后使用后端数据
      // const res = await instance.get("/user/notification/list")
      // const list = res.data?.data ?? res.data
      //
      // const messageList = list.map(item => ({
      //   ...item,
      //   timeText: this.formatTime(item.createdAt)
      // }))

      // 临时假数据
      const messageList = [
        {
          id: 1,
          fromUserId: 3,
          fromUsername: "加菲猫",
          fromUserAvatar: "https://aka.doubaocdn.com/s/example-avatar.png",
          content: "用户【加菲猫】关注了你",
          type: "FOLLOW",
          isRead: 0,
          createdAt: "2026-12-13 21:20:00",
          timeText: "刚刚"
        }
      ]

      this.setData({
        messageList
      })
    } catch (error) {
      console.error("获取消息列表失败", error)
      wx.showToast({
        title: "获取消息失败",
        icon: "none"
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  /**
   * 点击单条消息
   */
  handleMessageTap(e) {
    const id = e.currentTarget.dataset.id
    const item = this.data.messageList.find(msg => msg.id === id)
    if (!item) return

    // 标记单条已读
    this.markRead(id)

    // 根据消息类型跳转
    if (item.type === "FOLLOW") {
      wx.navigateTo({
        url: `/pages/user-detail/user-detail?id=${item.fromUserId}`
      })
    } else if (item.type === "COMMENT") {
      wx.navigateTo({
        url: `/pages/detail/detail?id=${item.bizId}`
      })
    } else if (item.type === "LIKE") {
      wx.navigateTo({
        url: `/pages/detail/detail?id=${item.bizId}`
      })
    }
  },

  /**
   * 标记单条已读
   */
  async markRead(id) {
    try {
      // await instance.put(`/user/notification/read/${id}`)

      const messageList = this.data.messageList.map(item => {
        if (item.id === id) {
          return { ...item, isRead: 1 }
        }
        return item
      })

      this.setData({ messageList })
    } catch (error) {
      console.error("标记已读失败", error)
    }
  },

  /**
   * 全部已读
   */
  async markAllRead() {
    try {
      // await instance.put("/user/notification/read-all")

      const messageList = this.data.messageList.map(item => ({
        ...item,
        isRead: 1
      }))

      this.setData({ messageList })

      wx.showToast({
        title: "已全部标记为已读",
        icon: "success"
      })
    } catch (error) {
      console.error("全部已读失败", error)
      wx.showToast({
        title: "操作失败",
        icon: "none"
      })
    }
  },

  /**
   * 简单时间格式化
   */
  formatTime(time) {
    if (!time) return ""

    const date = new Date(time.replace(/-/g, "/"))
    const now = new Date()
    const diff = now.getTime() - date.getTime()

    const minute = 60 * 1000
    const hour = 60 * minute
    const day = 24 * hour

    if (diff < minute) return "刚刚"
    if (diff < hour) return `${Math.floor(diff / minute)}分钟前`
    if (diff < day) return `${Math.floor(diff / hour)}小时前`
    if (diff < 7 * day) return `${Math.floor(diff / day)}天前`

    const month = date.getMonth() + 1
    const dayNum = date.getDate()
    return `${month}月${dayNum}日`
  }
})
