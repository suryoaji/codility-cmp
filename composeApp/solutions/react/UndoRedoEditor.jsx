import { useState } from 'react';

// Undo/redo with two stacks of snapshots. Each edit pushes the previous text
// onto undo and clears redo; undo/redo move the current text between stacks.
export default function UndoRedoEditor() {
  const [text, setText] = useState('');
  const [undo, setUndo] = useState([]);
  const [redo, setRedo] = useState([]);

  const edit = (next) => {
    if (next === text) return;
    setUndo([...undo, text]);
    setRedo([]);
    setText(next);
  };

  return (
    <div>
      <textarea data-testid="ur-input" value={text} onChange={(e) => edit(e.target.value)} />
      <button
        data-testid="ur-undo"
        disabled={undo.length === 0}
        onClick={() => {
          setRedo([...redo, text]);
          setText(undo[undo.length - 1]);
          setUndo(undo.slice(0, -1));
        }}
      >
        Undo
      </button>
      <button
        data-testid="ur-redo"
        disabled={redo.length === 0}
        onClick={() => {
          setUndo([...undo, text]);
          setText(redo[redo.length - 1]);
          setRedo(redo.slice(0, -1));
        }}
      >
        Redo
      </button>
      <p data-testid="ur-count">Undo {undo.length} · Redo {redo.length}</p>
    </div>
  );
}
