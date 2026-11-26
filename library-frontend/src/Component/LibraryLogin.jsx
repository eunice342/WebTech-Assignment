import { useState } from "react";
import LibraryButton from "./LibraryButton";

const STORAGE_KEY = "library_users";

function loadUsers() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY)) || [];
  } catch {
    return [];
  }
}

function saveUsers(users) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(users));
  } catch {
    // storage unavailable; ignore
  }
}

function LibraryLogin({ onLogin }) {
  const [userName, setUserName] = useState("");
  const [password, setPassword] = useState("");
  const [email, setEmail] = useState("");
  const [studentId, setStudentId] = useState("");
  const [hasAccount, setHasAccount] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  function resetForm() {
    setUserName("");
    setPassword("");
    setEmail("");
    setStudentId("");
    setError("");
  }

  function toggleMode() {
    resetForm();
    setMessage("");
    setHasAccount(!hasAccount);
  }

  function handleLogin(e) {
    e.preventDefault();
    setMessage("");
    if (!userName.trim() || !password) {
      setError("Please enter your username and password.");
      return;
    }
    const user = loadUsers().find(
      (u) => u.userName.toLowerCase() === userName.trim().toLowerCase() && u.password === password
    );
    if (!user) {
      setError("Wrong username or password. Create an account if you don't have one.");
      return;
    }
    setError("");
    onLogin(user.userName);
  }

  function handleSignUp(e) {
    e.preventDefault();
    if (!studentId.trim() || !userName.trim() || !email.trim() || !password) {
      setError("Please fill in all the fields.");
      return;
    }
    if (!/^\S+@\S+\.\S+$/.test(email)) {
      setError("Please enter a valid email address.");
      return;
    }
    if (password.length < 6) {
      setError("Password must be at least 6 characters.");
      return;
    }
    const users = loadUsers();
    if (users.some((u) => u.userName.toLowerCase() === userName.trim().toLowerCase())) {
      setError("That username is already taken.");
      return;
    }
    // NOTE: demo only. A real system must hash passwords on a backend server.
    saveUsers([...users, { studentId: studentId.trim(), userName: userName.trim(), email: email.trim(), password }]);
    resetForm();
    setHasAccount(true);
    setMessage("Account created. You can now sign in.");
  }

  return (
    <div className="auth-card">
      {hasAccount ? (
        <form onSubmit={handleLogin} noValidate>
          <h1>Sign In</h1>
          {message && <p className="msg-ok">{message}</p>}
          {error && <p className="msg-error">{error}</p>}
          <label>
            Username
            <input type="text" placeholder="Enter your username" value={userName}
              onChange={(e) => setUserName(e.target.value)} />
          </label>
          <label>
            Password
            <input type="password" placeholder="Enter your password" value={password}
              onChange={(e) => setPassword(e.target.value)} />
          </label>
          <LibraryButton type="submit" buttonLabel="LOGIN" />
          <LibraryButton buttonAction={toggleMode} variant="link" buttonLabel="Don't you have an account?" />
        </form>
      ) : (
        <form onSubmit={handleSignUp} noValidate>
          <h1>Sign Up</h1>
          {error && <p className="msg-error">{error}</p>}
          <label>
            Student ID
            <input type="text" placeholder="Enter your student ID" value={studentId}
              onChange={(e) => setStudentId(e.target.value)} />
          </label>
          <label>
            Username
            <input type="text" placeholder="Choose a username" value={userName}
              onChange={(e) => setUserName(e.target.value)} />
          </label>
          <label>
            Email
            <input type="email" placeholder="Enter your email" value={email}
              onChange={(e) => setEmail(e.target.value)} />
          </label>
          <label>
            Password
            <input type="password" placeholder="At least 6 characters" value={password}
              onChange={(e) => setPassword(e.target.value)} />
          </label>
          <LibraryButton type="submit" buttonLabel="Create Account" />
          <LibraryButton buttonAction={toggleMode} variant="link" buttonLabel="Already have an account?" />
        </form>
      )}
    </div>
  );
}

export default LibraryLogin;
