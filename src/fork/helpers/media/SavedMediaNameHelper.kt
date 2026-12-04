package desu.inugram.helpers.media

import desu.inugram.InuConfig
import org.telegram.messenger.FileLoader
import org.telegram.messenger.MessageObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SavedMediaNameHelper {
    @JvmStatic
    fun name(message: MessageObject?, path: String?, original: String?, video: Boolean): String? {
        val filename = OriginalFileNameHelper.forMessage(message) ?: original
        if (!InuConfig.SAVE_FILENAME_DATE.value) return filename
        val date = message?.messageOwner?.date ?: return filename
        if (date <= 0) return filename
        val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date(date * 1000L))
        if (filename.isNullOrEmpty()) {
            val ext = path?.let { FileLoader.getFileExtension(File(it)) }?.takeIf { it.isNotEmpty() } ?: if (video) "mp4" else "jpg"
            return "${if (video) "VID" else "IMG"}_$stamp.$ext"
        }
        val dot = filename.lastIndexOf('.')
        return if (dot > 0) "${filename.substring(0, dot)}_$stamp${filename.substring(dot)}" else "${filename}_$stamp"
    }
}
