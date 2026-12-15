package desu.inugram.ui.appicons

// entiny: ported from exteraless (app.exteraless.appicons), GPL-3.0

import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.FileLog
import org.telegram.messenger.LocaleController
import org.telegram.messenger.MessagesController
import org.telegram.messenger.R
import org.telegram.messenger.UserConfig
import org.telegram.messenger.Utilities
import org.telegram.ui.LauncherIconController
import org.telegram.ui.LauncherIconController.LauncherIcon

object AppIcons {
    private val descriptions = mapOf(LauncherIcon.DEFAULT to R.string.InuAppIconDescDefault)
    private val authors = emptyMap<LauncherIcon, String>()

    @Volatile
    private var pending: LauncherIcon? = null
    val isApplying: Boolean get() = pending != null
    private val listeners = LinkedHashSet<() -> Unit>()

    fun addChangeListener(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun removeChangeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    fun title(icon: LauncherIcon): CharSequence = LocaleController.getString(icon.title)

    fun description(icon: LauncherIcon): CharSequence? {
        val text = LocaleController.getString(descriptions[icon] ?: return null)
        val author = authors[icon] ?: return text
        return text + " · " + LocaleController.formatString(R.string.InuAppIconBy, author)
    }

    fun available(account: Int): List<LauncherIcon> {
        val icons = ArrayList(LauncherIcon.values().asList())
        if (MessagesController.getInstance(account).premiumFeaturesBlocked()) {
            icons.removeAll { it.premium }
        }
        return icons
    }

    fun locked(icon: LauncherIcon): Boolean = icon.premium && !UserConfig.hasPremiumOnAccounts()

    fun current(): LauncherIcon {
        pending?.let { return it }
        return LauncherIcon.values().firstOrNull { LauncherIconController.isEnabled(it) } ?: LauncherIcon.DEFAULT
    }

    fun apply(icon: LauncherIcon, onComplete: (Boolean) -> Unit) {
        if (isApplying) return
        pending = icon
        Utilities.globalQueue.postRunnable {
            val applied = try {
                LauncherIconController.setIcon(icon)
                LauncherIconController.isEnabled(icon)
            } catch (e: RuntimeException) {
                FileLog.e(e)
                false
            }
            AndroidUtilities.runOnUIThread {
                pending = null
                listeners.toList().forEach { it() }
                onComplete(applied)
            }
        }
    }
}
