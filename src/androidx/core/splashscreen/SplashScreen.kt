package androidx.core.splashscreen

import android.app.Activity
import android.view.View
import android.view.ViewTreeObserver

/**
 * Minimal stand-in for androidx.core:core-splashscreen, which AOSP doesn't ship.
 * The platform draws the splash screen (API 31+); this only keeps it up while
 * [setKeepOnScreenCondition] returns true, like the library does.
 */
class SplashScreen private constructor(private val activity: Activity) {
    private var keepOnScreen: () -> Boolean = { false }
    private var listener: ViewTreeObserver.OnPreDrawListener? = null

    fun setKeepOnScreenCondition(condition: () -> Boolean) {
        keepOnScreen = condition
        if (listener != null) return
        val content = activity.findViewById<View>(android.R.id.content)
        val l = object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (keepOnScreen()) return false
                content.viewTreeObserver.removeOnPreDrawListener(this)
                listener = null
                return true
            }
        }
        listener = l
        content.viewTreeObserver.addOnPreDrawListener(l)
    }

    companion object {
        fun Activity.installSplashScreen(): SplashScreen = SplashScreen(this)
    }
}
