package com.meshchat.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.meshchat.MainActivity

data class MeshWidgetState(
    val onlineCount: Int = 0,
    val lastMessagePreview: String = "No messages yet",
    val isActive: Boolean = false
)

class MeshStatusWidget : GlanceAppWidget() {

    // A simple in-memory state for demonstration. 
    // In a real app, this should be read from DataStore/Room or passed from WorkManager via GlanceStateDefinition.
    companion object {
        var currentState = MeshWidgetState()
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            MeshStatusWidgetContent(state = currentState)
        }
    }
}

@Composable
fun MeshStatusWidgetContent(state: MeshWidgetState) {
    val surface = ColorProvider(Color(0xFF1C2021))
    val ink = ColorProvider(Color(0xFFE6E8E3))
    val muted = ColorProvider(Color(0xFFB6BDB6))
    val signal = ColorProvider(Color(0xFF6FD7A3))
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(surface)
            .cornerRadius(24.dp)
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = GlanceModifier.fillMaxWidth()) {
            Text("MeshChat", style = TextStyle(color = muted, fontSize = 13.sp, fontWeight = FontWeight.Medium))
            Spacer(GlanceModifier.defaultWeight())
            Text(
                if (state.isActive) "● on mesh" else "○ searching",
                style = TextStyle(color = if (state.isActive) signal else muted, fontSize = 12.sp),
            )
        }
        Spacer(GlanceModifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                state.onlineCount.toString(),
                style = TextStyle(color = ink, fontSize = 34.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(GlanceModifier.width(6.dp))
            Text(
                if (state.onlineCount == 1) "node nearby" else "nodes nearby",
                style = TextStyle(color = muted, fontSize = 13.sp),
                modifier = GlanceModifier.padding(bottom = 6.dp),
            )
        }
        Spacer(GlanceModifier.defaultWeight())
        Text(state.lastMessagePreview, maxLines = 2, style = TextStyle(color = ink, fontSize = 14.sp))
    }
}
