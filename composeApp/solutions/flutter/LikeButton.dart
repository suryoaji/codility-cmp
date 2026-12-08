import 'package:flutter/material.dart';

/// Toggleable like button. Starts at [initialCount], not liked.
/// Tap: liked, count + 1. Tap again: back to the start.
class LikeButton extends StatefulWidget {
  const LikeButton({super.key, this.initialCount = 100});

  final int initialCount;

  @override
  State<LikeButton> createState() => _LikeButtonState();
}

class _LikeButtonState extends State<LikeButton> {
  bool liked = false;

  @override
  Widget build(BuildContext context) {
    final count = widget.initialCount + (liked ? 1 : 0);
    return Semantics(
      selected: liked,
      child: FilledButton.tonalIcon(
        key: const Key('like-button'),
        onPressed: () => setState(() => liked = !liked),
        icon: Icon(liked ? Icons.favorite : Icons.favorite_border),
        label: Row(mainAxisSize: MainAxisSize.min, children: [
          Text(liked ? 'Liked' : 'Like'),
          const SizedBox(width: 12),
          Text('$count', key: const Key('like-counter')),
        ]),
      ),
    );
  }
}
