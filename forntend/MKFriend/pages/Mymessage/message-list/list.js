import ChatMessage from "../../../apis/ChatMessage"
/**
 * @typedef {import("../../../modules/message/sessionList").ChatSessionVO} ChatSessionVO
 */


Page({
  data: {
    /**
     * 会话列表
     * @type {ChatSessionVO[]}
     */
    sessionList: [],
    userInfo:{}
  },
  onShow() {
    this.getMessageList()
    this.getUserInfo()
  },

  getUserInfo(){
    this.setData({
      userInfo: wx.getStorageSync("userInfo")
    })
  },
  // 返回上一页
  goBack() {
    const pages = getCurrentPages()

    if (pages.length > 1) {
      wx.navigateBack({
        delta: 1
      })
    } else {
      // 如果没有上一页，回到首页
      wx.switchTab({
        url: '/pages/index/index'
      })
    }
  },

  // 格式化会话时间
// 格式化会话时间
formatSessionTime(time) {
  if (!time) return ""

  const date = new Date(time)
  if (Number.isNaN(date.getTime())) return ""

  const now = new Date()

  const startOfToday = new Date(
    now.getFullYear(),
    now.getMonth(),
    now.getDate()
  ).getTime()

  const startOfTarget = new Date(
    date.getFullYear(),
    date.getMonth(),
    date.getDate()
  ).getTime()

  const dayDiff = Math.round((startOfToday - startOfTarget) / 86400000)

  // 今天：24 小时制，只显示时和分
  if (dayDiff === 0) {
    const hours = String(date.getHours()).padStart(2, "0")
    const minutes = String(date.getMinutes()).padStart(2, "0")
    return `${hours}:${minutes}`
  }

  // 昨天、前天、三天前、七天前
  const dayTextMap = {
    1: "昨天",
    2: "前天",
    3: "三天前",
    7: "七天前"
  }

  if (dayTextMap[dayDiff]) {
    return dayTextMap[dayDiff]
  }

  // 超过 7 天，显示月日
  const month = String(date.getMonth() + 1).padStart(2, "0")
  const day = String(date.getDate()).padStart(2, "0")
  return `${month}-${day}`
}
,

  async getMessageList() {
    try {
      const res = await ChatMessage.getMessageList("/chat/sessions")
      console.log("会话列表", res.data)

      // 兼容 res.data 直接是数组，或 res.data.data 是数组
      const list = Array.isArray(res.data)
        ? res.data
        : (res.data?.data ?? [])

      // 处理最后一条消息，最多显示 20 个字；同时格式化时间
      const sessionList = list.map(item => {
        const lastMsg = item.lastMsg || "暂无消息"

        return {
          ...item,
          lastMsg: lastMsg.length > 20
            ? lastMsg.slice(0, 20) + "..."
            : lastMsg,
          lastTime: this.formatSessionTime(item.lastTime)
        }
      })

      this.setData({
        sessionList
      })
    } catch (error) {
      console.error("获取会话列表失败", error)
      this.setData({
        sessionList: []
      })
    }
  },

 cleartap(sessionid){
   
  },
  goChat(e) {
    const { sessionid, otheruserid, username, avatar } = e.currentTarget.dataset

    // 组装需要传递的对象
    const chatSession = {
      sessionid,
      otheruserid,
      username,
      avatar
    }
    console.log("跳转之前的", chatSession)
    wx.navigateTo({
      url: `/pages/Mymessage/message-chat/chat`,
      success:async (res) => {

        // 通过 eventChannel 传递对象
        res.eventChannel.emit('chatSessionData', {
          chatSession  
        })
       //  清除角标
       const obj = {
        sessionid: chatSession.sessionid
       }
        const result = await ChatMessage.alreadyRead(obj)
        console.log(result)
      }
    })
  }

})
