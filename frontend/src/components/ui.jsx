import { Children, useEffect, useId, useRef, useState } from "react";
import { createPortal } from "react-dom";
import { avatarStyle, badgeClass, monogram } from "../utils";
import { Icon } from "../icons";

export function Avatar({ name, size = 36 }) {
  return (
    <span className="avatar" style={{ ...avatarStyle(name), width: size, height: size, fontSize: size * 0.34 }}>
      {monogram(name)}
    </span>
  );
}

export function Badge({ value }) {
  if (!value) return null;
  return <span className={`badge ${badgeClass(value)}`}>{value}</span>;
}

export function Modal({ title, onClose, children, wide }) {
  return (
    <div className="modal-back" onMouseDown={onClose}>
      <div className={`modal ${wide ? "wide" : ""}`} onMouseDown={(event) => event.stopPropagation()} role="dialog" aria-modal="true">
        <header className="modal-head">
          <h2>{title}</h2>
          <button className="icon-btn" onClick={onClose} aria-label="Close">
            <Icon name="close" />
          </button>
        </header>
        {children}
      </div>
    </div>
  );
}

export function Field({ label, children }) {
  return (
    <label className="field">
      <span>{label}</span>
      {children}
    </label>
  );
}

function readOptions(children) {
  const options = [];
  Children.forEach(children, (child) => {
    if (!child || child.type !== "option") return;
    const label = child.props.children ?? "";
    const value = child.props.value != null ? String(child.props.value) : String(label);
    options.push({ value, label: String(label) });
  });
  return options;
}

function menuBox(node) {
  const rect = node.getBoundingClientRect();
  const width = Math.max(rect.width, 180);
  const below = window.innerHeight - rect.bottom;
  const openUp = below < 180 && rect.top > below;
  return {
    top: openUp ? rect.top - 6 : rect.bottom + 6,
    left: Math.max(8, Math.min(rect.left, window.innerWidth - width - 8)),
    width,
    transform: openUp ? "translateY(-100%)" : "none",
  };
}

export function Select({ value, onChange, children, "aria-label": ariaLabel, required, id, disabled }) {
  const options = readOptions(children);
  const [open, setOpen] = useState(false);
  const [box, setBox] = useState(null);
  const rootRef = useRef(null);
  const menuRef = useRef(null);
  const listId = useId();
  const current = String(value ?? "");
  const selected = options.find((item) => item.value === current);

  useEffect(() => {
    if (!open) return undefined;
    function outside(event) {
      const target = event.target;
      if (rootRef.current?.contains(target) || menuRef.current?.contains(target)) return;
      setOpen(false);
    }
    function onKey(event) {
      if (event.key === "Escape") setOpen(false);
    }
    function reposition() {
      if (rootRef.current) setBox(menuBox(rootRef.current));
    }
    reposition();
    document.addEventListener("pointerdown", outside);
    document.addEventListener("keydown", onKey);
    window.addEventListener("resize", reposition);
    window.addEventListener("scroll", reposition, true);
    return () => {
      document.removeEventListener("pointerdown", outside);
      document.removeEventListener("keydown", onKey);
      window.removeEventListener("resize", reposition);
      window.removeEventListener("scroll", reposition, true);
    };
  }, [open]);

  function toggle() {
    if (disabled) return;
    if (open) {
      setOpen(false);
      return;
    }
    if (rootRef.current) setBox(menuBox(rootRef.current));
    setOpen(true);
  }

  function choose(next) {
    setOpen(false);
    if (next === current) return;
    onChange?.({ target: { value: next } });
  }

  return (
    <div className={`pick ${open ? "open" : ""}`} ref={rootRef}>
      <button
        type="button"
        className="pick-btn"
        id={id}
        aria-label={ariaLabel}
        aria-haspopup="listbox"
        aria-expanded={open}
        aria-controls={listId}
        disabled={disabled}
        onClick={toggle}
      >
        <span>{selected?.label ?? ""}</span>
        <Icon name="chevron" size={15} />
      </button>
      {required && (
        <input className="pick-required" tabIndex={-1} value={current} required onChange={() => {}} aria-hidden="true" />
      )}
      {open && box && createPortal(
        <ul
          className="pick-menu"
          id={listId}
          role="listbox"
          ref={menuRef}
          style={{ top: box.top, left: box.left, width: box.width, transform: box.transform }}
        >
          {options.map((item, index) => (
            <li key={`${index}-${item.value}`}>
              <button
                type="button"
                role="option"
                aria-selected={item.value === current}
                className={item.value === current ? "on" : ""}
                onClick={() => choose(item.value)}
              >
                {item.label}
              </button>
            </li>
          ))}
        </ul>,
        document.body,
      )}
    </div>
  );
}

export function Empty({ children }) {
  return <div className="empty">{children}</div>;
}

export function ErrorNote({ children }) {
  if (!children) return null;
  return <p className="error-note">{children}</p>;
}
