package ir.kontrolyar.chatstory

data class ChatMessage(
    val senderName: String,
    val messageText: String,
    val isOutgoing: Boolean
)

data class StoryMessage(
    val senderName: String,
    val messageText: String,
    val isOutgoing: Boolean,
    val delayMillis: Long = 1500L
)

data class StoryChoice(
    val text: String,
    val nextNodeId: String
)

data class StoryNode(
    val id: String,
    val messages: List<StoryMessage>,
    val choices: List<StoryChoice>
)
