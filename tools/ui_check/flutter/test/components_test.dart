import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import '../../../../composeApp/solutions/flutter/Accordion.dart';
import '../../../../composeApp/solutions/flutter/BoundedCounter.dart';
import '../../../../composeApp/solutions/flutter/LikeButton.dart';
import '../../../../composeApp/solutions/flutter/Pagination.dart';
import '../../../../composeApp/solutions/flutter/PasswordStrength.dart';
import '../../../../composeApp/solutions/flutter/SearchFilter.dart';
import '../../../../composeApp/solutions/flutter/ShoppingCart.dart';
import '../../../../composeApp/solutions/flutter/SignupForm.dart';
import '../../../../composeApp/solutions/flutter/StarRating.dart';
import '../../../../composeApp/solutions/flutter/TagSelector.dart';
import '../../../../composeApp/solutions/flutter/Tabs.dart';
import '../../../../composeApp/solutions/flutter/TodoList.dart';

/// Same behaviour checks as ComponentTasksTest (Compose), keyed by the same ids.
Future<void> pump(WidgetTester t, Widget w) async {
  t.view.physicalSize = const Size(1200, 2400);
  t.view.devicePixelRatio = 1;
  addTearDown(t.view.reset);
  await t.pumpWidget(MaterialApp(home: Scaffold(body: SingleChildScrollView(child: Padding(padding: const EdgeInsets.all(16), child: w)))));
}

Finder key(String k) => find.byKey(Key(k));

String textOf(WidgetTester t, String k) {
  final w = t.widget(key(k));
  if (w is Text) return w.data ?? w.textSpan!.toPlainText();
  throw StateError('$k is ${w.runtimeType}');
}

bool enabled(WidgetTester t, String k) {
  final w = t.widget(key(k));
  return switch (w) {
    ButtonStyleButton b => b.onPressed != null,
    IconButton b => b.onPressed != null,
    FilterChip c => c.onSelected != null,
    _ => throw StateError('$k is ${w.runtimeType}'),
  };
}

Future<void> tap(WidgetTester t, String k) async {
  await t.ensureVisible(key(k));
  await t.tap(key(k));
  await t.pumpAndSettle();
}

Future<void> type(WidgetTester t, String k, String text) async {
  await t.enterText(key(k), text);
  await t.pumpAndSettle();
}

void main() {
  testWidgets('LikeButton', (t) async {
    await pump(t, const LikeButton());
    expect(textOf(t, 'like-counter'), '100');
    await tap(t, 'like-button');
    expect(textOf(t, 'like-counter'), '101');
    await tap(t, 'like-button');
    expect(textOf(t, 'like-counter'), '100');
  });

  testWidgets('StarRating', (t) async {
    await pump(t, const StarRating());
    expect(textOf(t, 'rating-label'), 'No rating');
    await tap(t, 'star-3');
    expect(textOf(t, 'rating-label'), '3/5');
    await tap(t, 'star-3');
    expect(textOf(t, 'rating-label'), 'No rating');
    await tap(t, 'star-5');
    expect(textOf(t, 'rating-label'), '5/5');
  });

  testWidgets('BoundedCounter', (t) async {
    await pump(t, const BoundedCounter());
    expect(textOf(t, 'counter-value'), '0');
    expect(enabled(t, 'decrement'), isFalse);
    expect(enabled(t, 'reset'), isFalse);
    for (var i = 0; i < 10; i++) {
      await tap(t, 'increment');
    }
    expect(textOf(t, 'counter-value'), '10');
    expect(enabled(t, 'increment'), isFalse);
    await tap(t, 'decrement');
    expect(textOf(t, 'counter-value'), '9');
    await tap(t, 'reset');
    expect(textOf(t, 'counter-value'), '0');
  });

  testWidgets('Accordion', (t) async {
    await pump(t, const Accordion());
    for (var i = 0; i < 3; i++) {
      expect(key('accordion-body-$i'), findsNothing);
    }
    await tap(t, 'accordion-header-0');
    expect(key('accordion-body-0'), findsOneWidget);
    await tap(t, 'accordion-header-1');
    expect(key('accordion-body-0'), findsNothing);
    expect(key('accordion-body-1'), findsOneWidget);
    await tap(t, 'accordion-header-1');
    expect(key('accordion-body-1'), findsNothing);
  });

  testWidgets('TodoList', (t) async {
    await pump(t, const TodoList());
    expect(key('todo-empty'), findsOneWidget);
    expect(enabled(t, 'todo-add'), isFalse);
    await type(t, 'todo-input', '   ');
    expect(enabled(t, 'todo-add'), isFalse);
    await type(t, 'todo-input', '  Buy milk  ');
    await tap(t, 'todo-add');
    expect(key('todo-item-1'), findsOneWidget);
    expect(find.text('Buy milk'), findsOneWidget);
    expect(t.widget<TextField>(key('todo-input')).controller!.text, '');
    await type(t, 'todo-input', 'Walk dog');
    await tap(t, 'todo-add');
    expect(textOf(t, 'todo-remaining'), '2 left');
    await tap(t, 'todo-toggle-1');
    expect(textOf(t, 'todo-remaining'), '1 left');
    await tap(t, 'todo-delete-2');
    expect(key('todo-item-2'), findsNothing);
    expect(textOf(t, 'todo-remaining'), 'All done');
    await type(t, 'todo-input', 'Read');
    await tap(t, 'todo-add');
    expect(key('todo-item-3'), findsOneWidget);
  });

  testWidgets('Pagination', (t) async {
    await pump(t, const Pagination());
    expect(textOf(t, 'page-label'), 'Page 1 of 5');
    expect(enabled(t, 'page-prev'), isFalse);
    expect(key('page-item-5'), findsOneWidget);
    expect(key('page-item-6'), findsNothing);
    for (var i = 0; i < 4; i++) {
      await tap(t, 'page-next');
    }
    expect(textOf(t, 'page-label'), 'Page 5 of 5');
    expect(enabled(t, 'page-next'), isFalse);
    expect(key('page-item-23'), findsOneWidget);
    expect(key('page-item-20'), findsNothing);
    await tap(t, 'page-prev');
    expect(textOf(t, 'page-label'), 'Page 4 of 5');
  });

  testWidgets('PasswordStrength', (t) async {
    await pump(t, const PasswordStrength());
    expect(textOf(t, 'strength-label'), 'Enter a password');
    await type(t, 'password-input', 'abc');
    expect(textOf(t, 'strength-label'), 'Weak');
    await type(t, 'password-input', 'abcdefgh1');
    expect(textOf(t, 'strength-label'), 'Medium');
    await type(t, 'password-input', 'abcdefgh1A!');
    expect(textOf(t, 'strength-label'), 'Strong');
    expect(find.descendant(of: key('password-toggle'), matching: find.text('Show')), findsOneWidget);
    await tap(t, 'password-toggle');
    expect(find.descendant(of: key('password-toggle'), matching: find.text('Hide')), findsOneWidget);
  });

  testWidgets('SearchFilter', (t) async {
    await pump(t, const SearchFilter());
    expect(key('search-result'), findsNWidgets(12));
    expect(textOf(t, 'search-count'), '12 results');
    await type(t, 'search-input', '  BERRY ');
    expect(key('search-result'), findsNWidgets(3));
    await type(t, 'search-input', 'mango');
    expect(textOf(t, 'search-count'), '1 result');
    await type(t, 'search-input', 'kiwi');
    expect(key('search-result'), findsNothing);
    expect(textOf(t, 'search-empty'), 'No results for “kiwi”');
  });

  testWidgets('Tabs', (t) async {
    await pump(t, const Tabs());
    expect(textOf(t, 'tab-content'), 'A quick summary of the product.');
    await tap(t, 'tab-2');
    expect(textOf(t, 'tab-content'), '4.6 average from 312 reviews.');
  });

  testWidgets('TagSelector', (t) async {
    await pump(t, const TagSelector());
    expect(textOf(t, 'tag-count'), '0/3 selected');
    expect(enabled(t, 'tag-clear'), isFalse);
    for (final tag in ['Kotlin', 'Dart', 'Swift']) {
      await tap(t, 'tag-$tag');
    }
    expect(textOf(t, 'tag-count'), '3/3 selected');
    expect(enabled(t, 'tag-Rust'), isFalse);
    await tap(t, 'tag-Kotlin');
    expect(textOf(t, 'tag-count'), '2/3 selected');
    expect(enabled(t, 'tag-Rust'), isTrue);
    await tap(t, 'tag-clear');
    expect(textOf(t, 'tag-count'), '0/3 selected');
  });

  testWidgets('ShoppingCart', (t) async {
    await pump(t, const ShoppingCart());
    expect(textOf(t, 'cart-total'), r'$0.00');
    expect(enabled(t, 'checkout'), isFalse);
    expect(enabled(t, 'dec-pen'), isFalse);
    await tap(t, 'inc-pen');
    await tap(t, 'inc-pen');
    await tap(t, 'inc-notebook');
    expect(textOf(t, 'qty-pen'), '2');
    expect(textOf(t, 'cart-total'), r'$7.00');
    expect(textOf(t, 'shipping-note'), r'Add $43.00 for free shipping');
    await tap(t, 'inc-backpack');
    await tap(t, 'inc-backpack');
    expect(textOf(t, 'cart-total'), r'$66.98');
    expect(textOf(t, 'shipping-note'), 'Free shipping');
    await tap(t, 'dec-backpack');
    expect(textOf(t, 'cart-total'), r'$36.99');
  });

  testWidgets('SignupForm', (t) async {
    await pump(t, const SignupForm());
    expect(enabled(t, 'submit'), isFalse);
    await type(t, 'email-input', 'ryo@');
    expect(textOf(t, 'email-error'), 'Enter a valid email');
    await type(t, 'email-input', 'ryo@mail.dev');
    expect(key('email-error'), findsNothing);
    await type(t, 'password-input', 'short');
    expect(key('password-error'), findsOneWidget);
    await type(t, 'password-input', 'shortenough');
    expect(key('password-error'), findsNothing);
    await type(t, 'confirm-input', 'shortenoug');
    expect(textOf(t, 'confirm-error'), "Passwords don't match");
    await type(t, 'confirm-input', 'shortenough');
    expect(key('confirm-error'), findsNothing);
    await tap(t, 'submit');
    expect(textOf(t, 'signup-success'), 'Welcome, ryo@mail.dev');
  });
}
