import LibraryButton from "./LibraryButton";

function LibraryHeader({ userName, page, onNavigate, onLogout }) {
  return (
    <header className="lib-header">
      <h1>AUCA Library</h1>
      <nav className="lib-nav">
        <LibraryButton
          buttonLabel="Books"
          variant={page === "books" ? "primary" : "secondary"}
          buttonAction={() => onNavigate("books")}
        />
        <LibraryButton
          buttonLabel="Office"
          variant={page === "office" ? "primary" : "secondary"}
          buttonAction={() => onNavigate("office")}
        />
      </nav>
      <div className="lib-header-right">
        <span>Signed in as <strong>{userName}</strong></span>
        <LibraryButton buttonLabel="LOGOUT" buttonAction={onLogout} variant="secondary" />
      </div>
    </header>
  );
}

export default LibraryHeader;
