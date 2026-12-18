import ChatMessage from "../../../apis/ChatMessage"

Page({
  data: {
    chatSession: {}, // 会话列表传递过来的对象
    userInfo: {},
    inputText: '',
    toView: 'msg-bottom',
    postMessage: {},
    msgList: [],
    showPanel: false, // 功能面板是否展开
    uploading: false, // 图片上传中
    avatarUrl: '', // 上传组件回显地址
    uploadUrl: 'http://localhost:8080/upload/upload', // 改成你的上传接口
    funcTools: [
      { key: 'location', name: '位置', icon: '📍' },
      { key: 'file', name: '图片', icon: '🖼️' },
      { key: 'collect', name: '收藏', icon: '⭐' },
      { key: 'poke', name: '戳一戳', icon: '👆' }
    ]
  },

  onLoad(options) {
    const userInfo = wx.getStorageSync("userInfo")
    this.setData({
      userInfo
    })
 
    //好友详情页过来的 eventChannel 传递的对象  
    const eventChannel = this.getOpenerEventChannel()

    eventChannel.on('chatFriendData', (data) => {
      console.log('好友详情接收到的会话对象：', data.friendInfo)

      this.getSession(data.friendInfo.friendId,data.friendInfo.image)    
    })

   
        // 接收会话列表通过 eventChannel 传递的对象  
    eventChannel.on('chatSessionData', (data) => {
      console.log('接收到的会话对象：', data.chatSession)

      this.setData({
        chatSession: data.chatSession,
        "chatSession.id": data.chatSession.friendId
      })
      this.getChatMessage(this.data.chatSession.sessionid)
    })
  },

  //  根据好友id获取会话信息
  async getSession(friendId,avatar){
    const res = await ChatMessage.getChatSession(friendId)
    console.log("聊天页面的好友信息",res.data.data)
    this.setData({
      chatSession: res.data.data,
      "chatSession.avatar":avatar,
      "chatSession.otheruserid": friendId
    })
    this.getChatMessage(this.data.chatSession.id)
  },

  // 获取聊天记录
  async getChatMessage(sessionId) {
    try {
      const res = await ChatMessage.getChatMessage(sessionId)

      console.log('我的聊天记录：', res)

      // 兼容后端直接返回数组，或返回 { data: [] }
      const list = Array.isArray(res) ? res : (res.data || [])

      // 兼容 list.data 这种结构
      const msgList = Array.isArray(list) ? list : (list.data || [])

      // 统一处理 msgType，避免字符串 "2" 无法匹配数字 2
      const formattedList = msgList.map(item => {
        return {
          ...item,
          msgType: item.msgType === undefined || item.msgType === null
            ? item.msgType
            : Number(item.msgType)
        }
      })

      this.setData({
        msgList: formattedList
      })

      console.log("我的渲染数据", this.data.msgList)
      this.scrollToBottom()
    } catch (err) {
      console.error('获取聊天记录失败：', err)
    }
  },

  // 输入框内容变化
  onInput(e) {
    this.setData({
      inputText: e.detail.value
    })
  },

  // 键盘回车键发送
  onSendConfirm() {
    this.sendMsg()
  },

  // 输入框聚焦时自动收起功能面板
  onInputFocus() {
    if (this.data.showPanel) {
      this.setData({ showPanel: false })
    }
  },

  // 展开 / 收起功能面板
  togglePanel() {
    const next = !this.data.showPanel
    this.setData({ showPanel: next })
    if (next) wx.hideKeyboard() // 展开面板时收起键盘
  },

  // 功能项统一分发
  onFuncTap(e) {
    const key = e.currentTarget.dataset.key
    switch (key) {
      case 'location':
        this.chooseLocation()
        break
      case 'file':
        this.chooseAndUploadImage()
        break
      case 'collect':
        this.collectMessage()
        break
      case 'poke':
        this.poke()
        break
    }
  },

  // 选择图片并上传
  chooseAndUploadImage() {
    if (this.data.uploading) return

    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePath = res.tempFiles[0].tempFilePath
        this.uploadImage(tempFilePath)
      },
      fail: (err) => {
        console.log('选择图片取消或失败', err)
      }
    })
  },

  // 上传图片到服务器
  uploadImage(filePath) {
    this.setData({ uploading: true })
    wx.showLoading({ title: '上传中', mask: true })

    wx.uploadFile({
      url: this.data.uploadUrl,
      filePath: filePath,
      name: 'file', // 后端接收文件的字段名，和上传组件保持一致
      formData: {},
      success: (uploadRes) => {
        console.log('上传原始返回：', uploadRes.data)
        const imgUrl = this.parseUploadResult(uploadRes.data)

        if (!imgUrl) {
          wx.showToast({ title: '图片上传失败', icon: 'none' })
          return
        }

        // 上传成功：本地立即回显并发送图片消息
        this.sendImageMsg(imgUrl)
      },
      fail: (err) => {
        console.error('图片上传失败', err)
        wx.showToast({ title: '图片上传失败', icon: 'none' })
      },
      complete: () => {
        this.setData({ uploading: false })
        wx.hideLoading()
      }
    })
  },

  // 解析上传接口返回（兼容纯 URL 字符串 / JSON）
  parseUploadResult(rawData) {
    if (!rawData) return ''

    // 后端直接返回 URL 字符串
    if (
      typeof rawData === 'string' &&
      (rawData.startsWith('http://') || rawData.startsWith('https://'))
    ) {
      return rawData.trim()
    }

    // 后端返回 JSON 字符串
    try {
      const data = JSON.parse(rawData)
      return (
        data.data?.url ||
        data.data?.avatarUrl ||
        data.data?.path ||
        data.url ||
        data.avatarUrl ||
        data.path ||
        ''
      )
    } catch (err) {
      console.error('上传返回解析失败', err)
      return ''
    }
  },

  // 发送图片消息（msgType 约定为 2，和后端保持一致）
  async sendImageMsg(imgUrl) {
    const postDetail = {
      receiverId: this.data.chatSession.otheruserid,
      content: imgUrl,
      msgType: 2
    }

    // 本地立即回显
    const newMsg = {
      senderId: this.data.userInfo.id,
      avatar: this.data.chatSession.avatar,
      content: imgUrl,
      msgType: 2
    }

    this.setData({
      msgList: [...this.data.msgList, newMsg],
      showPanel: false
    }, () => {
      this.scrollToBottom()
    })

    try {
      await ChatMessage.postMessage(postDetail)
    } catch (err) {
      console.error('图片消息发送失败', err)
      wx.showToast({ title: '消息发送失败', icon: 'none' })
    }
  },

  // 点击气泡图片预览大图
  previewImage(e) {
    const url = e.currentTarget.dataset.url
    if (!url) return
    wx.previewImage({
      urls: [url],
      current: url
    })
  },

  // 图片加载失败
  onImgError(e) {
    const index = e.currentTarget.dataset.index
    console.error('图片加载失败，索引：', index)
    console.error('失败详情：', e.detail)
    console.error('当前消息：', this.data.msgList[index])

    wx.showToast({
      title: '图片加载失败',
      icon: 'none'
    })
  },

  // 上传组件：上传成功回调（备用，若你直接用组件选图可走这里）
  onUploadSuccess(e) {
    console.log('组件上传成功：', e.detail.url)
    this.setData({ avatarUrl: e.detail.url })
  },

  // 上传组件：删除图片回调
  onUploadRemove() {
    this.setData({ avatarUrl: '' })
  },

  // 发送自定义类型消息的公共方法（msgType 与后端约定好）
  async sendCustomMsg(payload) {
    const postDetail = {
      receiverId: this.data.chatSession.otheruserid,
      content: payload.content,
      msgType: payload.msgType
    }

    const newMsg = {
      senderId: this.data.userInfo.id,
      avatar: this.data.chatSession.avatar,
      content: payload.content,
      msgType: payload.msgType
    }

    this.setData({
      msgList: [...this.data.msgList, newMsg]
    }, () => {
      this.scrollToBottom()
    })

    try {
      await ChatMessage.postMessage(postDetail)
    } catch (err) {
      console.error('发送失败：', err)
    }
  },

  // 位置：调起微信选位置
  chooseLocation() {
    wx.chooseLocation({
      success: (res) => {
        const location = {
          name: res.name,
          address: res.address,
          latitude: res.latitude,
          longitude: res.longitude
        }
        this.sendCustomMsg({ msgType: 3, content: JSON.stringify(location) })
        this.setData({ showPanel: false })
      },
      fail: (err) => {
        if (err.errMsg && err.errMsg.indexOf('auth') > -1) {
          wx.showModal({
            title: '需要位置权限',
            content: '请在设置中允许使用位置信息',
            confirmText: '去设置',
            success: (r) => {
              if (r.confirm) wx.openSetting()
            }
          })
        }
      }
    })
  },

  // 文件：从微信聊天记录中选择文件（小程序没有直接访问手机文件系统的 API）
  chooseFile() {
    wx.chooseMessageFile({
      count: 1,
      type: 'file',
      success: (res) => {
        const file = res.tempFiles[0]
        // TODO：先 wx.uploadFile 上传到你的服务器/OSS 拿到 fileUrl，再发送
        // this.sendCustomMsg({
        //   msgType: 2,
        //   content: JSON.stringify({ name: file.name, size: file.size, url: fileUrl })
        // })
        wx.showToast({ title: '已选择：' + file.name, icon: 'none' })
        this.setData({ showPanel: false })
      },
      fail: () => {}
    })
  },

  // 收藏：这里用本地存储做示例，正式版建议换成后端收藏接口
  collectMessage() {
    const text = this.data.inputText.trim()
    if (!text) {
      wx.showToast({ title: '请先输入要收藏的内容', icon: 'none' })
      return
    }

    const list = wx.getStorageSync('favList') || []
    list.unshift({ content: text, time: Date.now() })
    wx.setStorageSync('favList', list)
    wx.showToast({ title: '已收藏', icon: 'success' })
    this.setData({ showPanel: false })
  },

  // 戳一戳：震动 + 发送一条自定义消息
  poke() {
    wx.vibrateShort({ type: 'light' })
    this.sendCustomMsg({ msgType: 4, content: '戳了戳你' })
    this.setData({ showPanel: false })
  },

  // 发送消息
  async sendMsg() {
    const text = this.data.inputText.trim()
    if (text === '') {
      wx.showToast({
        title: "内容不能为空",
        icon: "none"
      })
      return
    }

    console.log("到这里了")

    const postDetail = {
      receiverId: this.data.chatSession.otheruserid,
      content: text,
      msgType: 1
    }

    const newMsg = {
      senderId: this.data.userInfo.id,
      avatar: this.data.chatSession.avatar,
      content: text,
      msgType: 1
    }

    this.setData({
      msgList: [...this.data.msgList, newMsg],
      inputText: '' // 发送后清空输入框
    }, () => {
      // 等消息渲染完成后滚动到底部
      this.scrollToBottom()
    })

    try {
      const res = await ChatMessage.postMessage(postDetail)
      console.log(res)
    } catch (err) {
      console.error('消息发送失败：', err)
      wx.showToast({ title: '消息发送失败', icon: 'none' })
    }
  },

  // 滚动到底部
  scrollToBottom() {
    // 先清空再设置，确保连续发送时 scroll-into-view 能重新触发
    this.setData({ toView: '' }, () => {
      this.setData({ toView: 'msg-bottom' })
    })
  },

  goBack() {
    wx.navigateBack()
  }
})
