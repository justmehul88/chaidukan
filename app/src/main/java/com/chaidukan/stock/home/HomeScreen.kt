package com.chaidukan.stock.home

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chaidukan.stock.data.Item
import com.chaidukan.stock.data.ListEntry
import com.chaidukan.stock.ui.Gray
import com.chaidukan.stock.ui.Green
import com.chaidukan.stock.ui.Ink
import com.chaidukan.stock.ui.ItemPhoto
import com.chaidukan.stock.ui.Line
import com.chaidukan.stock.ui.LocalStrings
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DarkGreen = Color(0xFF2E7D4F)

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val loaded by viewModel.entries.collectAsStateWithLifecycle()
    val list = loaded
    val hasQuantity = list.orEmpty().any { it is ListEntry.Row && it.item.quantity > 0 }

    Column(Modifier.fillMaxSize()) {
        Text(
            text = "${s.today} : ${todayText()}",
            color = Ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
        HorizontalDivider(color = Line)

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                list == null -> Unit
                list.isEmpty() -> Text(
                    text = s.noItemsHome,
                    color = Gray,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                )
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(list, key = { it.key }) { entry ->
                        when (entry) {
                            is ListEntry.Header -> CategoryHeader(entry.name ?: s.other)
                            is ListEntry.Sub -> SubLabel(entry.name)
                            is ListEntry.Row -> {
                                ItemRow(
                                    item = entry.item,
                                    onMinus = { viewModel.decrease(entry.item) },
                                    onPlus = { viewModel.increase(entry.item) },
                                    onClear = { viewModel.clear(entry.item) },
                                )
                                HorizontalDivider(color = Line, modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Fixed above the bottom bar. Both buttons save the message to History and reset quantities.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = {
                    val message = viewModel.createMessage(list.orEmpty())
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Chai Dukan order", message))
                    Toast.makeText(context, s.copied, Toast.LENGTH_LONG).show()
                },
                enabled = hasQuantity,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, if (hasQuantity) Green else Green.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Green,
                    disabledContentColor = Green.copy(alpha = 0.4f),
                ),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(1f).height(52.dp),
            ) {
                Text(s.copyMessage, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            }
            Button(
                onClick = {
                    val message = viewModel.createMessage(list.orEmpty())
                    shareToWhatsApp(context, message)
                    Toast.makeText(context, s.shared, Toast.LENGTH_SHORT).show()
                },
                enabled = hasQuantity,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green,
                    contentColor = Color.White,
                    disabledContainerColor = Green.copy(alpha = 0.4f),
                    disabledContentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(1f).height(52.dp),
            ) {
                Text(s.shareMessage, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            }
        }
    }
}

/** Opens WhatsApp's contact picker with the text filled in (like Forward). Falls back to WhatsApp Business, then the normal share sheet. */
private fun shareToWhatsApp(context: Context, text: String) {
    fun sendIntent() = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
        try {
            context.startActivity(sendIntent().setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        } catch (e: ActivityNotFoundException) {
            // try the next one
        }
    }
    context.startActivity(Intent.createChooser(sendIntent(), null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

@Composable
fun CategoryHeader(name: String) {
    Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 2.dp)) {
        Surface(color = Green.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = name,
                color = DarkGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }
    }
}

@Composable
fun SubLabel(name: String) {
    Text(
        text = name,
        color = Gray,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 8.dp, bottom = 0.dp),
    )
}

@Composable
private fun ItemRow(item: Item, onMinus: () -> Unit, onPlus: () -> Unit, onClear: () -> Unit) {
    val s = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemPhoto(path = item.photoPath, size = 32.dp)
        Text(
            text = item.name,
            color = Ink,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
        )
        RoundButton("−", s.decrease(item.name), onMinus)
        Text(
            text = String.format(Locale.ROOT, "%02d", item.quantity),
            color = Ink,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 30.dp),
        )
        RoundButton("+", s.increase(item.name), onPlus)
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = s.removeFromOrder(item.name),
            tint = Gray,
            modifier = Modifier
                .padding(start = 4.dp)
                .size(28.dp)
                .clickable(onClick = onClear)
                .padding(6.dp),
        )
    }
}

@Composable
private fun RoundButton(symbol: String, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.5.dp, Green),
        modifier = Modifier.size(30.dp).semantics { contentDescription = description },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(symbol, color = Green, fontSize = 20.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private fun todayText(): String =
    LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)).lowercase()
