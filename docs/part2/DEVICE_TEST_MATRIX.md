# Vendie Part 2 — Physical Device & Accessibility QA Matrix

- **Screen Sizes:** Small phone (360dp), Standard phone (412dp), Large/Foldable (600dp+ rail adaptation).
- **Font & Display Scaling:** 1.0x, 1.3x, 1.5x with tabular numerals (`tnum`) preserved on financial totals.
- **Offline & Sync Resilience:** Airplane mode entry, queued mutations, duplicate idempotency keys, split Cash + M-Pesa checkout, export-gated deletion.
- **Accessibility:** TalkBack content descriptions, 48dp minimum touch targets, light/dark semantic contrast.