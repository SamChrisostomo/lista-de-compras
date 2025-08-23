package br.com.supermercado.listacompras.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Representa a entidade de um item dentro de uma lista de compras.
 *
 * @param id O identificador único do item, gerado automaticamente.
 * @param listId O ID da lista de compras à qual este item pertence.
 * @param name O nome do item (ex: "Picanha").
 * @param quantity A quantidade do item (ex: 2.5 para 2,5kg).
 * @param price O preço unitário ou total do item.
 * @param isChecked Indica se o item já foi coletado (marcado no carrinho).
 */
@Entity(
    tableName = "shopping_items",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingList::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val listId: Int,
    val name: String,
    val quantity: Double = 1.0,
    val price: Double = 0.0,
    val isChecked: Boolean = false
)