package ir.kontrolyar.chatstory

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChatAdapter
    private lateinit var choicesContainer: LinearLayout
    private lateinit var tvStatus: TextView
    private val messageList = mutableListOf<MessageItem>()
    private var story: Story? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerViewChat)
        choicesContainer = findViewById(R.id.layoutChoices)
        tvStatus = findViewById(R.id.tvStatus)

        adapter = ChatAdapter(messageList)
        recyclerView.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        recyclerView.adapter = adapter

        loadStoryAndStart()
    }

    private fun loadStoryAndStart() {
        try {
            assets.open("story.json").use { inputStream ->
                val reader = InputStreamReader(inputStream)
                story = Gson().fromJson(reader, Story::class.java)
            }

            val startId = story?.startNodeId ?: "node_1"
            playNode(startId)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "خطا در لود داستان: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private fun playNode(nodeId: String) {
        val node = story?.nodes?.get(nodeId) ?: return

        lifecycleScope.launch {
            choicesContainer.removeAllViews()
            choicesContainer.visibility = View.GONE

            for (msg in node.messages) {
                if (msg.isIncoming) {
                    tvStatus.text = "در حال نوشتن..."
                }
                delay(msg.delayMillis)
                tvStatus.text = "آنلاین"

                messageList.add(msg)
                adapter.notifyItemInserted(messageList.size - 1)
                recyclerView.smoothScrollToPosition(messageList.size - 1)
            }

            showChoices(node.choices)
        }
    }

    private fun showChoices(choices: List<ChoiceItem>) {
        if (choices.isEmpty()) {
            tvStatus.text = "پایان فصل"
            return
        }

        choicesContainer.removeAllViews()
        for (choice in choices) {
            val button = Button(this).apply {
                text = choice.text
                setBackgroundResource(R.drawable.bg_choice_button)
                setTextColor(resources.getColor(R.color.text_choice, theme))
                setOnClickListener {
                    // ارسال پاسخ کاربر به صورت پیام سمت راست
                    val userMsg = MessageItem(
                        id = System.currentTimeMillis().toString(),
                        text = choice.text,
                        isIncoming = false,
                        delayMillis = 0
                    )
                    messageList.add(userMsg)
                    adapter.notifyItemInserted(messageList.size - 1)
                    recyclerView.smoothScrollToPosition(messageList.size - 1)

                    playNode(choice.targetNodeId)
                }
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 8, 0, 8)
            }
            button.layoutParams = params
            choicesContainer.addView(button)
        }
        choicesContainer.visibility = View.VISIBLE
    }
}
