Page({
  data: {
    userInfo: {},
    activeTab: 'home',
    tags: ['萌新'],
    defaultAvatar: 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4FbnQP6yfMxBgJ0F3YRqJCJ1aPAK2dQagdusBZg/0'
  },

  onShow() {
    // 每次进入页面都读取最新缓存
    const userInfo = wx.getStorageSync('userInfo') || {}
      console.log(userInfo)
    this.setData({
      userInfo
    })
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({
      activeTab: tab
    })
  },

  goBack() {
    wx.navigateBack({
      fail: () => {
        wx.switchTab({
          url: '/pages/index/index'
        })
      }
    })
  },

  editProfile() {
    wx.showToast({
      title: '编辑资料功能待接入',
      icon: 'none'
    })
  },

  goFollow() {
    wx.showToast({
      title: '我的关注',
      icon: 'none'
    })
  },

  goFans() {
    wx.showToast({
      title: '我的粉丝',
      icon: 'none'
    })
  },

  goPoints() {
    wx.showToast({
      title: '我的积分',
      icon: 'none'
    })
  },

  logout() {
    wx.showModal({
      title: '提示',
      content: '确定退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('userInfo')
          wx.removeStorageSync('token')
          wx.switchTab({
            url: '../../mine/mine'
          })
        }
      }
    })
  }
})
