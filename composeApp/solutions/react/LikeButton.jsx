import { useState } from 'react';

// Toggleable like button. Starts at initialCount, not liked.
// Click: liked, count + 1. Click again: back to the start.
export default function LikeButton({ initialCount = 100 }) {
  const [liked, setLiked] = useState(false);
  const count = initialCount + (liked ? 1 : 0);
  return (
    <button
      data-testid="like-button"
      aria-pressed={liked}
      className={liked ? 'like liked' : 'like'}
      onClick={() => setLiked(!liked)}
    >
      {liked ? '♥ Liked' : '♡ Like'} <span data-testid="like-counter">{count}</span>
    </button>
  );
}
