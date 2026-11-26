import { useState } from "react";
import LibraryButton from "./LibraryButton";
import { books } from "../data/books";

function LibraryMain({ userName }) {
  const [borrowed, setBorrowed] = useState([]);

  function borrowBook(code) {
    setBorrowed((prev) => (prev.includes(code) ? prev : [...prev, code]));
  }

  function returnBook(code) {
    setBorrowed((prev) => prev.filter((c) => c !== code));
  }

  const total = books.reduce((sum, book) => sum + book.price, 0);
  const borrowedTotal = books
    .filter((b) => borrowed.includes(b.code))
    .reduce((sum, b) => sum + b.price, 0);

  return (
    <main className="lib-main">
      <h2>Welcome, {userName}</h2>
      <p>The list of available books</p>

      <ul className="book-list">
        {books.map((book) => {
          const isBorrowed = borrowed.includes(book.code);
          return (
            <li key={book.code} className="book-item">
              <div>
                <strong>{book.name}</strong>
                <div className="book-meta">Code: {book.code} &middot; Price: ${book.price}</div>
              </div>
              {isBorrowed ? (
                <LibraryButton buttonLabel="Return" variant="secondary" buttonAction={() => returnBook(book.code)} />
              ) : (
                <LibraryButton buttonLabel="Borrow" buttonAction={() => borrowBook(book.code)} />
              )}
            </li>
          );
        })}
      </ul>

      <div className="summary">
        <div>The total price for these {books.length} books is ${total}.</div>
        <div>Books borrowed: {borrowed.length} (value ${borrowedTotal})</div>
      </div>
    </main>
  );
}

export default LibraryMain;
