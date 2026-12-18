class WxRequest {
  // 默认配置，放静态或者构造内，这里改成更稳妥写法
  constructor(params = {}) {
    this.defaults = {
      baseURL: "http://localhost:8080",
      url: "",
      data: null,
      method: "GET",
      header: {
        "Content-Type": "application/json"
      },
      timeout: 60000
    }
    // 合并用户传入配置
    this.defaults = Object.assign({}, this.defaults, params)
  }

  get(url, data = {}, config = {}) {
    return this.request(Object.assign({ url, data, method: "GET" }, config))
  }
  post(url, data = {}, config = {}) {
    return this.request(Object.assign({ url, data, method: "POST" }, config))
  }
  put(url, data = {}, config = {}) {
    return this.request(Object.assign({ url, data, method: "PUT" }, config))
  }
  delete(url, data = {}, config = {}) {
    return this.request(Object.assign({ url, data, method: "DELETE" }, config))
  }

  request(option) {
    // 每次请求独立生成 header，不污染 defaults
    const token = wx.getStorageSync("token")
    // 合并默认header + 本次传入header
    const header = { ...this.defaults.header, ...option.header }
    if (token) {
      header.authorization = token
    }

    // 拼接url，判断是否已经是绝对地址
    let reqUrl = option.url    
    if (!/^https?:\/\//.test(reqUrl)) {
      // 去除多余斜杠
      const base = this.defaults.baseURL.replace(/\/+$/, "")
      const path = reqUrl.replace(/^\/+/, "")
      reqUrl = `${base}/${path}`
    }

    // 合并全部配置，header 单独处理好传入
    const reqOpt = {
      ...this.defaults,
      ...option,
      url: reqUrl,
      header
    }

    return new Promise((resolve, reject) => {
      wx.request({
        ...reqOpt,
        success: (res) => {
          // 这里可以统一拦截 401，按需开启
          // if (res.statusCode === 401) { 清除token，跳转登录 }
          resolve(res)
        },
        fail: (err) => {       
          reject(err)  
        }
      })
    })
  }
}

const instance = new WxRequest({
  baseURL: "http://localhost:8080"
})
module.exports = instance
