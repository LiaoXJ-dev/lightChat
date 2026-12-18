import instance from "../utils/reqeust"

const uerFriend = {
   getList(){
    return instance.get("/user/friend/list")
   },
   getFriendDetail(friendId){
    return instance.get("/user/friend/detail",{
      friendId
    })

   }
}

export default uerFriend
