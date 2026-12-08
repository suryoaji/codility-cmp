import 'package:flutter/material.dart';

class Product {
  const Product(this.id, this.name, this.cents);

  final String id;
  final String name;
  final int cents;
}

const products = [
  Product('notebook', 'Notebook', 450),
  Product('pen', 'Pen', 125),
  Product('backpack', 'Backpack', 2999),
];

const freeShippingCents = 5000;

String formatCents(int cents) => '\$${cents ~/ 100}.${(cents % 100).toString().padLeft(2, '0')}';

/// Quantities per product with + / − (− disabled at 0), a live total, a free
/// shipping hint (free from $50.00) and Checkout enabled only when the cart
/// is not empty. Money is kept in integer cents.
class ShoppingCart extends StatefulWidget {
  const ShoppingCart({super.key, this.items = products});

  final List<Product> items;

  @override
  State<ShoppingCart> createState() => _ShoppingCartState();
}

class _ShoppingCartState extends State<ShoppingCart> {
  final qty = <String, int>{};

  @override
  Widget build(BuildContext context) {
    final total = widget.items.fold<int>(0, (s, p) => s + p.cents * (qty[p.id] ?? 0));
    return Column(mainAxisSize: MainAxisSize.min, children: [
      for (final p in widget.items)
        Row(children: [
          Expanded(child: Text('${p.name}  ${formatCents(p.cents)}')),
          IconButton.filledTonal(
            key: Key('dec-${p.id}'),
            onPressed: (qty[p.id] ?? 0) > 0 ? () => setState(() => qty[p.id] = qty[p.id]! - 1) : null,
            icon: const Icon(Icons.remove),
          ),
          SizedBox(width: 32, child: Text('${qty[p.id] ?? 0}', key: Key('qty-${p.id}'), textAlign: TextAlign.center)),
          IconButton.filledTonal(
            key: Key('inc-${p.id}'),
            onPressed: () => setState(() => qty[p.id] = (qty[p.id] ?? 0) + 1),
            icon: const Icon(Icons.add),
          ),
        ]),
      const Divider(),
      Row(children: [
        const Expanded(child: Text('Total')),
        Text(formatCents(total), key: const Key('cart-total')),
      ]),
      Text(
        total >= freeShippingCents ? 'Free shipping' : 'Add ${formatCents(freeShippingCents - total)} for free shipping',
        key: const Key('shipping-note'),
      ),
      SizedBox(
        width: double.infinity,
        child: FilledButton(key: const Key('checkout'), onPressed: total > 0 ? () {} : null, child: const Text('Checkout')),
      ),
    ]);
  }
}
