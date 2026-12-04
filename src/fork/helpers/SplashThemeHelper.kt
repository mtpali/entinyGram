package desu.inugram.helpers

import android.os.Build
import desu.inugram.ui.appicons.AppIcons
import org.telegram.messenger.R
import org.telegram.ui.LaunchActivity
import org.telegram.ui.LauncherIconController.LauncherIcon

object SplashThemeHelper {
    @JvmStatic
    fun apply(activity: LaunchActivity?) {
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val theme = iconTheme(AppIcons.current())
        try {
            activity.splashScreen.setSplashScreenTheme(theme)
        } catch (_: Throwable) {
        }
    }

    private fun iconTheme(icon: LauncherIcon): Int = when (icon) {
        LauncherIcon.DEFAULT -> R.style.Theme_TMessages_Start
        LauncherIcon.STOCK -> R.style.InuSplashStock
        LauncherIcon.PREMIUM -> R.style.InuSplashPremium
        LauncherIcon.TURBO -> R.style.InuSplashTurbo
        LauncherIcon.NOX -> R.style.InuSplashNox
    }
}
