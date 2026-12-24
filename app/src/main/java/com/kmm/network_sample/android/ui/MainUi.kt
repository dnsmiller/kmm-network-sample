package com.kmm.network_sample.android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kmm.network_sample.android.R
import com.kmm.network_sample.android.theme.AppTheme
import com.kmm.network_sample.android.theme.Ink
import com.kmm.network_sample.android.widgets.IllustratedLayout
import com.kmm.network_sample.main.ui.MainComponent

private val ringRadii = floatArrayOf(0.36f, 0.46f, 0.56f)
private const val DOT_COLUMNS = 5
private const val DOT_ROWS = 3
private const val POKEBALL_WIDTH_FRACTION = 0.57f

@Composable
fun MainUi(component: MainComponent) {
    MainContent(component::onKtorClick, component::onKtorfitClick)
}

@Composable
private fun MainContent(
    onKtor: () -> Unit,
    onKtorfit: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        IllustratedLayout(
            illustration = { Hero() },
            modifier = Modifier.padding(padding)
        ) {
            Text(
                text = stringResource(R.string.choose_client),
                modifier = Modifier.padding(bottom = 16.dp),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            ClientCard(
                title = R.string.ktor,
                description = R.string.ktor_description,
                icon = R.drawable.ic_code,
                background = colors.primaryContainer,
                tint = colors.onPrimaryContainer,
                onClick = onKtor
            )
            Spacer(Modifier.height(12.dp))
            ClientCard(
                title = R.string.ktorfit,
                description = R.string.ktorfit_description,
                icon = R.drawable.ic_layers,
                background = colors.secondaryContainer,
                tint = colors.onSecondaryContainer,
                onClick = onKtorfit
            )
        }
    }
}

@Composable
private fun Hero() {
    val largeText = LocalDensity.current.fontScale > 1.1f
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = colorResource(R.color.sunshine),
        contentColor = Ink
    ) {
        Box(Modifier.fillMaxWidth().heightIn(min = 286.dp)) {
            Canvas(Modifier.matchParentSize()) {
                val pivot = Offset(
                    x = size.width * .8f,
                    y = size.height * .78f
                )
                for (radius in ringRadii) {
                    drawCircle(
                        color = Color.White.copy(alpha = .43f),
                        radius = size.width * radius,
                        center = pivot,
                        style = Stroke(2.dp.toPx())
                    )
                }
                val inset = 26.dp.toPx()
                val spacing = 10.dp.toPx()

                repeat(DOT_COLUMNS) { x ->
                    repeat(DOT_ROWS) { y ->
                        val center = Offset(
                            x = inset + spacing * x,
                            y = size.height - inset - spacing * y
                        )
                        drawCircle(
                            color = Ink.copy(alpha = .4f),
                            radius = 1.6.dp.toPx(),
                            center = center
                        )
                    }
                }
            }
            Image(
                painterResource(
                    id = R.drawable.pokeball
                ),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxWidth(POKEBALL_WIDTH_FRACTION)
                    .heightIn(max = 214.dp)
                    .aspectRatio(1f)
                    .offset(18.dp, 22.dp)
            )
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .padding(
                        bottom = if (largeText) {
                            188.dp
                        } else {
                            0.dp
                        }
                    )
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = Ink,
                    contentColor = Color.White
                ) {
                    Text(
                        text = stringResource(R.string.data_source),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.displayMedium,
                    letterSpacing = (-2).sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = stringResource(R.string.intro),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ClientCard(
    title: Int,
    description: Int,
    icon: Int,
    background: Color,
    tint: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults
            .cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = background,
                contentColor = tint
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_forward),
                contentDescription = null
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 800)
@Composable
private fun MenuPreview() {
    AppTheme { MainContent({}, {}) }
}
