package br.com.supermercado.listacompras.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.supermercado.listacompras.data.entity.ShoppingItem
import br.com.supermercado.listacompras.ui.components.AppBottomBar
import br.com.supermercado.listacompras.ui.components.AppMainScaffold
import br.com.supermercado.listacompras.ui.components.AppMainSwipeDismissBox
import br.com.supermercado.listacompras.ui.components.AppTopBar
import br.com.supermercado.listacompras.ui.components.ConfirmationDialog
import br.com.supermercado.listacompras.ui.viewmodel.ListDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailsScreen(
    listId: Int, // Recebe o ID da lista
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    viewModel: ListDetailsViewModel = hiltViewModel()
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    val listName by viewModel.listName.collectAsStateWithLifecycle()
    val totalPrice by viewModel.totalPrice.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ShoppingItem?>(null) }

    AppMainScaffold(
        topBar = {
            AppTopBar(
                title = listName,
                canNavigateBack = canNavigateBack,
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                itemToEdit = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar item")
            }
        },
        bottomBar = {
            AppBottomBar(
                totalPrice = totalPrice
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 8.dp)
        ) {
            items(items = items, key = { it.id }) { item ->
                ShoppingItemRow(
                    item = item,
                    onCheckedChange = { viewModel.toggleItemChecked(item) },
                    onEditClick = {
                        itemToEdit = item
                        showDialog = true
                    },
                    onDelete = { viewModel.deleteItem(item) }
                )
            }
        }

        if (showDialog) {
            AddEditItemDialog(
                itemToEdit = itemToEdit,
                onDismiss = { showDialog = false },
                onConfirm = { id, name, qty, price ->
                    viewModel.addOrUpdateItem(id, name, qty, price)
                    showDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingItemRow(
    item: ShoppingItem,
    onCheckedChange: () -> Unit,
    onEditClick: () -> Unit,
    onDelete: () -> Unit
) {
    var showConfirmationDialog by remember { mutableStateOf(false) }
    HorizontalDivider()
    AppMainSwipeDismissBox(
        onDelete = { showConfirmationDialog = true },
        onEdit = onEditClick
    ) {
        ListItem(
            modifier = Modifier
                .clickable(enabled = true, onClick = { onEditClick() }),
            headlineContent = {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.headlineSmall,
                    textDecoration = when (item.isChecked) {
                        true -> TextDecoration.LineThrough
                        false -> TextDecoration.None
                    }
                )
            },
            supportingContent = {
                Text(
                    text = "Qtd: ${item.quantity} | Preço: R$ ${"%.2f".format(item.price)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            trailingContent = {
                Checkbox(checked = item.isChecked, onCheckedChange = { onCheckedChange() })
            }
        )
    }

    if (showConfirmationDialog) {
        ConfirmationDialog(
            onDismiss = { showConfirmationDialog = false },
            onConfirm = onDelete,
            message = "Tem certeza que deseja deletar ${item.name}?"
        )
    }
}

@Composable
private fun AddEditItemDialog(
    itemToEdit: ShoppingItem?,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(itemToEdit?.name ?: "") }
    var quantity by remember { mutableStateOf(itemToEdit?.quantity?.toString() ?: "1") }
    var price by remember { mutableStateOf(itemToEdit?.price?.toString() ?: "") }
    val isEditing = itemToEdit != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Editar Item" else "Novo Item") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do item") })
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Qtd") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Preço (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(
                    itemToEdit?.id ?: 0,
                    name,
                    quantity,
                    price
                )
            }) { Text("Salvar") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}