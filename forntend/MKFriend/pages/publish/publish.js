/**
 * @typedef {import('../../modules/mypost/types').Post} Post
 */
import instance from"../../utils/reqeust"
Page({
  data: {
    /** @type {Post} 帖子数据 */
    postDetail:{},
    title: '',
    titleLen: 0,
    content: '',
    contentLen: 0,
    // 这里保存的是后端返回的真实图片 URL
    imgList: [],
    circleId: null,
    circleName: '',
    locationName: '',
    showCircle: false,
    circleList: [],
    // 上传中的图片数量，可用于显示 loading
    uploadingCount: 0
  },

  onReady() {
    this.setData({ titleFocus: true })
  },

  onTitleInput(e) {
    const val = e.detail.value

    this.setData({
      title: val,
      titleLen: val.length,
      'postDetail.title': val
    })
  },

  onContentInput(e) {
    const val = e.detail.value

    this.setData({
      content: val,
      contentLen: val.length,
      'postDetail.content': val
    })
  },

//  选择图片
  chooseImage() {
    wx.chooseMedia({
      count: 9 - this.data.imgList.length,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: res => {
        const tempFiles = res.tempFiles

        tempFiles.forEach(file => {
          this.uploadImage(file.tempFilePath)
        })
      }
    })
  },

  // 上传单张图片
  uploadImage(filePath) {
    this.setData({
      uploadingCount: this.data.uploadingCount + 1
    })

    wx.showLoading({
      title: '图片上传中...',
      mask: true
    })

    // 上传图片··································
    wx.uploadFile({
      // 后端 Controller 前缀 /upload + 方法路径 /upload
      url: 'http://localhost:8080/upload/upload',

      // 必须和后端 @RequestParam("file") 一致
      name: 'file',

      filePath,

      success: uploadRes => {
        console.log('上传接口返回：', uploadRes)

        let imageUrl = ''

        try {
          // 后端直接 return String，所以返回内容可能是纯字符串
          const data = JSON.parse(uploadRes.data)
          imageUrl = typeof data === 'string' ? data : data.data || data.url
        } catch (error) {
          // 如果后端返回的不是 JSON，而是普通字符串
          imageUrl = uploadRes.data
          console.log("后端返回的地址",imageUrl)
        }

        if (!imageUrl) {
          wx.showToast({
            title: '图片上传失败',
            icon: 'none'
          })
          return
        }

        const imgList = [...this.data.imgList, imageUrl]

        this.setData({
          imgList,
          'postDetail.media': imgList
        })
      },

      fail: err => {
        console.error('图片上传失败：', err)
        wx.showToast({
          title: '图片上传失败',
          icon: 'none'
        })
      },

      complete: () => {
        const count = this.data.uploadingCount - 1

        this.setData({
          uploadingCount: count
        })

        if (count <= 0) {
          wx.hideLoading()
        }
      }
    })
  },

  previewImg(e) {
    const idx = e.currentTarget.dataset.index

    wx.previewImage({
      urls: this.data.imgList,
      current: this.data.imgList[idx]
    })
  },

  delImg(e) {
    const idx = e.currentTarget.dataset.index
    const imgList = [...this.data.imgList]

    imgList.splice(idx, 1)

    this.setData({
      imgList,
      'postDetail.media': imgList
    })
  },

  showCirclePopup() {
    this.setData({ showCircle: true })
  },

  hideCirclePopup() {
    this.setData({ showCircle: false })
  },

  selectCircle(e) {
    const { id, name } = e.currentTarget.dataset

    this.setData({
      circleId: id,
      circleName: name,
      showCircle: false,
      'postDetail.circleId': id
    })
  },

  chooseLocation() {
    wx.chooseLocation({
      success: res => {
        this.setData({
          locationName: res.name
        })
      }
    })
  },

  async submit() {
    const userInfo = wx.getStorageSync("userInfo")
    console.log("我的用户信息",userInfo)
    if(!userInfo){
        console.log("没有登录")
      wx.showToast({
        title: "请登录",
        icon: "none"
      })
            return  
    }

    
    console.log("登录了")

    
   
    const {
      title,
      content,
      imgList,
      circleId,
      locationName,
      postDetail,
      uploadingCount
    } = this.data

    if (!title.trim()) {
      wx.showToast({ title: '请填写标题', icon: 'none' })
      return
    }

    if (!content.trim()) {
      wx.showToast({ title: '请填写内容', icon: 'none' })
      return
    }

    if (uploadingCount > 0) {
      wx.showToast({ title: '图片还在上传中', icon: 'none' })
      return
    }
  
    // 页面表单数据同步到 postDetail
    const submitData = {
      ...postDetail,
      title: title.trim(),
      content: content.trim(),  
      media: imgList,
      circleId: circleId || null,
      status: 1,   
      userId:userInfo.id,
      avatar: userInfo.image,
      username:userInfo.username,
      isTop: 0
    }
  console.log("我提交的数据"+submitData)
    // 位置目前实体类中没有对应字段，先单独保存
    const extraData = {
      locationName
    }

    console.log('提交数据：', submitData)
    
    console.log('额外数据：', extraData)

    // 这里写你的请求接口
    // 例如：
      const res = await instance.post("/post/submit",submitData)
      console.log(res)
      wx.showToast({
        title: '发布成功',
        icon: 'success',
        duration: 2000
      })
      
      setTimeout(() => {
        wx.switchTab({
          url: '/pages/index/index'
        })
      }, 2000)
      
        }
})
