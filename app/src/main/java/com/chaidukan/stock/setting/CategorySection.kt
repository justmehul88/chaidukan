package com.chaidukan.stock.setting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chaidukan.stock.ui.Gray
import com.chaidukan.stock.ui.Green
import com.chaidukan.stock.ui.Ink
import com.chaidukan.stock.ui.Line
import com.chaidukan.stock.ui.LocalStrings

private val Red = Color(0xFFD9534F)

private class NameDialogState(val title: String, val initial: String, val onConfirm: (String) -> Unit)
private class ConfirmState(val title: String, val text: String, val onConfirm: () -> Unit)

/** Setting: add, rename, delete and reorder categories and the sub-categories inside them. */
@Composable
fun CategorySection(viewModel: CategorySettingsViewModel = viewModel()) {
    val s = LocalStrings.current
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val subCategories by viewModel.subCategories.collectAsStateWithLifecycle()
    var nameDialog by remember { mutableStateOf<NameDialogState?>(null) }
    var confirm by remember { mutableStateOf<ConfirmState?>(null) }

    Column(Modifier.padding(top = 16.dp, bottom = 8.dp)) {
        Text(
            s.categoriesTitle,
            color = Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )
        Text(
            s.categoriesHint,
            color = Gray,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
        )

        categories.forEachIndexed { index, category ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Line),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp),
            ) {
                Column(Modifier.padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 6.dp)) {
                    OrderRow(
                        label = "${index + 1}. ${category.name}",
                        bold = true,
                        canUp = index > 0,
                        canDown = index < categories.lastIndex,
                        onUp = { viewModel.moveCategory(category.id, -1) },
                        onDown = { viewModel.moveCategory(category.id, 1) },
                        onEdit = {
                            nameDialog = NameDialogState(s.categoryName, category.name) {
                                viewModel.renameCategory(category.id, it)
                            }
                        },
                        onDelete = {
                            confirm = ConfirmState(s.deleteCategoryTitle(category.name), s.deleteCategoryText) {
                                viewModel.deleteCategory(category.id)
                            }
                        },
                    )
                    val subs = subCategories.filter { it.categoryId == category.id }
                    Column(Modifier.padding(start = 16.dp)) {
                        subs.forEachIndexed { subIndex, sub ->
                            OrderRow(
                                label = sub.name,
                                bold = false,
                                canUp = subIndex > 0,
                                canDown = subIndex < subs.lastIndex,
                                onUp = { viewModel.moveSubCategory(sub.id, -1) },
                                onDown = { viewModel.moveSubCategory(sub.id, 1) },
                                onEdit = {
                                    nameDialog = NameDialogState(s.subCategoryName, sub.name) {
                                        viewModel.renameSubCategory(sub.id, it)
                                    }
                                },
                                onDelete = {
                                    confirm = ConfirmState(s.deleteSubTitle(sub.name), s.deleteSubText) {
                                        viewModel.deleteSubCategory(sub.id)
                                    }
                                },
                            )
                        }
                        TextButton(onClick = {
                            nameDialog = NameDialogState(s.subCategoryName, "") {
                                viewModel.addSubCategory(category.id, it)
                            }
                        }) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Green, modifier = Modifier.size(18.dp))
                            Text(s.addSubCategory, color = Green, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = { nameDialog = NameDialogState(s.categoryName, "") { viewModel.addCategory(it) } },
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Green, modifier = Modifier.size(18.dp))
            Text(s.addCategory, color = Green, fontSize = 15.sp, modifier = Modifier.padding(start = 4.dp))
        }
    }
    HorizontalDivider(color = Line)

    nameDialog?.let { state ->
        var text by remember(state) { mutableStateOf(state.initial) }
        AlertDialog(
            onDismissRequest = { nameDialog = null },
            title = { Text(state.title) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green,
                        cursorColor = Green,
                        unfocusedBorderColor = Line,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { state.onConfirm(text); nameDialog = null },
                    enabled = text.isNotBlank(),
                ) { Text(s.save, color = Green) }
            },
            dismissButton = { TextButton(onClick = { nameDialog = null }) { Text(s.cancel, color = Ink) } },
            containerColor = Color.White,
        )
    }

    confirm?.let { state ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(state.title) },
            text = { Text(state.text) },
            confirmButton = {
                TextButton(onClick = { state.onConfirm(); confirm = null }) { Text(s.delete, color = Red) }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text(s.cancel, color = Ink) } },
            containerColor = Color.White,
        )
    }
}

@Composable
private fun OrderRow(
    label: String,
    bold: Boolean,
    canUp: Boolean,
    canDown: Boolean,
    onUp: () -> Unit,
    onDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val s = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Text(
            label,
            color = if (bold) Ink else Gray,
            fontSize = if (bold) 16.sp else 14.sp,
            fontWeight = if (bold) FontWeight.Medium else FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onUp, enabled = canUp, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = s.moveUp, tint = if (canUp) Ink else Line)
        }
        IconButton(onClick = onDown, enabled = canDown, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = s.moveDown, tint = if (canDown) Ink else Line)
        }
        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Edit, contentDescription = s.rename, tint = Gray, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Delete, contentDescription = s.delete, tint = Red, modifier = Modifier.size(20.dp))
        }
    }
}
