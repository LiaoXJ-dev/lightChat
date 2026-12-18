import instance from"../../utils/reqeust"

Page({
  data: {
    form: {
      phone: '19374144594', 
      password: '123456'
    }
  },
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
  async onLogin() {
    const { phone, password } = this.data.form
    // 简单校验
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({ title: '手机号格式不正确', icon: 'none' })  
      return
    }
    if (password.length < 6) {
      wx.showToast({ title: '密码至少6位', icon: 'none' })
      return
    }

    wx.showLoading({ title: '登录中' })
    const data = {
      username : phone,
      password: password
    }       
    const res = await instance.post("/user/user/login",data)
    console.log(res.data)
    if(res.data.code == 1){
      const userinfo = res.data.data
      const token = userinfo.token
      // 存入本地缓存，持久化保存
    wx.setStorageSync('userInfo', userinfo)
    wx.setStorageSync('token', token)

      console.log("你好")
      wx.switchTab({
        url: "/pages/mine/mine"
      })
      
    }
    
  },
  goRegist() {
    wx.navigateTo({ url: '/pages/regist/regist' })
  },
  forgetPwd() {
    wx.showToast({ title: '请联系管理员重置密码', icon: 'none' })
  }
})
