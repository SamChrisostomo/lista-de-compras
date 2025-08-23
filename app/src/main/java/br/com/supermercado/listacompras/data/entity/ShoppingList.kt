package br.com.supermercado.listacompras.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa a entidade de uma lista de compras no banco de dados.
 *
 * @param id O identificador único da lista, gerado automaticamente.
 * @param name O nome da lista de compras (ex: "Churrasco de domingo").
 */
@Entity(tableName = "shopping_lists")
data class ShoppingList(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String
)