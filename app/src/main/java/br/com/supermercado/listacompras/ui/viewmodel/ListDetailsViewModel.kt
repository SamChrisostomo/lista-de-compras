package br.com.supermercado.listacompras.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.supermercado.listacompras.data.entity.ShoppingItem
import br.com.supermercado.listacompras.data.repository.ShoppingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ListDetailsViewModel @Inject constructor(
    private val repository: ShoppingRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Pega o ID da lista que foi passado pela navegação.
    private val listId: Int = savedStateHandle.get<Int>("listId") ?: -1

    // Fluxo de dados para os itens da lista atual.
    val items: StateFlow<List<ShoppingItem>> = repository.getItemsForList(listId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Fluxo de dados que busca o nome da lista atual.
    val listName: StateFlow<String> = repository.getAllShoppingLists()
        .map { lists -> lists.find { it.id == listId }?.name ?: "Lista não encontrada" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Carregando...")

    // Fluxo de dados que calcula o preço total e o formata como moeda (R$).
    val totalPrice: StateFlow<String> = items.map { list ->
        val total = list.sumOf { it.quantity * it.price }
        NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(total)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "R$ 0,00")


    fun addOrUpdateItem(id: Int, name: String, quantityStr: String, priceStr: String) {
        if (name.isBlank()) return

        val quantity = quantityStr.replace(',', '.').toDoubleOrNull() ?: 1.0
        val price = priceStr.replace(',', '.').toDoubleOrNull() ?: 0.0

        viewModelScope.launch {
            val item = ShoppingItem(id = id, listId = listId, name = name.trim(), quantity = quantity, price = price)

            if (id == 0) {
                repository.insertShoppingItem(item)
            } else {
                // Para atualizar, precisamos manter o estado 'isChecked' do item original.
                val existingItem = items.value.find { it.id == id }
                repository.updateShoppingItem(item.copy(isChecked = existingItem?.isChecked ?: false))
            }
        }
    }

    fun deleteItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.deleteShoppingItem(item)
        }
    }

    fun toggleItemChecked(item: ShoppingItem) {
        viewModelScope.launch {
            // Cria uma cópia do item, invertendo o valor de 'isChecked'.
            val updatedItem = item.copy(isChecked = !item.isChecked)
            repository.updateShoppingItem(updatedItem)
        }
    }
}