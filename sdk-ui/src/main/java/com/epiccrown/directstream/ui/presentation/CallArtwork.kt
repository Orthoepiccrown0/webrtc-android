package com.epiccrown.directstream.ui.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.epiccrown.directstream.ui.R

@Composable
internal fun CallEmblem(
    audio: Boolean,
    tint: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Box(
        Modifier.size(124.dp).background(tint.copy(alpha = .08f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(100.dp).background(tint.copy(alpha = .14f), CircleShape))
        Box(
            Modifier.size(76.dp).background(tint, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(if (audio) R.drawable.ds_voice else R.drawable.ds_ic_videocam),
                contentDescription = null,
                modifier = Modifier.size(38.dp),
                tint = contentColor,
            )
        }
    }
}

@Composable
internal fun CallBackdrop(label: String, audio: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(listOf(Color(0xFF343434), Color(0xFF0E0E0E))),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CallEmblem(audio, tint = Color.White, contentColor = Color(0xFF181818))
            Text(
                label,
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}
