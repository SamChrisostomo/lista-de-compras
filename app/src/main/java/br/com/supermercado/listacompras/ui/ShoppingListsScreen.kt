package br.com.supermercado.listacompras.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.supermercado.listacompras.data.entity.ShoppingList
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Minhas Listas de Compras") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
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
    // 1. A função para lembrar o estado mudou
    val dismissState = rememberSwipeToDismissBoxState(
        // 2. A lógica de confirmação para deletar
        confirmValueChange = {
            // 3. O valor do Enum também mudou
            if (it == SwipeToDismissBoxValue.EndToStart) { // EndToStart = Arrastar da direita para a esquerda
                onDelete()
                true // Confirma a ação para a animação prosseguir
            } else {
                false
            }
        },
        // Limiar de distância para o swipe ser ativado (opcional, mas melhora a experiência)
        positionalThreshold = { it * .25f }
    )

    // O componente SwipeToDismissBox continua o mesmo
    SwipeToDismissBox(
        state = dismissState,
        // Habilita o swipe apenas em uma direção (direita para a esquerda)
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color = when (dismissState.targetValue) {
                SwipeToDismissBoxValue.EndToStart -> Color.Red.copy(alpha = 0.8f)
                else -> Color.Transparent
            }
            val scale by animateFloatAsState(if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) 1f else 0.75f, label = "")
            Box(
                Modifier.fillMaxSize().background(color).padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Deletar", modifier = Modifier.scale(scale), tint = Color.White)
            }
        }
    ) {
        // O Card com o conteúdo não muda nada
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            onClick = onItemClick
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = list.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar Lista")
                }
            }
        }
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