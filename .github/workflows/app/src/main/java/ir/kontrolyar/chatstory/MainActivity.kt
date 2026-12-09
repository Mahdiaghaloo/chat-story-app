package ir.kontrolyar.chatstory

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var editTextMessage: EditText
    private lateinit var btnSend: Button
    
    private val messageList = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerViewChat)
        editTextMessage = findViewById(R.id.editTextMessage)
        btnSend = findViewById(R.id.btnSend)

        // Initial sample story messages
        messageList.add(ChatMessage("1", "سارا", "سلام! داستان امروز رو شروع کنیم؟", "10:00", false, R.mipmap.ic_launcher))
        messageList.add(ChatMessage("2", "من", "سلام سارا. آره حتماً، خیلی کنجکاوم!", "10:01", true, 0))
        messageList.add(ChatMessage("3", "سارا", "عالیه... دیشب اتفاق عجیبی توی اون عمارت قدیمی افتاد...", "10:02", false, R.mipmap.ic_launcher))

        chatAdapter = ChatAdapter(messageList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = chatAdapter

        btnSend.setOnClickListener {
            val text = editTextMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                val currentTime = timeFormat.format(Date())
                
                messageList.add(
                    ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        senderName = "من",
                        messageText = text,
                        timestamp = currentTime,
                        isUser = true,
                        avatarResId = 0
                    )
                )
                chatAdapter.notifyItemInserted(messageList.size - 1)
                recyclerView.scrollToPosition(messageList.size - 1)
                editTextMessage.setText("")
            }
        }
    }
}
