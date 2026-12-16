package ir.kontrolyar.chatstory

data class ChatMessage(
    val id: String = "",
    val senderName: String = "",
    val messageText: String = "",
    val timestamp: String = "",
    val isUser: Boolean = false,
    val avatarResId: Int = 0
)


data class StoryChoice(
    val text: String,
    val nextNodeId: String
)
