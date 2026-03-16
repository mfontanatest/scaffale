import { useEffect, useState } from 'react';

// Un libro come lo restituisce GET /api/books di api (il record Book di Scaffale).
export type Book = {
  isbn: string;
  title: string;
  author: string;
  publishedYear: number | null;
};

type State = { status: 'loading' } | { status: 'error' } | { status: 'ready'; books: Book[] };

// Il catalogo: l'elenco dei libri della biblioteca, letto da api.
export function App() {
  const [state, setState] = useState<State>({ status: 'loading' });

  useEffect(() => {
    let active = true;
    fetch('/api/books')
      .then((response) => {
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        return response.json() as Promise<Book[]>;
      })
      .then((books) => active && setState({ status: 'ready', books }))
      .catch(() => active && setState({ status: 'error' }));
    return () => {
      active = false;
    };
  }, []);

  return (
    <main>
      <h1>Il catalogo della biblioteca</h1>
      {state.status === 'loading' && <p>Carico il catalogo…</p>}
      {state.status === 'error' && <p role="alert">Il catalogo non risponde.</p>}
      {state.status === 'ready' && (
        <ul aria-label="Libri">
          {state.books.map((book) => (
            <li key={book.isbn}>
              <cite>{book.title}</cite>, {book.author}
              {book.publishedYear !== null && ` (${book.publishedYear})`}
            </li>
          ))}
        </ul>
      )}
    </main>
  );
}
