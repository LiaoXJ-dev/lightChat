import userFriend from "../../../apis/userFriend"

Page({
  data: {
    /** 好友资料死数据 */
    friendInfo: {
    },

    /** 朋友圈死数据 */
    momentList: [
      {
        id: 1,
        image: "http://localhost:8080/upload/7dd728d5-e565-4262-945d-6b868c8bee7c.jpg"
      },
      {
        id: 2,
        image: "http://localhost:8080/upload/7dd728d5-e565-4262-945d-6b868c8bee7c.jpg"
      },
      {
        id: 3,
        image: "http://localhost:8080/upload/7dd728d5-e565-4262-945d-6b868c8bee7c.jpg"
      },
      {
        id: 4,
        image: "http://localhost:8080/upload/7dd728d5-e565-4262-945d-6b868c8bee7c.jpg"
      }
    ]
  },

  onLoad(options) {
    const friendId = options.friendId

    if(friendId){
        // 请求数据
        console.log("我的好友id",friendId)
        this.getInfo(friendId)
    }

    // 暂时使用死数据，后续接接口时可根据 options.friendId 请求详情
    // this.loadFriendDetail(options.friendId)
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
      // 没有上一页时，回到消息页
      wx.switchTab({
        url: "/pages/MyMessage/message",
        fail: () => {
          wx.reLaunch({
            url: "/pages/MyMessage/message"
          })
        }
      })
    }
  },

  //  获取好友信息
  async getInfo(friendId){
    const res = await userFriend.getFriendDetail(friendId)
    console.log("我的好友信息",res)
    this.setData({
      friendInfo: res.data
    })
  },
  /**
   * 发消息，进入聊天页
   */
  goChat() {
    const info = this.data.friendInfo
  
    console.log("好友详情信息",info)
    if (!info || !info.friendId) {
      wx.showToast({
        title: '缺少好友ID',
        icon: 'none'
      })
      return
    }
  
    wx.navigateTo({
      url: `../../Mymessage/message-chat/chat?friendId=${info.friendId}`,
      success: (res) => {
        // 把完整好友对象传给聊天页
        res.eventChannel.emit('chatFriendData', {
          friendInfo: info
        })
      }
    })
  },

  /**
   * 音视频通话
   */
  goVideoCall() {
    wx.showToast({
      title: "音视频通话暂未开放",
      icon: "none"
    })
  },

  /**
   * 编辑朋友资料
   */
  goEditProfile() {
    wx.showToast({
      title: "朋友资料编辑暂未开放",
      icon: "none"
    })
  },

  /**
   * 查看朋友圈
   */
  goMoments() {
    wx.showToast({
      title: "朋友圈暂未开放",
      icon: "none"
    })
  },

  /**
   * 预览朋友圈图片
   */
  previewMoment(e) {
    const index = e.currentTarget.dataset.index
    const urls = this.data.momentList.map(item => item.image)

    wx.previewImage({
      current: urls[index],
      urls
    })
  }
})
