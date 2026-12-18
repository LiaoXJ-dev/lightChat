import instance from "../../utils/reqeust"

Page({
  data: {
    // 头像上传成功后，后端返回的线上地址
    avatarPath: '',

    // 页面表单数据
    form: {
      nickname: '',
      phone: '',
      password: '',
      confirmPwd: ''
    }
  },

  // 通用输入绑定
  onInput(e) {
    const key = e.currentTarget.dataset.key
    const val = e.detail.value

    this.setData({
      [`form.${key}`]: val
    })
  },

  // 返回上一页
  goBack() {
    wx.navigateBack()
  },

  // 头像组件上传成功
  onAvatarSuccess(e) {
    const url = e.detail.url

    console.log('头像上传成功，地址：', url)

    this.setData({
      avatarPath: url
    })
  },

  // 头像组件删除图片
  onAvatarRemove() {
    console.log('头像已删除')

    this.setData({
      avatarPath: ''
    })
  },

  // 注册
  onRegister() {
    const { nickname, phone, password, confirmPwd } = this.data.form
    const { avatarPath } = this.data

    console.log('当前页面数据：', {
      nickname,
      phone,
      password,
      confirmPwd,
      avatarPath
    })

    // 头像校验
    if (!avatarPath) {
      wx.showToast({
        title: '请上传头像',
        icon: 'none'
      })
      return
    }

    // 昵称校验
    if (!nickname.trim()) {
      wx.showToast({
        title: '昵称不能为空',
        icon: 'none'
      })
      return
    }

    // 手机号校验
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({
        title: '手机号格式不正确',
        icon: 'none'
      })
      return
    }

    // 密码校验
    if (password.length < 6) {
      wx.showToast({
        title: '密码至少 6 位',
        icon: 'none'
      })
      return
    }

    // 确认密码校验
    if (password !== confirmPwd) {
      wx.showToast({
        title: '两次密码不一致',
        icon: 'none'
      })
      return
    }

    // 转换成后端 RegistDto 字段
    const registerData = {
      userName: nickname.trim(),
      phone: phone.trim(),
      password: password,
      confirmPassword: confirmPwd,
      avatarUrl: avatarPath
    }

    console.log('注册请求参数：', registerData)

    wx.showLoading({ title: '注册中' })

    instance
      .post('/user/user/regist', registerData)
      .then((res) => {
        wx.hideLoading()

        console.log('注册接口完整返回：', res)

        // 兼容 reqeust.js 封装后返回 res 或 res.data
        const result = res.data || res

        console.log('注册业务返回：', result)

        if (result.code === 200) {
          wx.showToast({ title: '注册成功' })

          setTimeout(() => {
            wx.redirectTo({
              url: '/pages/login/login'
            })
          }, 1000)
        } else {
          wx.showToast({
            title: result.msg || result.message || '注册失败',
            icon: 'none'
          })
        }
      })
      .catch((err) => {
        wx.hideLoading()
        console.error('注册请求失败：', err)

        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
      })
  },

  goLogin() {
    wx.navigateTo({
      url: '/pages/login/login'
    })
  }
})
