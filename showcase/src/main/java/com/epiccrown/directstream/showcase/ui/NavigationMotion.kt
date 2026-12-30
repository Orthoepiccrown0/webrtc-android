package com.epiccrown.directstream.showcase.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay

private const val DurationMillis = 280
private const val BackgroundAlpha = 0.65f
private const val InsetScale = 0.955f

private object FadeOnly : NavMetadataKey<Boolean>

// The remote WebRTC SurfaceView cannot follow a Compose layer's rounded clip or scale.
internal val liveCallMotion = metadata {
    put(FadeOnly, true)
    put(NavDisplay.PredictivePopTransitionKey) { screenTransition(back = true) }
}

// Keep the inset effect on ordinary navigation. NavDisplay supplies its own predictive back scale.
internal fun AnimatedContentTransitionScope<out Scene<*>>.screenTransition(
    back: Boolean,
): ContentTransform {
    val spec = tween<Float>(DurationMillis)
    var enter = fadeIn(spec, initialAlpha = if (back) BackgroundAlpha else 0f)
    var exit = fadeOut(spec, targetAlpha = if (back) 0f else BackgroundAlpha)
    if (targetState.metadata[FadeOnly] != true) enter += scaleIn(spec, initialScale = InsetScale)
    if (initialState.metadata[FadeOnly] != true) exit += scaleOut(spec, targetScale = InsetScale)
    return enter togetherWith exit
}

internal val screenMotionDecorator =
    NavEntryDecorator<NavKey> { entry ->
        if (entry.metadata[FadeOnly] == true) {
            entry.Content()
        } else {
            val rounding =
                LocalNavAnimatedContentScope.current.transition.animateFloat(
                    transitionSpec = { tween(DurationMillis) },
                    label = "Screen corner radius",
                ) { state ->
                    if (state == EnterExitState.Visible) 0f else 1f
                }
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    val progress = rounding.value
                    clip = progress > 0f
                    if (clip) {
                        val radius = minOf(size.minDimension * 0.1f, 40.dp.toPx())
                        shape = RoundedCornerShape(radius * progress)
                    }
                },
            ) {
                entry.Content()
            }
        }
    }
