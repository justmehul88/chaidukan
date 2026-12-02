package com.chaidukan.stock.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chaidukan.stock.data.HistoryEntry
import com.chaidukan.stock.ui.Gray
import com.chaidukan.stock.ui.Ink
import com.chaidukan.stock.ui.Line
import com.chaidukan.stock.ui.LocalStrings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Red = Color(0xFFD9534F)

/** View only: shows every message that was created, newest first, and can delete them. */
@Composable
fun HistoryScreen(viewModel: HistoryViewModel = viewModel()) {
    val s = LocalStrings.current
    val loaded by viewModel.entries.collectAsStateWithLifecycle()
    val list = loaded
    var deleting by remember { mutableStateOf<HistoryEntry?>(null) }

    Column(Modifier.fillMaxSize()) {
        Text(
            text = s.history,
            color = Ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
        )
        HorizontalDivider(color = Line)

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                list == null -> Unit
                list.isEmpty() -> Text(
                    text = s.noHistory,
                    color = Gray,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                )
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(list, key = { it.id }) { entry ->
                        EntryCard(entry, onDelete = { deleting = entry })
                    }
                }
            }
        }
    }

    deleting?.let { entry ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(s.deleteMessageTitle) },
            text = { Text(s.deleteMessageText) },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(entry); deleting = null }) {
                    Text(s.delete, color = Red)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(s.cancel, color = Ink) } },
            containerColor = Color.White,
        )
    }
}

@Composable
private fun EntryCard(entry: HistoryEntry, onDelete: () -> Unit) {
    val s = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Line),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatTime(entry.createdAt),
                    color = Gray,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onDelete) { Text(s.delete, color = Red) }
            }
            Text(
                text = entry.message,
                color = Ink,
                fontSize = 16.sp,
                modifier = Modifier.padding(end = 12.dp),
            )
        }
    }
}

private val timeFormat = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH)

private fun formatTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(timeFormat).lowercase()
