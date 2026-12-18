import instance from "../utils/reqeust"

const ChatMessage = {
  getMessageList() {
    return instance.get("/chat/sessions")
  },
  getChatMessage(sessionId) {
    return instance.get("/chat/messages/" + sessionId)
  },
  getChatSession(friendId){
    return instance.get("/chat/session/getOrCreate",{
      friendId,
    } )

  },
  postMessage(data){
    return instance.post("/chat/send",data)
  },
  alreadyRead(data){
    return instance.post("/chat/read",data)
  }
  
  
}

export default ChatMessage
