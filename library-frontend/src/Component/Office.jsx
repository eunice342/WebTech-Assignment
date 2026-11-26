import { useState, useEffect } from "react";
import axios from "axios";

const OFFICES_API = "http://localhost:8082/api/offices";

function Office() {
  const [offices, setOffices] = useState([]);
  const [searchQuery, setSearchQuery] = useState("");
  const [loading, setLoading] = useState(false);
  const [connected, setConnected] = useState(null);
  const [notification, setNotification] = useState(null);

  // Form states for creating a new office
  const [showAddForm, setShowAddForm] = useState(false);
  const [officeName, setOfficeName] = useState("");
  const [officeNumber, setOfficeNumber] = useState("");

  // 1. Fetch all available offices from the backend
  async function fetchOffices() {
    setLoading(true);
    try {
      const response = await axios.get(`${OFFICES_API}/all`);
      setOffices(response.data || []);
      setConnected(true);
    } catch (err) {
      console.error("Backend error:", err);
      setConnected(false);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    fetchOffices();
  }, []);

  function showMessage(type, text) {
    setNotification({ type, text });
    setTimeout(() => setNotification(null), 4000);
  }

  // 2. Search feature: Filter by Office Name OR Office Number
  const filteredOffices = offices.filter((office) => {
    if (!searchQuery.trim()) return true;
    const q = searchQuery.toLowerCase().trim();
    const nameMatch = office.name && office.name.toLowerCase().includes(q);
    const numberMatch =
      office.officeNumber !== undefined &&
      office.officeNumber.toString().includes(q);
    return nameMatch || numberMatch;
  });

  // 3. Delete Action: Deletes record from backend
  async function handleDelete(office) {
    const confirmed = window.confirm(
      `Are you sure you want to delete Office #${office.officeNumber} (${office.name})?`
    );
    if (!confirmed) return;

    try {
      let res;
      if (office.officeNumber !== undefined && office.officeNumber !== null) {
        res = await axios.delete(
          `${OFFICES_API}/deleteByNumber/${office.officeNumber}`
        );
      } else if (office.id) {
        res = await axios.delete(`${OFFICES_API}/delete/${office.id}`);
      }

      if (res && (res.status === 200 || res.status === 204)) {
        alert("The office is deleted successfully");
        showMessage("success", `Office #${office.officeNumber} deleted successfully!`);
        fetchOffices();
      } else {
        alert("Office not deleted");
        showMessage("error", "Office not deleted");
      }
    } catch (err) {
      console.error("Delete error:", err);
      alert("Office not deleted");
      showMessage("error", "Office not deleted");
    }
  }

  // 4. Update Action: Covered in the next class
  function handleUpdate(office) {
    alert(
      `Update for Office #${office.officeNumber} (${office.name}):\n\nNote: Update will be covered in the next class.`
    );
  }

  // Save new office
  async function handleSave(e) {
    if (e && e.preventDefault) e.preventDefault();
    if (!officeName.trim() || !officeNumber.toString().trim()) {
      alert("Please enter office name and office number");
      return;
    }

    try {
      const res = await axios.post(`${OFFICES_API}/save`, {
        name: officeName.trim(),
        officeNumber: Number(officeNumber),
      });

      if (res.status === 200 || res.status === 201) {
        alert("The office is saved successfully");
        showMessage("success", "The office is saved successfully!");
        setOfficeName("");
        setOfficeNumber("");
        setShowAddForm(false);
        fetchOffices();
      }
    } catch (err) {
      const errorText =
        err.response?.data?.message ||
        err.response?.data ||
        "Office already exists or could not be saved.";
      alert(typeof errorText === "string" ? errorText : "Office not saved");
    }
  }

  return (
    <div className="office-page-container">
      {/* Status Badge */}
      <div
        className={`status-banner ${
          connected === true
            ? "status-connected"
            : connected === false
            ? "status-disconnected"
            : "status-loading"
        }`}
      >
        <span className="dot"></span>
        {connected === true && "Connected to Clinic Backend (http://localhost:8082)"}
        {connected === false && "Clinic Backend is Offline (http://localhost:8082)"}
        {connected === null && "Connecting to Backend..."}
        <button type="button" className="refresh-pill" onClick={fetchOffices}>
          ↻ Refresh
        </button>
      </div>

      {notification && (
        <div className={`alert-box ${notification.type === "success" ? "alert-success" : "alert-danger"}`}>
          {notification.text}
        </div>
      )}

      {/* Header with Title and Add Button */}
      <div className="office-header-section">
        <div>
          <h2>Available Offices</h2>
          <p className="subtitle">Browse, search, and manage all clinic offices</p>
        </div>
        <button
          className="btn-toggle-add"
          onClick={() => setShowAddForm(!showAddForm)}
        >
          {showAddForm ? "✕ Close Form" : "+ Add Office"}
        </button>
      </div>

      {/* Add Office Form */}
      {showAddForm && (
        <div className="add-office-box">
          <h3>SAVE NEW OFFICE</h3>
          <form onSubmit={handleSave} className="add-office-form">
            <div className="form-group">
              <label>Office Name:</label>
              <input
                type="text"
                placeholder="e.g. Consultation Room A"
                value={officeName}
                onChange={(e) => setOfficeName(e.target.value)}
                required
              />
            </div>
            <div className="form-group">
              <label>Office Number:</label>
              <input
                type="number"
                placeholder="e.g. 101"
                value={officeNumber}
                onChange={(e) => setOfficeNumber(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn-save-office">
              SAVE
            </button>
          </form>
        </div>
      )}

      {/* SEARCH FEATURE: by Office Name or Office Number */}
      <div className="search-section">
        <input
          type="text"
          className="search-input"
          placeholder=" Search by office "
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
        />
        {searchQuery && (
          <button
            type="button"
            className="btn-clear-search"
            onClick={() => setSearchQuery("")}
          >
            Clear
          </button>
        )}
      </div>

      {/* OFFICES TABLE */}
      <div className="table-wrapper">
        <table className="offices-data-table">
          <thead>
            <tr>
              <th style={{ width: "25%" }}>Office Number</th>
              <th style={{ width: "45%" }}>Office Name</th>
              <th style={{ width: "30%", textAlign: "center" }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {loading && (
              <tr>
                <td colSpan="3" className="msg-cell">
                  Loading offices from database...
                </td>
              </tr>
            )}

            {!loading && filteredOffices.length === 0 && (
              <tr>
                <td colSpan="3" className="msg-cell">
                  {searchQuery
                    ? `No offices found matching "${searchQuery}"`
                    : "No offices available. Click '+ Add Office' to create one."}
                </td>
              </tr>
            )}

            {!loading &&
              filteredOffices.map((off) => (
                <tr key={off.id || off.officeNumber}>
                  <td className="bold-number">#{off.officeNumber}</td>
                  <td>{off.name}</td>
                  <td className="action-cell">
                    {/* UPDATE BUTTON */}
                    <button
                      type="button"
                      className="action-btn btn-update"
                      onClick={() => handleUpdate(off)}
                    >
                      Update
                    </button>

                    {/* DELETE BUTTON */}
                    <button
                      type="button"
                      className="action-btn btn-delete"
                      onClick={() => handleDelete(off)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
          </tbody>
        </table>
      </div>

      <div className="table-footer-info">
        Showing <strong>{filteredOffices.length}</strong> of{" "}
        <strong>{offices.length}</strong> offices
      </div>
    </div>
  );
}

export default Office;
