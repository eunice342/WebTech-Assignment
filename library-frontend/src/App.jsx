import { useState } from "react";
import "./App.css";
import Office from "./Component/Office";
import LibraryHeader from "./Component/LibraryHeader";
import LibraryFooter from "./Component/LibraryFooter";
import LibraryMain from "./Component/LibraryMain";

function App() {
  const [page, setPage] = useState("office");

  return (
    <div className="app-layout">
      <LibraryHeader
        userName="Staff / Admin"
        page={page}
        onNavigate={(p) => setPage(p)}
        onLogout={() => setPage("office")}
      />
      
      <main className="main-content">
        {page === "office" ? (
          <Office />
        ) : (
          <LibraryMain userName="Staff / Admin" />
        )}
      </main>

      <LibraryFooter />
    </div>
  );
}

export default App;
