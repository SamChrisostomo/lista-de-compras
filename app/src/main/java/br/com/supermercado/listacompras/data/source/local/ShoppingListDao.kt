package br.com.supermercado.listacompras.data.source.local

import androidx.room.*
import br.com.supermercado.listacompras.data.entity.ShoppingItem
import br.com.supermercado.listacompras.data.entity.ShoppingList
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingListDao {

    // --- Funções para Listas de Compras (ShoppingList) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingList(list: ShoppingList)

    @Update
    suspend fun updateShoppingList(list: ShoppingList)

    @Delete
    suspend fun deleteShoppingList(list: ShoppingList)

    @Query("SELECT * FROM shopping_lists ORDER BY id DESC")
    fun getAllShoppingLists(): Flow<List<ShoppingList>>

    // --- Funções para Itens da Lista (ShoppingItem) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingItem)

    @Update
    suspend fun updateShoppingItem(item: ShoppingItem)

    @Delete
    suspend fun deleteShoppingItem(item: ShoppingItem)

    @Query("SELECT * FROM shopping_items WHERE listId = :listId ORDER BY isChecked ASC, name ASC")
    fun getItemsForList(listId: Int): Flow<List<ShoppingItem>>

}