package br.com.supermercado.listacompras.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AppMainSwipeDismissBox(
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    content: @Composable () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                false
            } else if (it == SwipeToDismissBoxValue.StartToEnd) {
                onEdit()
                false
            } else false
        },
        positionalThreshold = {
            it * .25f
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        backgroundContent = {
            val color = when (dismissState.targetValue) {
                SwipeToDismissBoxValue.EndToStart -> Color.Red.copy(alpha = .41f)
                SwipeToDismissBoxValue.StartToEnd -> Color.Green.copy(alpha = .41f)
                else -> Color.Transparent
            }
            val scale by animateFloatAsState(
                if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) 1f else 0.75f,
                label = ""
            )
            when (dismissState.targetValue) {
                SwipeToDismissBoxValue.EndToStart -> Box(
                    Modifier
                        .fillMaxSize()
                        .background(color)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Deletar",
                        modifier = Modifier.scale(scale),
                        tint = Color.White
                    )
                }

                SwipeToDismissBoxValue.StartToEnd -> Box(
                    Modifier
                        .fillMaxSize()
                        .background(color)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = "Editar",
                        modifier = Modifier.scale(scale),
                        tint = Color.White
                    )
                }

                SwipeToDismissBoxValue.Settled -> null
            }
        }
    ) {
        content()
    }
}