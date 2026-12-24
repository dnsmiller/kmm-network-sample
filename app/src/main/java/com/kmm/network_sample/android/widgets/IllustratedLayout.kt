package com.kmm.network_sample.android.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun IllustratedLayout(
    illustration: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val wide = maxWidth >= 600.dp
        val scrollable = Modifier
            .widthIn(max = if (wide) 960.dp else 520.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)

        if (wide) {
            // Leave room for vertical padding when the device is in landscape.
            val illustrationLimit = (maxHeight - 40.dp).coerceAtLeast(256.dp)
            Row(
                modifier = scrollable,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = illustrationLimit)
                ) { illustration() }

                Column(
                    modifier = Modifier.weight(1f),
                    content = content
                )
            }
        } else {
            Column(
                modifier = scrollable,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                illustration()
                Column(content = content)
            }
        }
    }
}
