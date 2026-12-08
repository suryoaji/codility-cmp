import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import '../../../../composeApp/solutions/flutter/DebouncedSearch.dart';
import '../../../../composeApp/solutions/flutter/FormWizard.dart';
import '../../../../composeApp/solutions/flutter/OtpInput.dart';
import '../../../../composeApp/solutions/flutter/PaginatedList.dart';
import '../../../../composeApp/solutions/flutter/RefreshableFeed.dart';
import '../../../../composeApp/solutions/flutter/Stopwatch.dart' as sw;
import '../../../../composeApp/solutions/flutter/TicTacToe.dart';
import '../../../../composeApp/solutions/flutter/UndoRedoEditor.dart';

/// Same scenarios as InterviewWidgetsTest (Compose). pump(duration) drives fake time.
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
    _ => throw StateError('$k is ${w.runtimeType}'),
  };
}

Future<void> wait(WidgetTester t, int ms) => t.pump(Duration(milliseconds: ms));

void main() {
  testWidgets('DebouncedSearch: one request after typing', (t) async {
    final api = FakeSearchApi();
    await pump(t, DebouncedSearch(api: api));
    expect(key('dsearch-hint'), findsOneWidget);
    await t.enterText(key('dsearch-input'), 'i');
    await wait(t, 500);
    expect(api.queries, isEmpty);
    await t.enterText(key('dsearch-input'), 'in');
    await wait(t, 100);
    await t.enterText(key('dsearch-input'), 'ind');
    await wait(t, 200);
    expect(api.queries, isEmpty, reason: 'inside the debounce');
    await wait(t, 150);
    expect(api.queries, ['ind']);
    expect(key('dsearch-loading'), findsOneWidget);
    await wait(t, 450);
    expect(key('dsearch-result'), findsNWidgets(2));
  });

  testWidgets('DebouncedSearch: stale response ignored', (t) async {
    final api = FakeSearchApi();
    await pump(t, DebouncedSearch(api: api));
    await t.enterText(key('dsearch-input'), 'ind');
    await wait(t, 350);
    await t.enterText(key('dsearch-input'), 'indo');
    await wait(t, 1000);
    expect(api.queries, ['ind', 'indo']);
    expect(key('dsearch-result'), findsOneWidget);
    expect(textOf(t, 'dsearch-result'), 'Indonesia');
  });

  testWidgets('DebouncedSearch: empty, error, retry', (t) async {
    final api = FakeSearchApi();
    await pump(t, DebouncedSearch(api: api));
    await t.enterText(key('dsearch-input'), 'zz');
    await wait(t, 1000);
    expect(key('dsearch-empty'), findsOneWidget);
    api.failNext = true;
    await t.enterText(key('dsearch-input'), 'spa');
    await wait(t, 1000);
    expect(textOf(t, 'dsearch-error'), 'Network error');
    await t.tap(key('dsearch-retry'));
    await wait(t, 1000);
    expect(textOf(t, 'dsearch-result'), 'Spain');
  });

  testWidgets('PaginatedList: pages, no duplicates, retry, end', (t) async {
    final api = FakePageApi(total: 45, failOnce: {1});
    await pump(t, PaginatedList(api: api));
    await wait(t, 600);
    expect(textOf(t, 'page-count'), '20 items loaded');
    await t.drag(key('page-list'), const Offset(0, -3000));
    await t.pump(); // render the newly visible rows so the near-end check runs
    await wait(t, 50);
    await t.drag(key('page-list'), const Offset(0, -3000));
    await t.pump(); // render the newly visible rows so the near-end check runs
    await wait(t, 600);
    expect(api.requested, [0, 1]);
    expect(key('page-error'), findsOneWidget);
    await wait(t, 2000);
    expect(api.requested, [0, 1], reason: 'no automatic retry loop');
    await t.tap(key('page-retry'));
    await wait(t, 600);
    expect(textOf(t, 'page-count'), '40 items loaded');
    await t.drag(key('page-list'), const Offset(0, -3000));
    await t.pump(); // render the newly visible rows so the near-end check runs
    await wait(t, 600);
    expect(textOf(t, 'page-count'), '45 items loaded');
    await t.drag(key('page-list'), const Offset(0, -3000));
    await t.pump(); // render the newly visible rows so the near-end check runs
    await wait(t, 100);
    expect(key('page-end'), findsOneWidget);
    expect(api.requested, [0, 1, 1, 2]);
  });

  testWidgets('RefreshableFeed: states', (t) async {
    final api = FakeFeedApi(outcomes: [false, true, false]);
    await pump(t, RefreshableFeed(api: api));
    expect(key('feed-loading'), findsOneWidget);
    await wait(t, 700);
    expect(textOf(t, 'feed-error'), 'Server error (500)');
    await t.tap(key('feed-retry'));
    await wait(t, 700);
    expect(key('feed-post'), findsNWidgets(5));
    expect(find.text('Post 1 · version 2'), findsOneWidget);
    await t.tap(key('feed-refresh'));
    await wait(t, 100);
    expect(key('feed-refreshing'), findsOneWidget);
    expect(key('feed-post'), findsNWidgets(5));
    await wait(t, 700);
    expect(textOf(t, 'feed-refresh-error'), contains("Couldn't refresh"));
    expect(find.text('Post 1 · version 2'), findsOneWidget);
    await t.tap(key('feed-refresh'));
    await wait(t, 700);
    expect(find.text('Post 1 · version 4'), findsOneWidget);
    expect(key('feed-refresh-error'), findsNothing);
  });

  testWidgets('OtpInput: typing, paste, verify', (t) async {
    await pump(t, const OtpInput());
    await t.enterText(key('otp-field'), '12');
    await t.pump();
    expect(textOf(t, 'otp-box-0'), '1');
    expect(textOf(t, 'otp-box-1'), '2');
    await t.enterText(key('otp-field'), '1');
    await t.pump();
    expect(textOf(t, 'otp-box-1'), '');
    await t.enterText(key('otp-field'), '999999');
    await t.pump();
    expect(textOf(t, 'otp-status'), 'Wrong code, try again');
    expect(textOf(t, 'otp-box-0'), '');
    await t.enterText(key('otp-field'), '123456');
    await t.pump();
    expect(textOf(t, 'otp-status'), 'Verified');
    expect(textOf(t, 'otp-box-5'), '6');
  });

  testWidgets('Stopwatch: pause keeps time', (t) async {
    var now = DateTime(2026);
    Future<void> advance(int ms) async {
      now = now.add(Duration(milliseconds: ms));
      await wait(t, ms);
    }

    await pump(t, sw.Stopwatch(now: () => now));
    expect(enabled(t, 'sw-reset'), isFalse);
    await t.tap(key('sw-start'));
    await advance(1500);
    expect(textOf(t, 'sw-time'), '00:01.5');
    await t.tap(key('sw-lap'));
    await t.pump();
    expect(key('sw-lap-1'), findsOneWidget);
    await t.tap(key('sw-start'));
    await advance(5000);
    expect(textOf(t, 'sw-time'), '00:01.5', reason: 'paused');
    expect(enabled(t, 'sw-lap'), isFalse);
    await t.tap(key('sw-start'));
    await advance(1000);
    expect(textOf(t, 'sw-time'), '00:02.5');
    await t.tap(key('sw-start'));
    await t.pump();
    await t.tap(key('sw-reset'));
    await t.pump();
    expect(textOf(t, 'sw-time'), '00:00.0');
    expect(key('sw-lap-1'), findsNothing);
  });

  testWidgets('FormWizard: validates and keeps data', (t) async {
    await pump(t, const FormWizard());
    expect(textOf(t, 'wiz-step'), 'Step 1 of 3');
    expect(enabled(t, 'wiz-next'), isFalse);
    await t.enterText(key('wiz-email'), 'ryo@');
    await t.pump();
    expect(key('wiz-error'), findsOneWidget);
    await t.enterText(key('wiz-email'), 'ryo@mail.dev');
    await t.pump();
    await t.tap(key('wiz-next'));
    await t.pump();
    await t.enterText(key('wiz-name'), 'Ryo');
    await t.enterText(key('wiz-age'), '15');
    await t.pump();
    expect(enabled(t, 'wiz-next'), isFalse);
    await t.enterText(key('wiz-age'), '30');
    await t.tap(key('wiz-back'));
    await t.pump();
    expect(t.widget<TextField>(key('wiz-email')).controller!.text, 'ryo@mail.dev');
    await t.tap(key('wiz-next'));
    await t.pump();
    expect(t.widget<TextField>(key('wiz-age')).controller!.text, '30');
    await t.tap(key('wiz-next'));
    await t.pump();
    expect(textOf(t, 'wiz-summary'), 'Email: ryo@mail.dev\nName: Ryo\nAge: 30');
    await t.tap(key('wiz-submit'));
    await t.pump();
    expect(textOf(t, 'wiz-done'), 'Account created for Ryo');
  });

  testWidgets('UndoRedoEditor: stacks and cursor', (t) async {
    await pump(t, const UndoRedoEditor());
    String text() => t.widget<TextField>(key('ur-input')).controller!.text;
    expect(enabled(t, 'ur-undo'), isFalse);
    await t.enterText(key('ur-input'), 'a');
    await t.enterText(key('ur-input'), 'ab');
    await t.pump();
    await t.tap(key('ur-undo'));
    await t.pump();
    expect(text(), 'a');
    await t.tap(key('ur-undo'));
    await t.pump();
    expect(text(), '');
    expect(enabled(t, 'ur-undo'), isFalse);
    await t.tap(key('ur-redo'));
    await t.pump();
    expect(text(), 'a');
    expect(textOf(t, 'ur-count'), 'Undo 1 · Redo 1');
    expect(t.widget<TextField>(key('ur-input')).controller!.selection.baseOffset, 1, reason: 'cursor at end');
    await t.enterText(key('ur-input'), 'ac');
    await t.pump();
    expect(enabled(t, 'ur-redo'), isFalse);
    expect(textOf(t, 'ur-count'), 'Undo 2 · Redo 0');
  });

  testWidgets('TicTacToe: win, ignored taps, draw', (t) async {
    await pump(t, const TicTacToe());
    Future<void> play(List<int> cells) async {
      for (final c in cells) {
        await t.tap(key('ttt-cell-$c'));
        await t.pump();
      }
    }

    expect(textOf(t, 'ttt-status'), "X's turn");
    await play([0, 0]);
    expect(textOf(t, 'ttt-status'), "O's turn");
    await play([3, 1, 4, 2]);
    expect(textOf(t, 'ttt-status'), 'X wins');
    await play([8]);
    expect(textOf(t, 'ttt-status'), 'X wins');
    await t.tap(key('ttt-reset'));
    await t.pump();
    await play([0, 1, 2, 4, 3, 5, 7, 6, 8]);
    expect(textOf(t, 'ttt-status'), 'Draw');
  });
}
