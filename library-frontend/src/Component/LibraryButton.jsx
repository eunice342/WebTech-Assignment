function LibraryButton({ buttonLabel, buttonAction, type = "button", variant = "primary", disabled = false }) {
  return (
    <button
      type={type}
      className={`lib-btn lib-btn-${variant}`}
      onClick={buttonAction}
      disabled={disabled}
    >
      {buttonLabel}
    </button>
  );
}

export default LibraryButton;
