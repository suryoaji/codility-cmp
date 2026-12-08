import { useState } from 'react';

const LINES = [
  [0, 1, 2], [3, 4, 5], [6, 7, 8],
  [0, 3, 6], [1, 4, 7], [2, 5, 8],
  [0, 4, 8], [2, 4, 6],
];

export const winningLine = (b) => LINES.find(([a, c, d]) => b[a] && b[a] === b[c] && b[c] === b[d]) ?? null;

// Two-player tic-tac-toe. The next player is derived from the board, so it
// can't get out of sync. Filled cells and moves after the game ends are
// ignored; the winning line is highlighted.
export default function TicTacToe() {
  const [board, setBoard] = useState(Array(9).fill(''));
  const line = winningLine(board);
  const filled = board.filter(Boolean).length;
  const next = filled % 2 === 0 ? 'X' : 'O';
  const status = line ? `${board[line[0]]} wins` : filled === 9 ? 'Draw' : `${next}'s turn`;

  const play = (i) => {
    if (board[i] || line) return;
    const copy = [...board];
    copy[i] = next;
    setBoard(copy);
  };

  return (
    <div>
      <p data-testid="ttt-status">{status}</p>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 64px)', gap: 4 }}>
        {board.map((cell, i) => (
          <button
            key={i}
            data-testid={`ttt-cell-${i}`}
            onClick={() => play(i)}
            style={{ height: 64, background: line?.includes(i) ? '#c8e6c9' : undefined }}
          >
            {cell}
          </button>
        ))}
      </div>
      <button data-testid="ttt-reset" onClick={() => setBoard(Array(9).fill(''))}>New game</button>
    </div>
  );
}
