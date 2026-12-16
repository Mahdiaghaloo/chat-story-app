package ir.kontrolyar.chatstory

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String = "",
    val text: String = "",
    val isOutgoing: Boolean = false,
    val timestamp: String = ""
)
