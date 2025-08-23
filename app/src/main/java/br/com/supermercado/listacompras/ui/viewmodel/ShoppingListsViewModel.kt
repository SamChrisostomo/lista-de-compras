package br.com.supermercado.listacompras.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.supermercado.listacompras.data.entity.ShoppingList
import br.com.supermercado.listacompras.data.repository.ShoppingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingListsViewModel @Inject constructor(
    private val repository: ShoppingRepository
) : ViewModel() {

    /**
     * Expõe um fluxo de dados (StateFlow) com a lista de todas as ShoppingLists.
     * A UI vai observar este StateFlow para se atualizar automaticamente.
     */
    val shoppingLists: StateFlow<List<ShoppingList>> = repository.getAllShoppingLists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    /**
     * Adiciona uma nova lista de compras ou atualiza uma existente.
     * Se o id for 0, cria uma nova lista. Caso contrário, atualiza a lista com o id correspondente.
     *
     * @param id O id da lista a ser atualizada, ou 0 para uma nova lista.
     * @param name O novo nome para a lista.
     */
    fun addOrUpdateShoppingList(id: Int, name: String) {
        // Impede a criação de listas com nome em branco.
        if (name.isBlank()) {
            return
        }
        viewModelScope.launch {
            val list = ShoppingList(id = id, name = name.trim())
            if (id == 0) {
                repository.insertShoppingList(list)
            } else {
                repository.updateShoppingList(list)
            }
        }
    }

    /**
     * Deleta uma lista de compras.
     *
     * @param list A lista a ser deletada.
     */
    fun deleteShoppingList(list: ShoppingList) {
        viewModelScope.launch {
            repository.deleteShoppingList(list)
        }
    }
}