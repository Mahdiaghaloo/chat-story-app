package ir.kontrolyar.chatstory

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// مدل‌های مورد نیاز به صورت مستقیم همین‌جا تعریف شدند
data class StoryChoice(val text: String, val nextNodeId: String)

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var choicesContainer: LinearLayout
    private lateinit var tvTypingStatus: TextView
    private lateinit var adapter: ChatAdapter
    private val messageList = mutableListOf<ChatMessage>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerViewChat)
        choicesContainer = findViewById(R.id.choicesContainer)
        tvTypingStatus = findViewById(R.id.tvTypingStatus)

        adapter = ChatAdapter(messageList)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = adapter

        // شروع مرحله اول داستان
        startNode("start")
    }

    private fun addMessage(sender: String, text: String, isOutgoing: Boolean) {
        messageList.add(ChatMessage(sender, text, isOutgoing))
        adapter.notifyItemInserted(messageList.size - 1)
        recyclerView.scrollToPosition(messageList.size - 1)
    }

    private fun startNode(nodeId: String) {
        choicesContainer.removeAllViews()

        when (nodeId) {
            "start" -> {
                tvTypingStatus.visibility = View.VISIBLE
                handler.postDelayed({
                    tvTypingStatus.visibility = View.GONE
                    addMessage("ناشناس", "سلام... کسی اونجا هست؟", false)

                    handler.postDelayed({
                        addMessage("ناشناس", "خواهش می‌کنم جواب بده، به کمکت نیاز دارم!", false)
                        showChoices(
                            listOf(
                                StoryChoice("شما کی هستید؟ شماره منو از کجا آوردید؟", "who_are_you"),
                                StoryChoice("اشتباه گرفتید، مزاحم نشید.", "wrong_number")
                            )
                        )
                    }, 1200)
                }, 1000)
            }

            "who_are_you" -> {
                tvTypingStatus.visibility = View.VISIBLE
                handler.postDelayed({
                    tvTypingStatus.visibility = View.GONE
                    addMessage("ناشناس", "اسمم آرشه... من توی زیرزمین یه عمارت متروکه گیر افتادم.", false)

                    handler.postDelayed({
                        addMessage("ناشناس", "صدای پای یکی میاد که داره از پله‌ها میاد پایین... چی‌کار کنم؟!", false)
                        showChoices(
                            listOf(
                                StoryChoice("پشت اون جعبه‌های قدیمی قایم شو!", "hide"),
                                StoryChoice("یه وسیله سنگین بردار و پشت در بایست!", "fight")
                            )
                        )
                    }, 1200)
                }, 1000)
            }

            "wrong_number" -> {
                tvTypingStatus.visibility = View.VISIBLE
                handler.postDelayed({
                    tvTypingStatus.visibility = View.GONE
                    addMessage("ناشناس", "قطع نکن لطفاً! تنها شماره‌ای که تونستم بگیرم همین بود...", false)
                    addMessage("ناشناس", "در قفله و هوا داره تموم میشه!", false)
                    showChoices(
                        listOf(
                            StoryChoice("خیلی خب آروم باش، بگو کجایی؟", "who_are_you")
                        )
                    )
                }, 1000)
            }

            "hide" -> {
                tvTypingStatus.visibility = View.VISIBLE
                handler.postDelayed({
                    tvTypingStatus.visibility = View.GONE
                    addMessage("ناشناس", "قایم شدم... یه نفر با چراغ‌قوه رد شد ولی منو ندید!", false)
                    addMessage("ناشناس", "روی دیوار یه دریچه کوچیک دیدم.", false)
                    showChoices(
                        listOf(
                            StoryChoice("سعی کن بازش کنی و فرار کنی (پایان موقت قسمت اول)", "end")
                        )
                    )
                }, 1500)
            }

            "fight" -> {
                tvTypingStatus.visibility = View.VISIBLE
                handler.postDelayed({
                    tvTypingStatus.visibility = View.GONE
                    addMessage("ناشناس", "یه لوله آهنی برداشتم... در باز شد!", false)
                    addMessage("ناشناس", "ادامه دارد در نسخه بعد...", false)
                    showChoices(
                        listOf(
                            StoryChoice("شروع مجدد داستان", "start")
                        )
                    )
                }, 1500)
            }

            "end" -> {
                tvTypingStatus.visibility = View.VISIBLE
                handler.postDelayed({
                    tvTypingStatus.visibility = View.GONE
                    addMessage("ناشناس", "ممنون که نجاتم دادی! فعلاً در امانم...", false)
                    showChoices(
                        listOf(
                            StoryChoice("شروع دوباره بازی", "start")
                        )
                    )
                }, 1000)
            }
        }
    }

    private fun showChoices(choices: List<StoryChoice>) {
        choicesContainer.removeAllViews()
        for (choice in choices) {
            val btn = Button(this).apply {
                text = choice.text
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#333333"))
                textSize = 14f
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 8, 0, 8)
                layoutParams = params

                setOnClickListener {
                    addMessage("من", choice.text, true)
                    startNode(choice.nextNodeId)
                }
            }
            choicesContainer.addView(btn)
        }
    }
}
