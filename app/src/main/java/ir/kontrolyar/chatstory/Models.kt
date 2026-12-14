package ir.kontrolyar.chatstory

data class ChatMessage(
    val sender: String,
    val text: String,
    val isOutgoing: Boolean
)

data class StoryChoice(
    val text: String,
    val nextNodeId: String
)
