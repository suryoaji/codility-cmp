package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

data class Product(val id: String, val name: String, val cents: Int)

val PRODUCTS = listOf(
    Product("notebook", "Notebook", 450),
    Product("pen", "Pen", 125),
    Product("backpack", "Backpack", 2999),
)

const val FREE_SHIPPING_CENTS = 5000

fun formatCents(cents: Int): String = "$" + (cents / 100) + "." + (cents % 100).toString().padStart(2, '0')

// region component:ShoppingCart
/**
 * Quantities per product with + / − (− disabled at 0), a live total, a free
 * shipping hint (free from $50.00) and Checkout enabled only when the cart
 * is not empty. Money is kept in integer cents.
 */
@Composable
fun ShoppingCart(products: List<Product> = PRODUCTS) {
    val qty = remember { mutableStateMapOf<String, Int>() }
    val total = products.sumOf { it.cents * (qty[it.id] ?: 0) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        products.forEach { p ->
            val q = qty[p.id] ?: 0
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(p.name, style = MaterialTheme.typography.titleSmall)
                    Text(formatCents(p.cents), style = MaterialTheme.typography.bodySmall)
                }
                FilledTonalIconButton(onClick = { qty[p.id] = q - 1 }, enabled = q > 0, modifier = Modifier.testTag("dec-${p.id}")) {
                    Text("−")
                }
                Text("$q", textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 32.dp).testTag("qty-${p.id}"))
                FilledTonalIconButton(onClick = { qty[p.id] = q + 1 }, modifier = Modifier.testTag("inc-${p.id}")) {
                    Text("+")
                }
            }
        }
        HorizontalDivider()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Total", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(formatCents(total), style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("cart-total"))
        }
        Text(
            if (total >= FREE_SHIPPING_CENTS) "Free shipping" else "Add ${formatCents(FREE_SHIPPING_CENTS - total)} for free shipping",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.testTag("shipping-note"),
        )
        Button(onClick = {}, enabled = total > 0, modifier = Modifier.fillMaxWidth().testTag("checkout")) {
            Text("Checkout")
        }
    }
}
// endregion
