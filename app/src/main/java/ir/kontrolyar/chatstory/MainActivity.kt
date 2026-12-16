package ir.kontrolyar.chatstory

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import java.io.InputStreamReader

data class StoryResponse(
    val title: String = "",
    val startNodeId: String = "node_start",
    val nodes: List<StoryNode> = emptyList()
)

data class StoryNode(
    val id: String = "",
    val messages: List<NodeMessage> = emptyList(),
    val choices: List<Choice>? = null
)

data class NodeMessage(
    val sender: String = "",
    val senderName: String = "",
    val text: String = "",
    val delayMillis: Long = 1000L
)

data class Choice(
    val text: String = "",
    val nextNodeId: String = ""
)

class MainActivity : AppCompatActivity() {

    private lateinit var rvMessages: RecyclerView
    private lateinit var btnChoice1: Button
    private lateinit var btnChoice2: Button
    private lateinit var choicesContainer: LinearLayout
    private lateinit var tvHeaderStatus: TextView

    private lateinit var chatAdapter: ChatAdapter
    private val messageList = mutableListOf<ChatMessage>()
    private var storyMap = mapOf<String, StoryNode>()
    private var startNodeId = "node_start"

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var prefs: SharedPreferences
    private var isStoryUnlocked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("ChatStoryPrefs", Context.MODE_PRIVATE)
        isStoryUnlocked = prefs.getBoolean("is_story_unlocked", false)

        initViews()
        loadStoryJson()
        startStory()
    }

    private fun initViews() {
        rvMessages = findViewById(R.id.rvMessages)
        btnChoice1 = findViewById(R.id.btnChoice1)
        btnChoice2 = findViewById(R.id.btnChoice2)
        choicesContainer = findViewById(R.id.choicesContainer)
        tvHeaderStatus = findViewById(R.id.tvHeaderStatus)

        chatAdapter = ChatAdapter(messageList)
        rvMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvMessages.adapter = chatAdapter
    }

    private fun loadStoryJson() {
        try {
            val inputStream = assets.open("story.json")
            val reader = InputStreamReader(inputStream)
            val storyResponse = Gson().fromJson(reader, StoryResponse::class.java)
            storyMap = storyResponse.nodes.associateBy { it.id }
            startNodeId = storyResponse.startNodeId
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "خطا در بارگذاری story.json", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startStory() {
        messageList.clear()
        chatAdapter.notifyDataSetChanged()
        processNode(startNodeId)
    }

    private fun processNode(nodeId: String) {
        val node = storyMap[nodeId] ?: return

        choicesContainer.visibility = View.GONE
        displayMessagesSequentially(node.messages, 0) {
            // دقیقا پس از رسیدن به نقطه اوج، قفل پرداخت ظاهر می‌شود
            if (nodeId == "node_paywall_climax" && !isStoryUnlocked) {
                showPaywallDialog(node)
            } else {
                if (!node.choices.isNullOrEmpty()) {
                    showChoices(node.choices)
                }
            }
        }
    }

    private fun displayMessagesSequentially(
        messages: List<NodeMessage>,
        index: Int,
        onComplete: () -> Unit
    ) {
        if (index >= messages.size) {
            tvHeaderStatus.text = "آنلاین"
            onComplete()
            return
        }

        val msg = messages[index]
        val isMe = msg.sender == "me"

        if (isMe) {
            addOutgoingMessage(msg.text)
            displayMessagesSequentially(messages, index + 1, onComplete)
        } else {
            tvHeaderStatus.text = "در حال نوشتن..."
            val delay = if (msg.delayMillis > 0) msg.delayMillis else 1200L

            handler.postDelayed({
                tvHeaderStatus.text = "آنلاین"
                addIncomingMessage(msg.text, msg.senderName)
                displayMessagesSequentially(messages, index + 1, onComplete)
            }, delay)
        }
    }

    private fun showPaywallDialog(node: StoryNode) {
        AlertDialog.Builder(this)
            .setTitle("🔓 پایان فصل اول (راز نیمه‌شب)")
            .setMessage("ادامه این داستان مهیج و پرونده‌های ترسناک دیگر در فصل دوم منتظر شماست!\n\nبا باز کردن نسخه کامل، به تمام فصل‌ها دسترسی داشته باشید.")
            .setCancelable(false)
            .setPositiveButton("🧪 تست شبیه‌سازی پرداخت (۱۹,۰۰۰ تومان)") { _, _ ->
                isStoryUnlocked = true
                prefs.edit().putBoolean("is_story_unlocked", true).apply()
                Toast.makeText(this, "✅ خرید موفقیت‌آمیز بود! فصل دوم آنلاک شد.", Toast.LENGTH_SHORT).show()
                if (!node.choices.isNullOrEmpty()) {
                    showChoices(node.choices)
                }
            }
            .setNegativeButton("شروع دوباره") { dialog, _ ->
                dialog.dismiss()
                prefs.edit().putBoolean("is_story_unlocked", false).apply()
                isStoryUnlocked = false
                startStory()
            }
            .show()
    }

    private fun showChoices(choices: List<Choice>) {
        choicesContainer.visibility = View.VISIBLE

        if (choices.isNotEmpty()) {
            btnChoice1.visibility = View.VISIBLE
            btnChoice1.text = choices[0].text
            btnChoice1.setOnClickListener {
                onChoiceSelected(choices[0])
            }
        } else {
            btnChoice1.visibility = View.GONE
        }

        if (choices.size > 1) {
            btnChoice2.visibility = View.VISIBLE
            btnChoice2.text = choices[1].text
            btnChoice2.setOnClickListener {
                onChoiceSelected(choices[1])
            }
        } else {
            btnChoice2.visibility = View.GONE
        }
    }

    private fun onChoiceSelected(choice: Choice) {
        choicesContainer.visibility = View.GONE

        // نمایش پیامی که کاربر انتخاب کرده است درون صفحه چت
        addOutgoingMessage(choice.text)

        if (choice.nextNodeId == "node_start") {
            prefs.edit().putBoolean("is_story_unlocked", false).apply()
            isStoryUnlocked = false
        }
        processNode(choice.nextNodeId)
    }

    private fun addIncomingMessage(text: String, sender: String) {
        messageList.add(ChatMessage(text = text, sender = sender, isOutgoing = false))
        chatAdapter.notifyItemInserted(messageList.size - 1)
        rvMessages.smoothScrollToPosition(messageList.size - 1)
    }

    private fun addOutgoingMessage(text: String) {
        messageList.add(ChatMessage(text = text, sender = "شما", isOutgoing = true))
        chatAdapter.notifyItemInserted(messageList.size - 1)
        rvMessages.smoothScrollToPosition(messageList.size - 1)
    }
}
