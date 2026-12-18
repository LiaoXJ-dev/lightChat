Component({
  data: {
    selected: 0,
    tabList: [
      { pagePath: "pages/index/index", text: "首页" },
      { pagePath: "pages/spark/spark", text: "广场" },
      { isAdd: true, text: "+" },
      { pagePath: "pages/message/message", text: "消息" },
      { pagePath: "pages/mine/mine", text: "我的" }
    ]
  },
  methods: {
    onTap(e) {
      const idx = e.currentTarget.dataset.index
      const item = this.data.tabList[idx]
      // 中间加号：通知当前页面弹出选择弹窗，不直接跳转
      if (item.isAdd) {
        const pages = getCurrentPages()
        const curPage = pages[pages.length - 1]
        if (curPage && curPage.openAddPopup) {
          curPage.openAddPopup()
        }
        return
      }
      // 正常 tab 切换
      wx.switchTab({
        url: "/" + item.pagePath
      })
      this.setData({ selected: idx })
    }
  }
})
