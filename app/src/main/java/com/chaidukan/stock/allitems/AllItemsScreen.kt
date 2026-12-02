package com.chaidukan.stock.allitems

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chaidukan.stock.data.Category
import com.chaidukan.stock.data.Item
import com.chaidukan.stock.data.ListEntry
import com.chaidukan.stock.data.SubCategory
import com.chaidukan.stock.home.CategoryHeader
import com.chaidukan.stock.home.SubLabel
import com.chaidukan.stock.ui.Gray
import com.chaidukan.stock.ui.Green
import com.chaidukan.stock.ui.Ink
import com.chaidukan.stock.ui.ItemPhoto
import com.chaidukan.stock.ui.Line
import com.chaidukan.stock.ui.LocalStrings

private val Red = Color(0xFFD9534F)

@Composable
fun AllItemsScreen(viewModel: AllItemsViewModel = viewModel()) {
    val s = LocalStrings.current
    val loaded by viewModel.state.collectAsStateWithLifecycle()
    val data = loaded
    val list = data?.entries

    // The form is open when `formOpen` is true; `editing` is the item being edited (null = adding).
    var formOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Item?>(null) }
    var deleting by remember { mutableStateOf<Item?>(null) }

    Column(Modifier.fillMaxSize()) {
        Text(
            text = s.allItems,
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
                    text = s.noItemsAll,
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
                                    onEdit = { editing = entry.item; formOpen = true },
                                    onDelete = { deleting = entry.item },
                                )
                                HorizontalDivider(color = Line, modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { editing = null; formOpen = true },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).height(52.dp),
        ) {
            Text(s.addItem, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }

    if (formOpen && data != null) {
        ItemFormDialog(
            existing = editing,
            categories = data.categories,
            subCategories = data.subCategories,
            onDismiss = { formOpen = false },
            onSave = { name, description, photo, categoryId, subCategoryId ->
                viewModel.save(editing, name, description, photo, categoryId, subCategoryId)
                formOpen = false
            },
        )
    }

    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(s.deleteTitle(item.name)) },
            text = { Text(s.deleteText) },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(item); deleting = null }) {
                    Text(s.delete, color = Red)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(s.cancel, color = Ink) } },
            containerColor = Color.White,
        )
    }
}

@Composable
private fun ItemRow(item: Item, onEdit: () -> Unit, onDelete: () -> Unit) {
    val s = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemPhoto(path = item.photoPath, size = 40.dp)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(item.name, color = Ink, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (item.description != null) {
                Text(
                    item.description,
                    color = Gray,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        TextButton(onClick = onEdit) { Text(s.edit, color = Green) }
        TextButton(onClick = onDelete) { Text(s.delete, color = Red) }
    }
}

@Composable
private fun ItemFormDialog(
    existing: Item?,
    categories: List<Category>,
    subCategories: List<SubCategory>,
    onDismiss: () -> Unit,
    onSave: (name: String, description: String, photo: Any?, categoryId: Long?, subCategoryId: Long?) -> Unit,
) {
    val s = LocalStrings.current
    var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var description by rememberSaveable { mutableStateOf(existing?.description ?: "") }
    var categoryId by rememberSaveable { mutableStateOf(existing?.categoryId) }
    var subCategoryId by rememberSaveable { mutableStateOf(existing?.subCategoryId) }
    // String = saved photo path, Uri = freshly picked, null = none.
    var photo by rememberSaveable { mutableStateOf<Any?>(existing?.photoPath) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photo = uri
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    if (existing == null) s.addItem else s.editItem,
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ItemPhoto(
                        path = photo,
                        size = 72.dp,
                        modifier = Modifier.clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    )
                    Column(Modifier.padding(start = 12.dp)) {
                        TextButton(onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) { Text(if (photo == null) s.addPhoto else s.changePhoto, color = Green) }
                        if (photo != null) {
                            TextButton(onClick = { photo = null }) { Text(s.removePhoto, color = Gray) }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.name) },
                    singleLine = true,
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                DropdownField(
                    label = s.category,
                    valueText = categories.firstOrNull { it.id == categoryId }?.name ?: s.other,
                    options = listOf<Pair<Long?, String>>(null to s.other) + categories.map { it.id to it.name },
                    onPick = { picked ->
                        if (picked != categoryId) subCategoryId = null
                        categoryId = picked
                    },
                )
                if (categoryId != null) {
                    val subsOfCategory = subCategories.filter { it.categoryId == categoryId }
                    if (subsOfCategory.isNotEmpty()) {
                        DropdownField(
                            label = s.subCategoryOptional,
                            valueText = subsOfCategory.firstOrNull { it.id == subCategoryId }?.name ?: s.noneOption,
                            options = listOf<Pair<Long?, String>>(null to s.noneOption) + subsOfCategory.map { it.id to it.name },
                            onPick = { subCategoryId = it },
                        )
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(s.descriptionOptional) },
                    minLines = 2,
                    maxLines = 4,
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Line),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text(s.cancel, color = Ink, fontSize = 16.sp) }
                    }
                    Button(
                        onClick = { onSave(name, description, photo, categoryId, subCategoryId) },
                        enabled = name.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green,
                            contentColor = Color.White,
                            disabledContainerColor = Green.copy(alpha = 0.4f),
                            disabledContentColor = Color.White,
                        ),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) { Text(s.save, fontSize = 16.sp, fontWeight = FontWeight.Medium) }
                }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Green,
    focusedLabelColor = Green,
    cursorColor = Green,
    unfocusedBorderColor = Line,
)

@Composable
private fun DropdownField(
    label: String,
    valueText: String,
    options: List<Pair<Long?, String>>,
    onPick: (Long?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = valueText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Gray) },
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.matchParentSize().clickable { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = Color.White) {
            options.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name, color = Ink) },
                    onClick = { onPick(id); expanded = false },
                )
            }
        }
    }
}
