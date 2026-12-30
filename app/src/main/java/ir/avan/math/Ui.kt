package ir.avan.math

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import kotlinx.coroutines.launch
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * کارت گردگوشه‌ی برنامه با «عمق سه‌بعدی»: سایه‌ی نرم در همه‌ی تم‌ها، و تیلت خفیف همراه با حرکت انگشت.
 * elevation عدد 1 (کم‌عمق) تا 3 (برجسته) است؛ پیش‌فرض 2.
 */
@Composable
fun AvanCard(
    modifier: Modifier = Modifier,
    color: Color? = null,
    elevation: Int = 2,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalAvanColors.current
    val shape = RoundedCornerShape(22.dp)
    val elev = when (elevation.coerceIn(1, 3)) {
        1 -> 3.dp
        2 -> 6.dp
        else -> 10.dp
    }
    val phase = rememberSheenPhase()
    val base = color ?: c.surface
    Column(
        modifier
            .depthLayer(elev, shape)
            .background(Brush.verticalGradient(listOf(base.lighten(if (c.isDark) 0.06f else 0.0f), base, base.copy(alpha = 0.94f).compositeOver(c.surfaceAlt))), shape)
            .glassWash(shape, phase, if (c.isDark) Color.White.copy(alpha = 0.22f) else Color.White)
            // قاب چوبی با لبه‌ی طلایی، مثل تابلوهای جنگل
            .border(2.5.dp, Brush.verticalGradient(listOf(Forest.woodLight, Forest.woodDark)), shape),
        content = content,
    )
}

/** نوار عنوان چوبی بالای صفحه‌ها با دکمه‌ی بازگشت. */
@Composable
fun BackHeader(title: String, onBack: (() -> Unit)? = null, trailing: @Composable RowScope.() -> Unit = {}) {
    WoodenTitleBar(title = title, onBack = onBack, trailing = trailing)
}

/** دکمه‌ی اصلی بزرگ با گرادیان شاد، سایه‌ی عمق و افکت فشردن (کمی پایین می‌رود). */
@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, color: Color? = null, enabled: Boolean = true, onClick: () -> Unit) {
    val c = LocalAvanColors.current
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(18.dp)
    val base = color ?: c.primary
    val brush = vividBrush(base, enabled)
    val phase = rememberSheenPhase()
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .height(54.dp)
            .press3D(interaction, elevation = 8.dp, pressedElevation = 1.dp, shape = shape)
            .background(brush, shape)
            .glassWash(shape, phase)
            .then(Modifier.border(2.5.dp, Brush.verticalGradient(listOf(Forest.gold, Forest.woodDark)), shape)),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = c.onPrimary,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = c.onPrimary.copy(alpha = 0.75f),
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
    ) {
        Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val c = LocalAvanColors.current
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(18.dp)
    val scale = rememberPressScale(interaction)
    val phase = rememberSheenPhase()
    val face = if (c.isDark) c.surfaceAlt.lighten(0.08f) else c.surface
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .height(54.dp)
            .press3D(interaction, elevation = 5.dp, pressedElevation = 1.dp, shape = shape)
            .background(vividBrush(face, enabled), shape)
            .glassWash(shape, phase)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = shape,
        border = androidx.compose.foundation.BorderStroke(2.5.dp, Forest.wood.copy(alpha = 0.8f)),
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.ink)
    }
}

/** ردیف ستاره‌ها: پر (طلایی) یا خالی. */
@Composable
fun StarsRow(stars: Int, size: Dp = 22.dp, max: Int = 3, modifier: Modifier = Modifier) {
    val c = LocalAvanColors.current
    Row(
        modifier.semantics { contentDescription = "$stars ستاره از $max ستاره" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 1..max) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = if (i <= stars) c.gold else c.fadedStar,
                modifier = Modifier.size(size).padding(1.dp),
            )
        }
    }
}

/** انتخاب آواتار؛ برای پروفایل‌ها و ویرایش نام. */
@Composable
fun AvatarPicker(selected: String, onSelect: (String) -> Unit) {
    val c = LocalAvanColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AVATARS.chunked(6).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                rowItems.forEach { a ->
                    val isSel = a == selected
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (isSel) c.soft else c.surfaceAlt)
                            .border(2.dp, if (isSel) Forest.gold else Color.Transparent, CircleShape)
                            .semantics {
                                contentDescription = "شکلک $a"
                                role = Role.RadioButton
                                this.selected = isSel
                            }
                            .clickable { onSelect(a) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(a, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}

/** پنجره‌ی ساخت/ویرایش پروفایل کودک: نام و آواتار. */
@Composable
fun ProfileDialog(
    title: String,
    initialName: String,
    initialAvatar: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    val c = LocalAvanColors.current
    var name by remember { mutableStateOf(initialName) }
    var avatar by remember { mutableStateOf(initialAvatar) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = { Text(title, color = c.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 20) name = it },
                    singleLine = true,
                    label = { Text("نام کودک") },
                    placeholder = { Text("مثلاً سارا") },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Text("شکلک دلخواه را انتخاب کن", color = c.muted, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                AvatarPicker(selected = avatar) { avatar = it }
                Spacer(Modifier.height(4.dp))
                Text("اگر نام را خالی بگذاری، «${ProgressRules.DEFAULT_NAME}» صدایش می‌زنم.", color = c.muted, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.trim(), avatar) }) {
                Text(confirmLabel, fontWeight = FontWeight.Bold, color = c.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("بی‌خیال", color = c.muted) }
        },
    )
}

/** نوار پیشرفت جنگلی با شیار چوبی و پرشدگی درخشان. */
@Composable
fun SimpleProgress(progress: Float, color: Color, modifier: Modifier = Modifier) {
    ForestProgress(progress = progress, color = color, modifier = modifier)
}

/** دکمه/ردیف ویژگی‌ها در خانه: شکلک + عنوان + زیرنویس. */
@Composable
fun FeatureRow(
    emoji: String,
    title: String,
    subtitle: String,
    accent: Color,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val c = LocalAvanColors.current
    val shape = RoundedCornerShape(20.dp)
    val interaction = remember { MutableInteractionSource() }
    val scale = rememberPressScale(interaction)
    Column(
        modifier
            .fillMaxWidth()
            .press3D(interaction, elevation = 6.dp, pressedElevation = 1.dp, shape = shape, parallax = 0.8f)
            .semantics {
                contentDescription = "$title. $subtitle"
                role = Role.Button
            }
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .background(
                Brush.verticalGradient(listOf(c.surface.lighten(0.04f), c.surface, c.surfaceAlt.copy(alpha = 0.55f))),
                shape,
            )
            .border(2.dp, Brush.verticalGradient(listOf(Forest.woodLight, Forest.woodDark)), shape)
            .graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(46.dp).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(accent.lighten(0.25f), accent.copy(alpha = if (enabled) 0.55f else 0.25f))))
                    .border(1.5.dp, Forest.gold.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, fontSize = 24.sp)
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = if (enabled) c.ink else c.muted)
                Text(subtitle, fontSize = 13.sp, color = c.muted, textAlign = TextAlign.Start)
            }
            Text(if (enabled) "‹" else "🔒", fontSize = 20.sp, color = c.muted)
        }
    }
}
