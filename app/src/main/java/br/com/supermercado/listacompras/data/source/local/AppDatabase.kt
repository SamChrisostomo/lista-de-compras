package br.com.supermercado.listacompras.data.source.local

import androidx.room.Database
import androidx.room.RoomDatabase
import br.com.supermercado.listacompras.data.entity.ShoppingItem
import br.com.supermercado.listacompras.data.entity.ShoppingList

/**
 * A classe principal do banco de dados Room para o aplicativo.
 *
 * Define as entidades que o banco de dados conterá e fornece acesso ao DAO.
 */
@Database(
    entities = [ShoppingList::class, ShoppingItem::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Fornece uma instância do DAO para interagir com o banco de dados.
     */
    abstract fun shoppingListDao(): ShoppingListDao

}