import android.content.Context
import android.graphics.PixelFormat
import android.service.voice.VoiceInteractionSession
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import com.example.voiceapp.speech.SpeechManager
import com.example.voiceapp.speech.SpeechResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

class AssistantSession @Inject constructor(
    private val context: Context,
    private val speechManager: SpeechManager
) : VoiceInteractionSession(context) {

    private var overlayView: ComposeView? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val windowManager by lazy {
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onCreate() {
        super.onCreate()
    }

    override fun onHandleAssist(state: AssistState) {
        super.onHandleAssist(state)
        showOverlay()
        speechManager.startListening()

        scope.launch {
            speechManager.transcript.collect { result ->
                when (result) {
                    is SpeechResult.Final -> {
                        val text = result.text
                        hideOverlay()
                        // → result.text to AI next
                    }
                    is SpeechResult.Error -> hideOverlay()
                    else -> Unit
                }
            }
        }
    }


    private fun showOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            300,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.BOTTOM }
        overlayView?.let { windowManager.addView(it, params) }
    }

    private fun hideOverlay() {
        overlayView?.let { runCatching { windowManager.removeView(it) } }
    }

    override fun onDestroy() {
        scope.cancel()
        speechManager.release()
        hideOverlay()
        overlayView = null
        super.onDestroy()
    }
}