package app.flameproject.weather.ui.export

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.flameproject.weather.ui.theme.BlobShape
import app.flameproject.weather.ui.theme.WeatherTheme
import app.flameproject.weather.ui.theme.blobPath

data class CardSnapshot(
    @DrawableRes val conditionIconRes: Int,
    val placeName: String,
    val placeMeta: String,
    val coordsText: String,
    val tempText: String,
    val unitText: String,
    val conditionText: String,
    val updatedText: String,
    val humidityLabel: String,
    val humidityText: String,
    val windLabel: String,
    val windText: String,
    val pressureLabel: String,
    val pressureText: String,
    val scanHint: String,
    val copyright: String,
    val feelsText: String = "",
    val hiLoText: String = ""
)

/**
 * 4:5 share card in the expressive language: blob fields, straddling badge, pill rows.
 */
@Composable
fun ShareCard(
    snapshot: CardSnapshot,
    mosaic: ImageBitmap?,
    modifier: Modifier = Modifier
) {
    val colors = WeatherTheme.colors
    val scheme = MaterialTheme.colorScheme
    val qr = remember { CardExporter.buildQr().asImageBitmap() }
    val heroShape = RoundedCornerShape(topStart = 44.dp, topEnd = 44.dp, bottomStart = 0.dp, bottomEnd = 0.dp)

    Box(
        modifier = modifier
            .width(360.dp)
            .height(450.dp)
            .clip(WeatherTheme.shapes.Hero)
            .background(colors.bgBase)
            .border(1.dp, colors.borderBase, WeatherTheme.shapes.Hero)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(232.dp)
                    .clip(heroShape)
                    .background(scheme.primary)
            ) {
                if (mosaic != null) {
                    Image(
                        bitmap = mosaic,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.Low,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.5f)
                            .blur(2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to scheme.primary.copy(alpha = 0.18f),
                                0.55f to scheme.primary.copy(alpha = 0.52f),
                                1f to scheme.primary.copy(alpha = 0.90f)
                            )
                        )
                )
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    drawPath(
                        path = blobPath(
                            centerX = size.width * 0.96f,
                            centerY = -size.height * 0.18f,
                            radius = 170.dp.toPx(),
                            lobes = 9,
                            amplitude = 0.14f,
                            phase = 0.9f
                        ),
                        color = scheme.tertiaryContainer.copy(alpha = 0.5f)
                    )
                    drawPath(
                        path = blobPath(
                            centerX = size.width * 0.02f,
                            centerY = size.height * 1.08f,
                            radius = 120.dp.toPx(),
                            lobes = 7,
                            amplitude = 0.16f,
                            phase = 2.1f
                        ),
                        color = scheme.primaryContainer.copy(alpha = 0.35f)
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Flame Weather",
                            style = WeatherTheme.typography.labelLarge,
                            color = scheme.onPrimary
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .clip(WeatherTheme.shapes.Pill)
                                .background(scheme.onPrimary.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = snapshot.coordsText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = scheme.onPrimary,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = snapshot.placeName,
                        style = WeatherTheme.typography.headlineLarge,
                        color = scheme.onPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = snapshot.placeMeta,
                        style = WeatherTheme.typography.bodySmall,
                        color = scheme.onPrimary.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoPill(iconRes = snapshot.conditionIconRes, text = snapshot.conditionText)
                        if (snapshot.feelsText.isNotBlank()) {
                            InfoPill(text = snapshot.feelsText)
                        }
                        if (snapshot.hiLoText.isNotBlank()) {
                            InfoPill(text = snapshot.hiLoText)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = snapshot.tempText,
                            style = WeatherTheme.typography.displayLarge.copy(fontSize = 68.sp, lineHeight = 84.sp),
                            color = scheme.onPrimary
                        )
                        Text(
                            text = snapshot.unitText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimary.copy(alpha = 0.8f),
                            modifier = Modifier.padding(start = 3.dp, bottom = 12.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(colors.bgBase)
                    .padding(start = 16.dp, top = 14.dp, end = 20.dp, bottom = 20.dp)
            ) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .clip(WeatherTheme.shapes.Pill)
                                .background(colors.cardBg)
                                .border(1.dp, colors.borderBase, WeatherTheme.shapes.Pill)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = snapshot.updatedText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricTile(
                            icon = Icons.Default.WaterDrop,
                            label = snapshot.humidityLabel,
                            value = snapshot.humidityText,
                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 28.dp, bottomEnd = 28.dp, bottomStart = 28.dp),
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            icon = Icons.Default.Air,
                            label = snapshot.windLabel,
                            value = snapshot.windText,
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 8.dp, bottomEnd = 28.dp, bottomStart = 28.dp),
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            icon = Icons.Default.Compress,
                            label = snapshot.pressureLabel,
                            value = snapshot.pressureText,
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomEnd = 8.dp, bottomStart = 28.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = snapshot.scanHint,
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = "flpr.dev/wt",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = snapshot.copyright,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFFAFAFF))
                                .border(1.dp, colors.borderBase, RoundedCornerShape(20.dp))
                                .padding(8.dp)
                        ) {
                            Image(
                                bitmap = qr,
                                contentDescription = null,
                                filterQuality = FilterQuality.None,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 198.dp, end = 20.dp)
                .size(68.dp)
                .clip(BlobShape(lobes = 7, amplitude = 0.14f, phase = 0.7f))
                .background(scheme.tertiary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(snapshot.conditionIconRes),
                contentDescription = null,
                tint = scheme.onTertiary,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
private fun InfoPill(text: String, iconRes: Int? = null) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .clip(WeatherTheme.shapes.Pill)
            .background(scheme.onPrimary.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = scheme.onPrimary,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val colors = WeatherTheme.colors
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.cardBg)
            .border(1.dp, colors.borderBase, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(colors.accentPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.accentPrimary,
                    modifier = Modifier.size(12.dp)
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
