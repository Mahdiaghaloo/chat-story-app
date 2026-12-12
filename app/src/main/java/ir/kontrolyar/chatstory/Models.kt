package ir.kontrolyar.chatstory

data class Story(
    val title: String = "",
    val startNodeId: String = "node_1",
    val nodes: Map<String, StoryNode> = emptyMap()
)

data class StoryNode(
    val id: String = "",
    val messages: List<MessageItem> = emptyList(),
    val choices: List<ChoiceItem> = emptyList()
)

data class MessageItem(
    val id: String = "",
    val text: String = "",
    val isIncoming: Boolean = true,
    val delayMillis: Long = 1000L
)

data class ChoiceItem(
    val text: String = "",
    val targetNodeId: String = ""
)
