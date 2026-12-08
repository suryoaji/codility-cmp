import 'package:flutter/material.dart';

/// Counter limited to [min]..[max]. "−" is disabled at min, "+" at max,
/// Reset returns to min and is disabled when already there.
class BoundedCounter extends StatefulWidget {
  const BoundedCounter({super.key, this.min = 0, this.max = 10});

  final int min;
  final int max;

  @override
  State<BoundedCounter> createState() => _BoundedCounterState();
}

class _BoundedCounterState extends State<BoundedCounter> {
  late int value = widget.min;

  @override
  Widget build(BuildContext context) {
    return Column(mainAxisSize: MainAxisSize.min, children: [
      Row(mainAxisSize: MainAxisSize.min, children: [
        FilledButton.tonal(
          key: const Key('decrement'),
          onPressed: value > widget.min ? () => setState(() => value--) : null,
          child: const Text('−'),
        ),
        SizedBox(
          width: 72,
          child: Text('$value',
              key: const Key('counter-value'),
              textAlign: TextAlign.center,
              style: Theme.of(context).textTheme.displaySmall),
        ),
        FilledButton.tonal(
          key: const Key('increment'),
          onPressed: value < widget.max ? () => setState(() => value++) : null,
          child: const Text('+'),
        ),
      ]),
      Text('Range ${widget.min}–${widget.max}'),
      TextButton(
        key: const Key('reset'),
        onPressed: value != widget.min ? () => setState(() => value = widget.min) : null,
        child: const Text('Reset'),
      ),
    ]);
  }
}
