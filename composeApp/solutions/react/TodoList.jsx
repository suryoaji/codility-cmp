import { useState } from 'react';

// Todo list. Add trims the text and ignores blanks; items toggle done and can
// be deleted. Footer shows "N left", "All done" or an empty state.
// Item ids start at 1 and are never reused.
export default function TodoList() {
  const [todos, setTodos] = useState([]);
  const [input, setInput] = useState('');
  const [nextId, setNextId] = useState(1);

  const add = () => {
    const text = input.trim();
    if (!text) return;
    setTodos([...todos, { id: nextId, text, done: false }]);
    setNextId(nextId + 1);
    setInput('');
  };
  const left = todos.filter((t) => !t.done).length;

  return (
    <div>
      <form onSubmit={(e) => { e.preventDefault(); add(); }}>
        <input data-testid="todo-input" placeholder="What needs doing?" value={input} onChange={(e) => setInput(e.target.value)} />
        <button data-testid="todo-add" type="submit" disabled={!input.trim()}>Add</button>
      </form>
      {todos.length === 0 && <p data-testid="todo-empty">Nothing to do</p>}
      <ul>
        {todos.map((t) => (
          <li key={t.id} data-testid={`todo-item-${t.id}`}>
            <input
              type="checkbox"
              data-testid={`todo-toggle-${t.id}`}
              checked={t.done}
              onChange={() => setTodos(todos.map((x) => (x.id === t.id ? { ...x, done: !x.done } : x)))}
            />
            <span style={{ textDecoration: t.done ? 'line-through' : 'none' }}>{t.text}</span>
            <button data-testid={`todo-delete-${t.id}`} onClick={() => setTodos(todos.filter((x) => x.id !== t.id))}>Delete</button>
          </li>
        ))}
      </ul>
      {todos.length > 0 && <p data-testid="todo-remaining">{left === 0 ? 'All done' : `${left} left`}</p>}
    </div>
  );
}
