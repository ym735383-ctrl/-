package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.FormatUtils
import com.example.model.ExpiryState
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.QadrBerry50
import com.example.ui.theme.QadrBerry500
import com.example.ui.theme.QadrDanger50
import com.example.ui.theme.QadrDanger500
import com.example.ui.theme.QadrGreen100
import com.example.ui.theme.QadrGreen400
import com.example.ui.theme.QadrGreen50
import com.example.ui.theme.QadrGreen500
import com.example.ui.theme.QadrGreen700
import com.example.ui.theme.QadrMintGlow
import com.example.ui.theme.QadrSaffron50
import com.example.ui.theme.QadrSaffron400
import com.example.ui.theme.QadrSaffron500
import com.example.ui.theme.QadrSaffron700
import com.example.ui.theme.QadrSuccess50
import com.example.ui.theme.QadrSuccess500
import com.example.ui.theme.QadrSun50
import com.example.ui.theme.QadrSun500
import com.example.ui.theme.QadrTeal400
import com.example.ui.theme.QadrTeal50
import com.example.ui.theme.QadrTeal500
import com.example.ui.theme.QadrTeal700

/**
 * Original QADR AI (قَدْر) brand symbol:
 * A balanced measuring circle & scale beam merged with a fresh botanical leaf/drop.
 */
@Composable
fun QadrBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    showWordmark: Boolean = true
) {
    val primary = MaterialTheme.colorScheme.primary
    val onBg = MaterialTheme.colorScheme.onBackground

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.30f))
                .background(
                    Brush.linearGradient(
                        colors = listOf(QadrGreen400, QadrGreen500, QadrTeal500)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size * 0.68f)) {
                val w = this.size.width
                val h = this.size.height
                val stroke = w * 0.085f

                // Measuring arc / precision ring
                drawArc(
                    color = Color.White,
                    startAngle = 205f,
                    sweepAngle = 290f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )

                // Balanced scale crossbar
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.22f, h * 0.56f),
                    end = Offset(w * 0.78f, h * 0.56f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )

                // Leaf/drop sprout centered above the scale
                val leaf = Path().apply {
                    moveTo(w * 0.5f, h * 0.16f)
                    cubicTo(w * 0.68f, h * 0.30f, w * 0.64f, h * 0.48f, w * 0.5f, h * 0.50f)
                    cubicTo(w * 0.36f, h * 0.48f, w * 0.32f, h * 0.30f, w * 0.5f, h * 0.16f)
                    close()
                }
                drawPath(leaf, color = Color.White)

                // Sunny coral pivot jewel dot
                drawCircle(
                    color = QadrSaffron400,
                    radius = w * 0.095f,
                    center = Offset(w * 0.5f, h * 0.72f)
                )
            }
        }

        if (showWordmark) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "قَدْر",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                    Text(
                        text = "QADR AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = onBg
                    )
                }
            }
        }
    }
}

@Composable
fun categoryIcon(category: String): ImageVector = when (category) {
    "GRAINS" -> Icons.Rounded.Grass
    "DAIRY" -> Icons.Rounded.Egg
    "MEAT", "POULTRY" -> Icons.Rounded.LocalDining
    "FISH" -> Icons.Rounded.SetMeal
    "VEGETABLES" -> Icons.Rounded.Eco
    "FRUITS" -> Icons.Rounded.Spa
    "BAKERY" -> Icons.Rounded.BakeryDining
    "SPICES" -> Icons.Rounded.Spa
    "OILS" -> Icons.Rounded.Opacity
    "BEVERAGES" -> Icons.Rounded.LocalCafe
    "CANNED" -> Icons.Rounded.Inventory2
    "FROZEN" -> Icons.Rounded.AcUnit
    "SWEETS" -> Icons.Rounded.Fastfood
    else -> Icons.Rounded.Inventory2
}

/**
 * Returns a joyful pastel container + lively icon tint pair per food category.
 */
fun categoryColors(category: String): Pair<Color, Color> = when (category) {
    "VEGETABLES" -> QadrSuccess50 to QadrSuccess500
    "FRUITS" -> QadrDanger50 to QadrDanger500
    "DAIRY" -> QadrTeal50 to QadrTeal700
    "MEAT", "POULTRY" -> QadrSaffron50 to QadrSaffron500
    "FISH" -> QadrTeal50 to QadrTeal500
    "GRAINS", "BAKERY" -> QadrSun50 to QadrSaffron700
    "OILS" -> QadrSun50 to QadrSun500
    "FROZEN" -> QadrTeal50 to QadrTeal500
    "SPICES", "SWEETS" -> QadrBerry50 to QadrBerry500
    "BEVERAGES" -> QadrGreen50 to QadrGreen700
    else -> QadrGreen100 to QadrGreen700
}

@Composable
fun CategoryAccentBadge(
    category: String,
    size: Dp = 38.dp
) {
    val (bg, fg) = categoryColors(category)
    Surface(
        color = bg,
        shape = CircleShape,
        modifier = Modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = categoryIcon(category),
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

@Composable
fun ExpiryStatusPill(
    daysLeft: Int?,
    state: ExpiryState,
    suggested: Boolean = false
) {
    val prefs = LocalDisplayPrefs.current
    val strings = LocalStrings.current

    val (bg, fg, icon) = when (state) {
        ExpiryState.EXPIRED -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error,
            Icons.Rounded.ErrorOutline
        )
        ExpiryState.EXPIRES_TODAY -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error,
            Icons.Rounded.WarningAmber
        )
        ExpiryState.USE_SOON -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            Icons.Rounded.Schedule
        )
        ExpiryState.FRESH -> Triple(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.Rounded.CheckCircle
        )
    }

    val text = FormatUtils.expiryLabel(daysLeft, state, prefs.isArabic, prefs.numeralStyle)
    val fullText = if (suggested && daysLeft != null) "$text • ${strings.suggestedBadge}" else text

    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = Modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = fullText,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AnimatedQuantityRing(
    current: Double,
    initial: Double,
    size: Dp = 56.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val targetFraction = if (initial > 0.0) (current / initial).toFloat().coerceIn(0f, 1f) else 1f
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 250),
        label = "qtyRing"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val prefs = LocalDisplayPrefs.current

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = size.toPx() * 0.12f
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animatedFraction,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Text(
            text = FormatUtils.formatNumber(current, prefs.numeralStyle),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun OfflineStatusBanner(isOnline: Boolean) {
    val strings = LocalStrings.current
    if (!isOnline) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.offlineBanner,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun QadrEmptyStateCard(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    imageRes: Int = R.drawable.img_qadr_empty_pantry
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAction,
                modifier = Modifier.height(48.dp)
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun SkeletonListPlaceholder(count: Int = 4) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "skeletonAlpha"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(count) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)
            ) {}
        }
    }
}

@Composable
fun QadrHeroGradientCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            QadrGreen500,
                            QadrGreen400,
                            QadrMintGlow,
                            QadrTeal400
                        )
                    )
                )
                .drawBehind {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = size.height * 0.72f,
                        center = Offset(size.width * 0.92f, size.height * 0.15f)
                    )
                    drawCircle(
                        color = QadrSaffron400.copy(alpha = 0.22f),
                        radius = size.height * 0.45f,
                        center = Offset(size.width * 0.08f, size.height * 0.92f)
                    )
                }
                .padding(20.dp)
        ) {
            content()
        }
    }
}

@Composable
fun DemoModeBadge() {
    val strings = LocalStrings.current
    Surface(
        color = QadrSaffron500.copy(alpha = 0.18f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = strings.demoModeBadge,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SavedBadge(text: String) {
    Surface(
        color = QadrSuccess50,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Eco,
                contentDescription = null,
                tint = QadrSuccess500,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = QadrGreen700,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
