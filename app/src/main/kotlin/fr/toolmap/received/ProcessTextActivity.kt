package fr.toolmap.received

import android.app.Activity
import android.content.Intent
import android.os.BadParcelableException
import android.os.Bundle
import fr.toolmap.MainActivity
import fr.toolmap.core.problem.catchExpected

/**
 * « Voir dans ToolMap » in the menu of a selected text (`ACTION_PROCESS_TEXT`, P41.10.4): no screen of its own, it hands
 * the text to [MainActivity] and closes. The app that asked gets no result: its text stays as it was.
 */
class ProcessTextActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text =
            catchExpected("intent.position", BadParcelableException::class, ClassCastException::class) {
                intent?.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            }.getOrNull()
        if (!text.isNullOrBlank()) {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .setAction(MainActivity.ACTION_RECEIVED_TEXT)
                    .putExtra(Intent.EXTRA_TEXT, text)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
        finish()
    }
}
