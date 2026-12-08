import 'dart:async';

import 'package:flutter/material.dart';

String formatStopwatch(int ms) {
  final tenths = ms ~/ 100;
  final minutes = tenths ~/ 600;
  final seconds = (tenths ~/ 10) % 60;
  return '${minutes.toString().padLeft(2, '0')}:${seconds.toString().padLeft(2, '0')}.${tenths % 10}';
}

/// Start / Pause / Resume / Lap / Reset. Elapsed = banked time from earlier
/// runs + (now − start of this run), read from a clock (injectable for
/// tests); the periodic timer only repaints, it never counts time.
class Stopwatch extends StatefulWidget {
  const Stopwatch({super.key, this.now});

  final DateTime Function()? now;

  @override
  State<Stopwatch> createState() => _StopwatchState();
}

class _StopwatchState extends State<Stopwatch> {
  DateTime _now() => (widget.now ?? DateTime.now)();
  Timer? _ticker;
  DateTime? _runStart;
  int _banked = 0;
  final _laps = <int>[];

  bool get _running => _runStart != null;

  int get _elapsed => _banked + (_running ? _now().difference(_runStart!).inMilliseconds : 0);

  void _toggle() {
    setState(() {
      if (_running) {
        _banked = _elapsed; // pause: bank what has run so far
        _runStart = null;
        _ticker?.cancel();
      } else {
        _runStart = _now();
        _ticker = Timer.periodic(const Duration(milliseconds: 50), (_) => setState(() {}));
      }
    });
  }

  @override
  void dispose() {
    _ticker?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final elapsed = _elapsed;
    return Column(mainAxisSize: MainAxisSize.min, children: [
      Text(formatStopwatch(elapsed), key: const Key('sw-time'), style: const TextStyle(fontSize: 36)),
      Row(mainAxisSize: MainAxisSize.min, children: [
        FilledButton(
          key: const Key('sw-start'),
          onPressed: _toggle,
          child: Text(_running ? 'Pause' : (elapsed > 0 ? 'Resume' : 'Start')),
        ),
        OutlinedButton(
          key: const Key('sw-lap'),
          onPressed: _running ? () => setState(() => _laps.insert(0, _elapsed)) : null,
          child: const Text('Lap'),
        ),
        OutlinedButton(
          key: const Key('sw-reset'),
          onPressed: !_running && elapsed > 0
              ? () => setState(() {
                    _banked = 0;
                    _laps.clear();
                  })
              : null,
          child: const Text('Reset'),
        ),
      ]),
      for (var i = 0; i < _laps.length; i++)
        Text('Lap ${_laps.length - i}  ${formatStopwatch(_laps[i])}', key: Key('sw-lap-${_laps.length - i}')),
    ]);
  }
}
