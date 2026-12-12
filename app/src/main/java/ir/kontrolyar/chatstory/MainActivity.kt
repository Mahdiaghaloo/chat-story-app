package ir.kontrolyar.chatstory

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// مدل‌های داده به صورت اختصاصی داخل اکتیویتی تا هیچ خطای Unresolved پیش نیاید
data class StoryRoot(
    @SerializedName("title") val title: String? = null,
    @SerializedName("startNodeId") val startNodeId: String? = null,
    @SerializedName("nodes") val nodes: Map<String, StoryNodeItem> = emptyMap()
)

data class StoryNodeItem(
    @SerializedName("id") val id: String? = null,
    @SerializedName("messages") val messages: List<StoryMessageItem> = emptyList(),
    @SerializedName("choices") val choices: List<StoryChoiceItem> = emptyList()
)

data class StoryMessageItem(
    @SerializedName("sender") val sender: String? = null,
    @SerializedName("text") val text: String = "",
    @SerializedName("isIncoming") val isIncoming: Boolean = true
)

data class StoryChoiceItem(
    @SerializedName("text") val text: String = "",
    @SerializedName("nextNodeId") val nextNodeId: String = ""
)

class MainActivity : AppCompatActivity() {

    private lateinit var rvMessages: RecyclerView
    private lateinit var choicesContainer: LinearLayout
    private lateinit var tvStatus: TextView
    private lateinit var tvContactName: TextView

    private val messages = mutableListOf<MessageItem>()
    private lateinit var chatAdapter: ChatAdapter

    private var storyData: StoryRoot? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvMessages = findViewById(R.id.rvMessages)
        choicesContainer = findViewById(R.id.choicesContainer)
        tvStatus = findViewById(R.id.tvStatus)
        tvContactName = findViewById(R.id.tvContactName)

        chatAdapter = ChatAdapter(messages)
        rvMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvMessages.adapter = chatAdapter

        loadStoryAndStart()
    }

    private fun loadStoryAndStart() {
        lifecycleScope.launch {
            try {
                val json = assets.open("story.json").bufferedReader().use { it.readText() }
                storyData = Gson().fromJson(json, StoryRoot::class.java)

                storyData?.let { data ->
                    tvContactName.text = data.title ?: "ناشناس"
                    val startId = data.startNodeId ?: data.nodes.keys.firstOrNull() ?: "start"
                    playNode(startId)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                tvStatus.text = "خطا در بارگذاری داستان"
            }
        }
    }

    private fun playNode(nodeId: String) {
        val root = storyData ?: return
        val node = root.nodes[nodeId]
        if (node == null) {
            tvStatus.text = "پایان فصل"
            choicesContainer.removeAllViews()
            choicesContainer.visibility = View.GONE
            return
        }

        // مخفی‌سازی و خالی کردن دکمه‌ها در حین ارسال پیام
        choicesContainer.removeAllViews()
        choicesContainer.visibility = View.GONE

        lifecycleScope.launch {
            for (msg in node.messages) {
                if (msg.isIncoming) {
                    tvStatus.text = "در حال نوشتن..."
                    val calculatedDelay: Long = (msg.text.length * 35L).coerceIn(1000L, 2200L)
                    delay(calculatedDelay)
                    triggerVibration()
                } else {
                    val userDelay: Long = 400L
                    delay(userDelay)
                }

                messages.add(MessageItem(msg.text, msg.isIncoming))
                chatAdapter.notifyItemInserted(messages.size - 1)
                rvMessages.smoothScrollToPosition(messages.size - 1)
            }

            if (node.choices.isEmpty()) {
                tvStatus.text = "پایان داستان"
                showRestartButton()
            } else {
                tvStatus.text = "آنلاین"
                val waitBeforeChoice: Long = 300L
                delay(waitBeforeChoice)
                showChoices(node.choices)
            }
        }
    }

    private fun showChoices(choices: List<StoryChoiceItem>) {
        choicesContainer.removeAllViews()
        choicesContainer.visibility = View.VISIBLE

        for (choice in choices) {
            val btn = Button(this).apply {
                text = choice.text
                textSize = 14f
                setTextColor(resources.getColor(android.R.color.white, theme))
                setBackgroundResource(R.drawable.bg_choice_button)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 10, 0, 10)
                }
                layoutParams = params

                setOnClickListener {
                    choicesContainer.removeAllViews()
                    choicesContainer.visibility = View.GONE

                    messages.add(MessageItem(choice.text, isIncoming = false))
                    chatAdapter.notifyItemInserted(messages.size - 1)
                    rvMessages.smoothScrollToPosition(messages.size - 1)

                    playNode(choice.nextNodeId)
                }
            }
            choicesContainer.addView(btn)
        }
    }

    private fun showRestartButton() {
        choicesContainer.removeAllViews()
        choicesContainer.visibility = View.VISIBLE

        val btnRestart = Button(this).apply {
            text = "شروع مجدد بازی 🔄"
            textSize = 15f
            setTextColor(resources.getColor(android.R.color.white, theme))
            setBackgroundResource(R.drawable.bg_choice_button)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 12, 0, 12)
            }
            layoutParams = params

            setOnClickListener {
                messages.clear()
                chatAdapter.notifyDataSetChanged()
                val startId = storyData?.startNodeId ?: "start"
                playNode(startId)
            }
        }
        choicesContainer.addView(btnRestart)
    }

    private fun triggerVibration() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(45L)
            }
        } catch (_: Exception) {}
    }
}
