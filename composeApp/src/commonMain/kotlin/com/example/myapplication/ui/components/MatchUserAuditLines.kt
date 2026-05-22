package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.MatchUserInfo

@Composable
fun MatchUserAuditLine(
    label: String,
    user: MatchUserInfo,
    modifier: Modifier = Modifier,
) {
    if (!user.hasData()) return
    Text(
        text = "$label: ${user.fullLabel()}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 2.dp),
    )
}
