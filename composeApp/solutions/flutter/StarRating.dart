import 'package:flutter/material.dart';

/// Five-star rating. Tapping star k sets the rating to k; tapping the current
/// rating's star again clears it. Stars 1..rating render filled.
class StarRating extends StatefulWidget {
  const StarRating({super.key, this.max = 5});

  final int max;

  @override
  State<StarRating> createState() => _StarRatingState();
}

class _StarRatingState extends State<StarRating> {
  int rating = 0;

  @override
  Widget build(BuildContext context) {
    final color = Theme.of(context).colorScheme;
    return Column(mainAxisSize: MainAxisSize.min, children: [
      Row(mainAxisSize: MainAxisSize.min, children: [
        for (var star = 1; star <= widget.max; star++)
          Semantics(
            selected: star <= rating,
            child: IconButton(
              key: Key('star-$star'),
              iconSize: 36,
              onPressed: () => setState(() => rating = rating == star ? 0 : star),
              icon: Icon(
                star <= rating ? Icons.star : Icons.star_border,
                color: star <= rating ? color.primary : color.outline,
              ),
            ),
          ),
      ]),
      Text(
        rating == 0 ? 'No rating' : '$rating/${widget.max}',
        key: const Key('rating-label'),
        style: Theme.of(context).textTheme.titleMedium,
      ),
    ]);
  }
}
