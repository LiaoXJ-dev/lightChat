Component({
  properties: {
    // 图片地址，支持父组件回显
    value: {
      type: String,
      value: ''
    },

    // 占位文字
    placeholder: {
      type: String,
      value: '上传图片'
    },

    // 上传接口地址
    uploadUrl: {
      type: String,
      value: 'http://localhost:8080/upload/upload'
    },

    // 上传文件字段名
    name: {
      type: String,
      value: 'file'
    },

    // 上传时携带的额外参数
    formData: {
      type: Object,
      value: {}
    },

    // 是否禁用
    disabled: {
      type: Boolean,
      value: false
    }
  },

  data: {
    // 页面预览地址：优先使用父组件传入的 value
    imageUrl: '',

    // 上传中状态
    uploading: false
  },

  observers: {
    value(val) {
      this.setData({
        imageUrl: val || ''
      })
    }
  },

  methods: {
    // 选择图片
    chooseImage() {
      if (this.data.disabled || this.data.uploading) {
        return
      }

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

    // 上传图片
    uploadImage(filePath) {
      this.setData({
        uploading: true
      })

      wx.showLoading({
        title: '上传中'
      })

      wx.uploadFile({
        url: this.data.uploadUrl,
        filePath,
        name: this.data.name,
        formData: this.data.formData,
        success: (uploadRes) => {
          console.log('上传原始返回：', uploadRes.data)

          const avatarPath = this.parseUploadResult(uploadRes.data)

          if (!avatarPath) {
            wx.showToast({
              title: '图片上传失败',
              icon: 'none'
            })
            return
          }

          // 先显示本地临时图片，上传成功后显示后端地址
          this.setData({
            imageUrl: avatarPath
          })

          // 通知父组件上传成功
          this.triggerEvent('success', {
            url: avatarPath,
            raw: uploadRes
          })

          wx.showToast({
            title: '上传成功'
          })
        },
        fail: (err) => {
          console.error('上传失败', err)

          this.triggerEvent('fail', err)

          wx.showToast({
            title: '图片上传失败',
            icon: 'none'
          })
        },
        complete: () => {
          this.setData({
            uploading: false
          })
          wx.hideLoading()
        }
      })
    },

    // 兼容 JSON 返回和纯 URL 返回
    parseUploadResult(rawData) {
      if (!rawData) {
        return ''
      }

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
          data.data ||
          ''
        )
      } catch (err) {
        console.error('上传返回解析失败', err)
        return ''
      }
    },

    // 预览图片
    previewImage() {
      if (!this.data.imageUrl) {
        return
      }

      wx.previewImage({
        urls: [this.data.imageUrl],
        current: this.data.imageUrl
      })
    },

    // 删除图片
    removeImage() {
      this.setData({
        imageUrl: ''
      })

      this.triggerEvent('remove', {
        url: ''
      })
    }
  }
})
