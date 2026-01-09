package com.firstapp.emptracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.firstapp.emptracker.ui.theme.TranslucentBrandAccent
import com.firstapp.emptracker.ui.theme.TranslucentBrandLight

@Composable
fun GlassmorphicSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(TranslucentBrandLight)
            .border(
                width = 1.dp,
                color = TranslucentBrandAccent,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        content()
    }
}
