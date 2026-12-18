Page({
  data: {
    islogin: false,
    userInfo: {},
    statusBarHeight: 20,
    menuButtonHeight: 32,
    menuButtonTop: 44
  },

  onLoad() {
    const systemInfo = wx.getSystemInfoSync()
    const menuButton = wx.getMenuButtonBoundingClientRect()

    this.setData({
      statusBarHeight: systemInfo.statusBarHeight,
      menuButtonHeight: menuButton.height,
      menuButtonTop: menuButton.top
    })
  },

  onShow() {
    const userInfo = wx.getStorageSync('userInfo') || {}

    this.setData({
      userInfo,
      islogin: !!userInfo.username
    })
  },

  goDetail() {
    wx.showToast({
      title: '进入个人详情',
      icon: 'none'
    })
    wx.navigateTo({
      url:"./myDetail/myDetail"
    })
  },

  lr() {
    wx.navigateTo({
      url: '/pages/login/login'
    })
  },

  onTap(e) {
    const text = e.currentTarget.dataset.text

    wx.showToast({
      title: text,
      icon: 'none'
    })
  }
})
