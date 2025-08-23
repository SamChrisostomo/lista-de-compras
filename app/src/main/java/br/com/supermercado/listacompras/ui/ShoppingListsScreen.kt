package br.com.supermercado.listacompras.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.supermercado.listacompras.data.entity.ShoppingList
import br.com.supermercado.listacompras.ui.components.AppMainScaffold
import br.com.supermercado.listacompras.ui.components.AppMainSwipeDismissBox
import br.com.supermercado.listacompras.ui.components.AppTopBar
import br.com.supermercado.listacompras.ui.components.ConfirmationDialog
import br.com.supermercado.listacompras.ui.viewmodel.ShoppingListsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListsScreen(
    onNavigateToDetails: (Int) -> Unit,
    viewModel: ShoppingListsViewModel = hiltViewModel()
) {
    val lists by viewModel.shoppingLists.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var listToEdit by remember { mutableStateOf<ShoppingList?>(null) }

    AppMainScaffold(
        topBar = {
            AppTopBar(
                title = "Minhas Listas de Compras",
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                listToEdit = null // Garante que o dialog estará no modo "Criar"
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Adicionar nova lista")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 8.dp)
        ) {
            items(items = lists, key = { it.id }) { list ->
                ShoppingListItem(
                    list = list,
                    onItemClick = { onNavigateToDetails(list.id) },
                    onEditClick = {
                        listToEdit = list
                        showDialog = true
                    },
                    onDelete = { viewModel.deleteShoppingList(list) }
                )
            }
        }

        if (showDialog) {
            AddEditListDialog(
                listToEdit = listToEdit,
                onDismiss = { showDialog = false },
                onConfirm = { id, name ->
                    viewModel.addOrUpdateShoppingList(id, name)
                    showDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingListItem(
    list: ShoppingList,
    onItemClick: () -> Unit,
    onEditClick: () -> Unit,
    onDelete: () -> Unit
) {
    val showConfirmationDialog = remember { mutableStateOf(false) }
    HorizontalDivider()
    AppMainSwipeDismissBox(
        onDelete = { showConfirmationDialog.value = true },
        onEdit = onEditClick
    ) {
        ListItem(
            modifier = Modifier.clickable(enabled = true, onClick = onItemClick),
            headlineContent = {
                Text(
                    text = list.name,
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            trailingContent = {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Editar Lista ${list.name}"
                    )
                }
            }
        )
    }

    if (showConfirmationDialog.value) {
        ConfirmationDialog(
            onDismiss = { showConfirmationDialog.value = false },
            onConfirm = onDelete,
            message = "Tem certeza que deseja deletar ${list.name}?"
        )
    }
}


@Composable
private fun AddEditListDialog(
    listToEdit: ShoppingList?,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var text by remember(listToEdit) { mutableStateOf(listToEdit?.name ?: "") }
    val isEditing = listToEdit != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Editar Lista" else "Nova Lista") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Nome da lista") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(listToEdit?.id ?: 0, text) }) { Text("Salvar") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}