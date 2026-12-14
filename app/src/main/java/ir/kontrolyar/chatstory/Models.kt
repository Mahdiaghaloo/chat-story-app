package ir.kontrolyar.chatstory

data class ChatMessage(
    val id: String = "",
    val senderName: String = "",
    val messageText: String = "",
    val timestamp: String = "",
    val isUser: Boolean = false,
    val avatarResId: Int = 0
)

data class Story(
    val title: String,
    val startNodeId: String,
    val nodes: List<StoryNode>
)

data class StoryNode(
    val id: String,
    val messages: List<StoryMessage>,
    val choices: List<StoryChoice>?
)

data class StoryMessage(
    val sender: String,
    val senderName: String,
    val text: String,
    val delayMillis: Long
)

data class StoryChoice(
    val text: String,
    val nextNodeId: String
)
