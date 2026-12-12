package ir.kontrolyar.chatstory

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ir.kontrolyar.chatstory.R
import ir.kontrolyar.chatstory.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var chatAdapter: ChatAdapter
    private val messageList = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvHeaderTitle.text = "ناشناس"
        binding.tvHeaderStatus.text = "آنلاین"

        chatAdapter = ChatAdapter(messageList)
        binding.rvMessages.layoutManager = LinearLayoutManager(this)
        binding.rvMessages.adapter = chatAdapter

        binding.btnSend.setOnClickListener {
            val text = binding.editTextMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                addUserMessage(text)
                binding.editTextMessage.setText("")
            }
        }

        startStory()
    }

    private fun startStory() {
        addIncomingMessage("سلام... کسی اونجا هست؟ من گیر افتادم.")
        showChoices("تو کی هستی؟", "کجا گیر افتادی؟")
    }

    private fun addIncomingMessage(text: String) {
        val message = ChatMessage(
            id = System.currentTimeMillis().toString(),
            senderName = "ناشناس",
            messageText = text,
            timestamp = "هم‌اکنون",
            isUser = false,
            avatarResId = R.drawable.ic_avatar
        )
        messageList.add(message)
        chatAdapter.notifyItemInserted(messageList.size - 1)
        binding.rvMessages.scrollToPosition(messageList.size - 1)
    }

    private fun addUserMessage(text: String) {
        val message = ChatMessage(
            id = System.currentTimeMillis().toString(),
            senderName = "من",
            messageText = text,
            timestamp = "هم‌اکنون",
            isUser = true,
            avatarResId = 0
        )
        messageList.add(message)
        chatAdapter.notifyItemInserted(messageList.size - 1)
        binding.rvMessages.scrollToPosition(messageList.size - 1)
    }

    private fun showChoices(choice1: String, choice2: String) {
        binding.choicesContainer.removeAllViews()
        binding.choicesContainer.visibility = View.VISIBLE

        val btn1 = Button(this).apply {
            text = choice1
            setBackgroundResource(R.drawable.bg_choice_button)
            setTextColor(getColor(android.R.color.white))
            setOnClickListener {
                binding.choicesContainer.visibility = View.GONE
                addUserMessage(choice1)
                binding.root.postDelayed({
                    addIncomingMessage("وقت نداریم توضیح بدم، فقط کمکم کن از این در خارج شم!")
                }, 1000)
            }
        }

        val btn2 = Button(this).apply {
            text = choice2
            setBackgroundResource(R.drawable.bg_choice_button)
            setTextColor(getColor(android.R.color.white))
            setOnClickListener {
                binding.choicesContainer.visibility = View.GONE
                addUserMessage(choice2)
                binding.root.postDelayed({
                    addIncomingMessage("توی زیرزمین یه ساختمون متروکه... صداهایی دارم می‌شنوم!")
                }, 1000)
            }
        }

        binding.choicesContainer.addView(btn1)
        binding.choicesContainer.addView(btn2)
    }
}
