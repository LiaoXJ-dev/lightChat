import instance from "../../utils/reqeust"

Page({
  data: {
    isNull: false,
    activeTab: "circle",
    swiperCurrent: 1, // 对应 activeTab: follow=0, circle=1, new=2
    keyword: "",
    postList: [],
    circleList: [],
    newList: []
  },

  onLoad() {
    // 初始化当前 Tab 对应的 swiper 下标
    this.setData({
      swiperCurrent: this.getTabIndex(this.data.activeTab)
    })
  },

  onShow() {
    wx.startPullDownRefresh()
  },

  async onPullDownRefresh() {
    try {
      await this.getPostList()
    } catch (error) {
      console.error("下拉刷新失败：", error)
      wx.showToast({
        title: "刷新失败",
        icon: "none"
      })
    } finally {
      wx.stopPullDownRefresh()
    }
  },

  // Tab 名称转下标
  getTabIndex(type) {
    const map = {
      follow: 0,
      circle: 1,
      new: 2
    }
    return map[type] ?? 1
  },

  // 下标转 Tab 名称
  getTabType(index) {
    const arr = ["follow", "circle", "new"]
    return arr[index] || "circle"
  },

  godetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/Mypost/Post-detail/detail?id=${id}`
    })
  },

  // 点击顶部 Tab
  switchTab(e) {
    const type = e.currentTarget.dataset.type
    this.setData({
      activeTab: type,
      swiperCurrent: this.getTabIndex(type)
    })

    // 切换后加载对应数据
    this.loadTabData(type)
  },

  // 左右滑动 swiper
  onSwiperChange(e) {
    const current = e.detail.current
    const type = this.getTabType(current)

    this.setData({
      activeTab: type,
      swiperCurrent: current
    })

    this.loadTabData(type)
  },

  // 根据 Tab 加载数据
  async loadTabData(type) {
    if (type === "follow") {
      await this.getPostList()
    } else if (type === "circle") {
      await this.getCircleList()
    } else if (type === "new") {
      await this.getNewList()
    }
  },

  tapLike(e) {
    const id = e.currentTarget.dataset.id
    const userInfo = wx.getStorageSync("userInfo")

    if (!userInfo) {
      wx.showToast({
        title: "请登录后操作",
        icon: "none"
      })
      return
    }

    const list = this.data.postList.map(item => {
      if (item.id === id) {
        const oldLiked = item.liked
        const oldLikeCount = item.likeCount || 0
        const newLikeCount = oldLiked
          ? Math.max(oldLikeCount - 1, 0)
          : oldLikeCount + 1

        return {
          ...item,
          liked: !oldLiked,
          likeCount: newLikeCount
        }
      }
      return item
    })

    this.setData({
      postList: list
    })
  },

  async getPostList() {
    const userInfo = wx.getStorageSync("userInfo")
    const userId = userInfo?.id

    try {
      const res = await instance.get("/post/list", {
        pageNum: 1,
        pageSize: 10,
        userId: userId ? userId : 0
      })

      const postList = res.data?.data?.records || []

      this.setData({
        postList,
        isNull: postList.length === 0
      })
    } catch (err) {
      console.error("获取帖子列表失败：", err)
      this.setData({
        postList: [],
        isNull: true
      })
    }
  },

  // 圈子列表，接口地址按你的后端修改
  async getCircleList() {
    try {
      const res = await instance.get("/post/list", {
        pageNum: 1,
        pageSize: 10
      })

      this.setData({
        circleList: res.data?.data?.records || []
      })
    } catch (err) {
      console.error("获取圈子列表失败：", err)
      this.setData({
        circleList: []
      })
    }
  },

  // 最新列表，接口地址按你的后端修改
  async getNewList() {
    try {
      const res = await instance.get("/post/list", {
        pageNum: 1,
        pageSize: 10
      })

      this.setData({
        newList: res.data?.data?.records || []
      })
    } catch (err) {
      console.error("获取最新列表失败：", err)
      this.setData({
        newList: []
      })
    }
  },

  async aboutLike(e) {
    const userId = wx.getStorageSync("userInfo").id
    if (!userId) return

    await instance.post("/post/like", {
      id: e.currentTarget.dataset.id,
      userId: userId
    })
  },

  async goSearch() {
    wx.navigateTo({
      url: "./search/search"
    })
  },

  goPublish() {
    wx.switchTab({
      url: "../publish/publish"
    })
  }
})
