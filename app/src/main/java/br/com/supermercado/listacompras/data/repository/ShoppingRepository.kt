package br.com.supermercado.listacompras.data.repository

import br.com.supermercado.listacompras.data.entity.ShoppingItem
import br.com.supermercado.listacompras.data.entity.ShoppingList
import br.com.supermercado.listacompras.data.source.local.ShoppingListDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Repositório que gerencia o acesso aos dados de listas e itens.
 * Serve como uma camada de abstração entre a fonte de dados (DAO) e os ViewModels.
 *
 * @param dao A instância do Data Access Object para interagir com o banco de dados.
 */

class ShoppingRepository @Inject constructor(
    private val dao: ShoppingListDao
){

    // --- Funções para Listas de Compras ---

    suspend fun insertShoppingList(list: ShoppingList) {
        dao.insertShoppingList(list)
    }

    suspend fun updateShoppingList(list: ShoppingList) {
        dao.updateShoppingList(list)
    }

    suspend fun deleteShoppingList(list: ShoppingList) {
        dao.deleteShoppingList(list)
    }

    fun getAllShoppingLists(): Flow<List<ShoppingList>> {
        return dao.getAllShoppingLists()
    }

    // --- Funções para Itens da Lista ---

    suspend fun insertShoppingItem(item: ShoppingItem) {
        dao.insertShoppingItem(item)
    }

    suspend fun updateShoppingItem(item: ShoppingItem) {
        dao.updateShoppingItem(item)
    }

    suspend fun deleteShoppingItem(item: ShoppingItem) {
        dao.deleteShoppingItem(item)
    }

    fun getItemsForList(listId: Int): Flow<List<ShoppingItem>> {
        return dao.getItemsForList(listId)
    }
}