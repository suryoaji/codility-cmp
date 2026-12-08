import { useState } from 'react';

// Five-star rating. Clicking star k sets the rating to k; clicking the current
// rating's star again clears it. Stars 1..rating render filled.
export default function StarRating({ max = 5 }) {
  const [rating, setRating] = useState(0);
  return (
    <div>
      {Array.from({ length: max }, (_, i) => i + 1).map((star) => (
        <button
          key={star}
          data-testid={`star-${star}`}
          aria-pressed={star <= rating}
          aria-label={`${star} star${star > 1 ? 's' : ''}`}
          onClick={() => setRating(rating === star ? 0 : star)}
        >
          {star <= rating ? '★' : '☆'}
        </button>
      ))}
      <p data-testid="rating-label">{rating === 0 ? 'No rating' : `${rating}/${max}`}</p>
    </div>
  );
}
