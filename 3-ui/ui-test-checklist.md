# UI Test Checklist – Client Dashboard

## Automated Tests (Selenium + Pytest)

- [ ] **Rendering (UI-R01–R05):** All widgets present; correct name, account number and balance; balance read-only; correct button labels; status label text and colour for each state.
- [ ] **State-dependent buttons (UI-S01–S04):** Verified enables all actions; Suspended, Closed and Unverified allow View Statement only; inputs locked when not Verified; Transfer disabled when Suspended.
- [ ] **Input validation (UI-V01–V18, CSV-driven):** Empty, zero, negative, non-numeric and 3-decimal amounts rejected; 0.01 accepted; withdrawal = balance accepted, balance + 0.01 rejected; transfer limit $5,000 boundary; invalid or own target account rejected.
- [ ] **Event sequences (UI-E01–E05):** Deposit then withdraw updates balance; amount field cleared after success; error clears after a valid retry; statement lists transactions in order; empty statement message.
- [ ] **Robustness (UI-X01–X02):** Actions refused in Closed/Suspended even if a disabled button is re-enabled in DevTools; deposit works with the keyboard only.

## Manual Checks

- [ ] Status label is captioned "Status" and colour-coded.
- [ ] Balance shows currency symbol and two decimals.
- [ ] Disabled buttons look disabled and show a not-allowed cursor.
- [ ] Errors appear next to the faulty field and in the notification box.
- [ ] Success and error notifications are visually distinct.
- [ ] Tab order follows the visual order.
- [ ] Keyboard focus is visible on every control.
- [ ] Layout usable at phone width (~375 px).
- [ ] No stale notification after reloading.
- [ ] Labels and punctuation consistent across the screen.