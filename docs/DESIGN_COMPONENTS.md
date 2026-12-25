# Vendie Design Components & Tokens

## Spacing Scale
- \4.dp\ — micro spacing
- \8.dp\ — compact spacing
- \12.dp\ — small component spacing
- \16.dp\ — standard screen padding
- \20.dp\ — section spacing
- \24.dp\ — large separation
- \32.dp\ — major section separation

## Palette (Emerald / Amber Fintech)
- Primary: \#0F5C4A\ (EmeraldPrimary)
- Accent: \#D97706\ (AmberAccent)
- Canvas: \#F3F5F7\ (SlateBg)
- Surface: \#FFFFFF\ (White cards)

## Reusable Component Checklist
- Buttons (Primary, Secondary, Text), Input Fields, Amount Inputs, Filter Chips
- Elevated Cards (\16.dp\–\24.dp\), Status Badges (Emerald/Amber/Danger soft pills)
- Status Banners (Success/Error with dismiss), Empty State Cards, Alert Dialogs
- Bottom Navigation Bar (5 destinations), Minimum touch target \48.dp\
"@

# 2. Keep CHANGELOG & KNOWN_ISSUES accurate to Room v6
Write-Utf8NoBom "C:\AndroidProjects\Vendie\docs\CHANGELOG.md" @"
# Changelog

- **v0.1.0-mvp (4fac4d7):** Auth, multi-business scoping, catalog & stock movements, sales/expenses/credit ledger, KPIs/CSV, team roles, Emerald/Amber UI, README.
- **v0.2.0-foundation (3b23cb3):** Fixed MIGRATION_2_3 to include stock_movements; added initial 12 master docs.
- **v0.3.0-run-sync-grow:** Room v5 (customers, suppliers, payments, MIGRATION_4_5), DirectoryScreen & DirectoryViewModel, ReversalHelper, Room v6 (sync_operations, audit_events, MIGRATION_5_6), VendieCoach deterministic engine, VendieDesignTokens, and completed 15/15 master docs.