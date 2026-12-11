package com.tungsten.fcl.kcl

import android.animation.ValueAnimator
import android.view.View
import android.view.animation.PathInterpolator
import com.tungsten.fcllibrary.component.theme.ThemeEngine

object KclMotion {
    val settle = PathInterpolator(0.21f, 0.94f, 0.32f, 1f)
    val exit = PathInterpolator(0.4f, 0f, 0.7f, 0.4f)
    fun enabled(): Boolean = ValueAnimator.areAnimatorsEnabled() &&
        ThemeEngine.getInstance().getTheme().animationSpeed > 0

    fun duration(base: Long): Long {
        val speed = ThemeEngine.getInstance().getTheme().animationSpeed
        return (base + (speed - 3L) * 13L).coerceIn(base - 45L, base + 110L)
    }

    fun dp(view: View, size: Float): Float = size * view.resources.displayMetrics.density

    fun revealPage(view: View, direction: Int) {
        view.animate().cancel()
        view.translationY = 0f
        view.alpha = 1f
        if (!enabled()) return
        view.alpha = 0.66f
        view.translationY = dp(view, direction * 9f)
        view.animate().alpha(1f).translationY(0f).setStartDelay(0)
            .setDuration(duration(240)).setInterpolator(settle).start()
    }
}
