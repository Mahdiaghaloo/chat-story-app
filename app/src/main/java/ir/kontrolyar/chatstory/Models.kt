package ir.kontrolyar.chatstory

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String = "",
    val text: String = "",
    val isOutgoing: Boolean = false,
    val timestamp: String = ""
)

data class Choice(
    val text: String,
    val nextNodeId: String
)

data class StoryNode(
    val id: String,
    val sender: String,
    val text: String,
    val delayMs: Long = 1000,
    val choices: List<Choice> = emptyList()
)
