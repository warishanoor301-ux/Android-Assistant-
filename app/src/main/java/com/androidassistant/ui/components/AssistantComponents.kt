package com.androidassistant.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.androidassistant.R
import com.androidassistant.ui.theme.Accent
import com.androidassistant.ui.theme.Aqua
import com.androidassistant.ui.theme.Muted
import com.androidassistant.ui.theme.Outline
import com.androidassistant.ui.theme.Surface

@Composable
fun AssistantOrb(modifier: Modifier = Modifier, active: Boolean = false) {
    val scale = if (active) {
        val transition = rememberInfiniteTransition(label = "listening orb")
        transition.animateFloat(0.97f, 1.04f, infiniteRepeatable(tween(950), RepeatMode.Reverse), label = "pulse").value
    } else {
        animateFloatAsState(1f, label = "orb state").value
    }
    Image(painter = painterResource(R.drawable.assistant_orb), contentDescription = null, modifier = modifier.scale(scale).clearAndSetSemantics {})
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = modifier, shape = RoundedCornerShape(24.dp), color = Surface.copy(alpha = .93f), border = BorderStroke(1.dp, Outline.copy(alpha = .7f))) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}
@Composable
fun PrimaryAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, modifier = modifier.heightIn(min = 52.dp), shape = CircleShape) { Text(label, fontWeight = FontWeight.SemiBold) }
}
@Composable
fun StatusChip(label: String) {
    Row(Modifier.clip(CircleShape).background(Color(0xFF113731)).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(Accent)); Spacer(Modifier.width(7.dp))
        Text(label, color = Color(0xFFB5FFF0), style = MaterialTheme.typography.labelMedium)
    }
}
@Composable fun SectionLabel(label: String) { Text(label, color = Muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold) }

@Composable
fun BottomPill(selected: String, onHome: () -> Unit, onChat: () -> Unit, onHistory: () -> Unit, onProfile: () -> Unit) {
    val entries = listOf(Triple("Home", Icons.Default.Home, onHome), Triple("History", Icons.Default.History, onHistory), Triple("Chat", Icons.Default.ChatBubbleOutline, onChat), Triple("Profile", Icons.Default.PersonOutline, onProfile))
    Surface(shape = RoundedCornerShape(32.dp), color = Color(0xFF10282C), border = BorderStroke(1.dp, Outline)) {
        Row(Modifier.fillMaxWidth().padding(5.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            entries.forEach { (label, icon, action) -> NavItem(label, icon, selected == label, action, Modifier.weight(1f)) }
        }
    }
}
@Composable
private fun NavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(25.dp)).background(if (selected) Color(0xFF1A514A) else Color.Transparent)
        .semantics { this.selected = selected }.clickable(role = Role.Tab, onClick = onClick).heightIn(min = 54.dp).padding(horizontal = 2.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = if (selected) Accent else Muted)
        Spacer(Modifier.height(2.dp)); Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) Color(0xFFB5FFF0) else Muted, maxLines = 1)
    }
}
val HeroBrush: Brush = Brush.linearGradient(listOf(Color(0xFF102E31), Color(0xFF0A2027), Color(0xFF112A2A)))
val AccentBrush: Brush = Brush.linearGradient(listOf(Accent, Aqua))
