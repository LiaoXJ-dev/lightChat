Page({
  data: {
    keyword: '',
    autoFocus: true,
    hasSearched: false,
    resultList: [],    
    statusBarHeight: 20,
    menuButtonHeight: 32,
    hotKeywords: [
      '健身操30分钟跟练版',
      '小卧室布置灵感',
      '有生活感的文案',
      '高性价比蓝牙耳机推荐',
      '小众且有创意的礼物',
      '适合旅游的城市'
    ]
  },

  onLoad() {
    const menuButton = wx.getMenuButtonBoundingClientRect()
    const systemInfo = wx.getSystemInfoSync()
  
    this.setData({
      statusBarHeight: systemInfo.statusBarHeight,
      menuButtonHeight: menuButton.height
    })
  },
    

  onReady() {
    // 页面渲染完成后延迟聚焦，避免 focus 失效
    setTimeout(() => {
      this.setData({
        autoFocus: true
      })
    }, 300)
  },

  onSearchFocus() {
    console.log('输入框已聚焦')
  },

  goBack() {
    wx.navigateBack()
  },

  onSearchInput(e) {
    this.setData({
      keyword: e.detail.value
    })
  },

  clearKeyword() {
    this.setData({
      keyword: '',
      hasSearched: false,
      resultList: [],
      autoFocus: false
    })

    setTimeout(() => {
      this.setData({
        autoFocus: true
      })
    }, 50)
  },

  tapHotKeyword(e) {
    const keyword = e.currentTarget.dataset.keyword
    this.setData({
      keyword
    })
    this.doSearch(keyword)
  },

  onSearchConfirm() {
    const keyword = this.data.keyword.trim()

    if (!keyword) {
      wx.showToast({
        title: '请输入搜索内容',
        icon: 'none'
      })
      return
    }

    this.doSearch(keyword)
  },

  doSearch(keyword) {
    this.setData({
      hasSearched: true,
      autoFocus: false
    })

    console.log('搜索关键词：', keyword)

    // 这里替换成你的真实接口
    // wx.request({
    //   url: 'http://localhost:8080/xxx/search',
    //   method: 'GET',
    //   data: { keyword },
    //   success: (res) => {
    //     this.setData({
    //       resultList: res.data.data.records || []
    //     })
    //   }
    // })

    // 临时模拟数据
    this.setData({
      resultList: [
        { id: 1, title: keyword + ' 的搜索结果一' },
        { id: 2, title: keyword + ' 的搜索结果二' }
      ]
    })
  }
})
