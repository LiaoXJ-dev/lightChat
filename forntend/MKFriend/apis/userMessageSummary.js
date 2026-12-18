import instance from "../utils/reqeust"

const userMessageSummaryApi = {
  getCurrentSummary() {
    return instance.get("/user/message-summary/current")
  },
  getMessageCount(){
    return instance.get("/chat/unread/count")
  },
  getByUserId(userId) {
    return instance.get(`/user/message-summary/${userId}`)
  },

  addSummary(data) {
    return instance.post("/user/message-summary", data)
  },

  updateSummary(data) {
    return instance.put("/user/message-summary", data)
  },

  deleteById(id) {
    return instance.delete(`/user/message-summary/${id}`)
  },

  deleteByUserId(userId) {
    return instance.delete(`/user/message-summary/user/${userId}`)
  },

  increaseCount(type, count = 1) {
    return instance.post(
      `/user/message-summary/increase?type=${encodeURIComponent(type)}&count=${count}`
    )
  },

  decreaseCount(type, count = 1) {
    return instance.post(
      `/user/message-summary/decrease?type=${encodeURIComponent(type)}&count=${count}`
    )
  }
}

export default userMessageSummaryApi
