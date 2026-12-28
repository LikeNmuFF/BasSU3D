# Agent.md — AGY Orchestrator Specification for DormEase

## 1. Project Overview

* **System Name:** DormEase: Boarding House & Dormitory Management System

* **Tier:** Mid-Level Pure Java Desktop Application (6 interconnected modules)

* **Target Audience:** Boarding house administrators (owners/managers) and caretakers

* **Core Rule:** Strict **Pure Java Standard Edition (Java SE)** only. No external JARs, Maven/Gradle third-party libraries, web frameworks, or external database servers. The entire project must compile with `javac` and run with `java` using only the standard JDK.

* **Explainability Mandate:** Code must stay clean, modular, and readable so every group member can clearly explain their assigned module during a live defense.

## 2. AGY Orchestrator Role & Required Skills

The **AGY Orchestrator** acts as the lead technical coordinator and quality gatekeeper. Before approving any task, module, or pull of work, the orchestrator must invoke and enforce the following skills:

| Skill | Orchestrator Responsibility | When to Invoke | 
| ----- | ----- | ----- | 
| `/superpowers` | Structured task breakdown, step-by-step execution planning, root-cause debugging, and strict completion verification before marking any milestone done. | At the start of every module, during bug triage, and before closing any phase. | 
| `/ponytail` | Codebase hygiene, pure Java constraint auditing (blocking unrequested dependencies or over-engineered abstractions), clean layered MVC boundaries, and defense-friendly readability. | After every module implementation and during refactoring passes. | 
| `/uiuxpromax` | Desktop Swing UI/UX design quality: clean spacing, consistent typography, clear visual hierarchy, aligned forms and `JTable` views, readable status indicators, and screenshot-ready layouts. | Before finalizing any Swing screen (`view/`), dialog, dashboard card, or receipt preview. | 

### Orchestrator Operating Rules

1. **Plan First (`/superpowers`):** Break each module into small, verifiable subtasks (`model` -> `repository` -> `service` -> `controller` -> `view`) before writing code.

2. **Audit Constraints (`/ponytail`):** Reject any code that imports non-JDK packages, mixes business logic directly inside Swing action listeners, or leaves stubbed/non-functional buttons.

3. **Polish Every Screen (`/uiuxpromax`):** Verify that every Swing panel uses proper layout managers (`BorderLayout`, `GridBagLayout`, `GridLayout`, `BoxLayout`), avoids absolute `null`-layout overlap, keeps consistent padding, and renders cleanly at standard desktop resolutions for documentation screenshots.

4. **No Hallucination:** Never claim a feature compiles, persists, or passes testing until `javac` compilation and live execution checks confirm it. Never fabricate screenshots or test outputs.

## 3. Pure Java Technical Architecture

Use a clean layered MVC package layout under `src/com/dormease/`:

```
DormEase/
├── Agent.md
├── src/
│   └── com/
│       └── dormease/
│           ├── Main.java
│           ├── model/         # User, Room, Tenant, Bill, MaintenanceTicket, PaymentReceipt
│           ├── repository/    # Local UTF-8 CSV/text file persistence (java.nio.file)
│           ├── service/       # AuthService, RoomService, TenantService, BillingService, MaintenanceService, ReportService
│           ├── controller/    # Connects Swing views to services and handles validation
│           ├── view/          # LoginFrame, MainFrame, DashboardPanel, RoomPanel, TenantPanel, BillingPanel, MaintenancePanel, ReceiptDialog
│           └── util/          # PasswordUtil (SHA-256), DateUtil (java.time), CsvUtil, ReceiptPrinter
├── data/                      # Runtime local storage (users.csv, rooms.csv, tenants.csv, bills.csv, tickets.csv)
├── screenshots/               # Actual captured PNGs (Figures 1-6) for PDF documentation
└── docs/                      # DormEase_Documentation.pdf and demo notes

```

### Approved Java SE Standard Packages

| Component | Allowed JDK Packages | Purpose | 
| ----- | ----- | ----- | 
| Desktop GUI | `javax.swing`, `java.awt`, `java.awt.event` | Windows, tabs/sidebar navigation, `JTable`, forms, modal dialogs, listeners | 
| Date & Late Fee Logic | `java.time`, `java.time.temporal` | Lease periods, billing dates, overdue days via `LocalDate` and `ChronoUnit` | 
| Local Persistence | `java.nio.file`, `java.io` | UTF-8 CSV/text persistence, safe file writing, local data backups | 
| Password Security | `java.security` | One-way SHA-256 password hashing via `MessageDigest` | 
| Receipt Printing | `java.awt.print` | Printable receipt preview and local/virtual PDF printing | 

## 4. Module Implementation & Verification Matrix

The AGY Orchestrator must verify all six modules against the exact specifications in `DormEase_Documentation.pdf`:

| Module | Required Functionality | Role Rules (Admin vs. Caretaker) | Required Verification Check | 
| ----- | ----- | ----- | ----- | 
| **1. Authentication & RBAC** | Login screen, SHA-256 password verification, session role tracking, invalid-login error handling | Admin: full access + user/rate settings. Caretaker: operational access only; settings locked. | Confirm plaintext passwords are never stored; confirm Caretaker cannot access rate/user settings. | 
| **2. Room & Bed Allocation** | CRUD rooms (room no., floor, type: Single/Double/Bed-Spacer, capacity, rate, status) | Admin: create/edit/deactivate rooms. Caretaker: view occupancy and assign available beds. | Confirm assigning a tenant decrements open slots and auto-updates status (`Available` / `Partially Occupied` / `Full`). | 
| **3. Tenant Registry & Contracts** | Tenant profiles, emergency contacts, assigned room/bed, move-in/end dates, deposit, instant search/filter | Admin: full CRUD, renew, terminate, archive. Caretaker: register tenants, update contact info, view contracts. | Confirm expiring contracts highlight via `LocalDate` and moving out frees the room slot immediately. | 
| **4. Rent, Utility & Late Fee Billing** | Monthly bill generation (base rent + electricity + water + overdue penalty), status (`Unpaid`, `Partially Paid`, `Paid`) | Admin: generate bills, record payments, adjust/waive late fees. Caretaker: generate bills, record payments, print receipts. | Confirm overdue days compute accurately with `ChronoUnit.DAYS.between()` and partial/full payments update balances. | 
| **5. Maintenance Request Tracker** | Log room repair tickets (room, tenant, category, priority: Low/Medium/High, notes, status: `Open` -> `In Progress` -> `Resolved`) | Admin: full management + cost review. Caretaker: log tickets and update progress to `Resolved`. | Confirm filtering by Open/High priority works and status transitions persist across restarts. | 
| **6. Dashboard, Search & Receipts** | Summary KPIs (total rooms, occupied/available beds, active tenants, open tickets, monthly collections, balances), receipt preview/print, CSV export | Admin: full financial dashboard + CSV export. Caretaker: occupancy summary + daily payment totals. | Confirm KPIs recalculate live after every transaction and receipts format cleanly for preview/print. | 

## 5. AGY Orchestrator Quality Gates

Before signing off on any build, the AGY Orchestrator runs four sequential gates:

### Gate 1 — Pure Java Compilation Gate (`/ponytail`)

* \[ \] Zero third-party imports anywhere under `src/`.

* \[ \] Compiles cleanly from project root with `javac -d bin (all .java files)` with zero errors.

* \[ \] Clean MVC separation: no file I/O or billing math buried inside `view/` classes.

### Gate 2 — Functional & Data Persistence Gate (`/superpowers`)

* \[ \] All 6 modules execute end-to-end with realistic sample data (and clean empty-state handling).

* \[ \] Creating, editing, or paying records writes to `data/` and reloads identically after closing and relaunching the app.

* \[ \] Input validation blocks empty required fields, negative rates/payments, and over-capacity room assignments.

### Gate 3 — UI/UX & Screenshot Readiness Gate (`/uiuxpromax`)

* \[ \] Every screen has clean margins, legible fonts, aligned labels/inputs, and non-truncated table headers.

* \[ \] Visual hierarchy distinguishes primary actions, secondary actions, and status badges (`Available`, `Full`, `Paid`, `Unpaid`, `High`).

* \[ \] All 6 required actual screenshots are captured into `screenshots/` to replace the placeholders in `DormEase_Documentation.pdf`:

  1. `01_login.png` — Login & Role-Based Authentication Screen

  2. `02_dashboard.png` — Main Operational Dashboard

  3. `03_rooms.png` — Room & Bed Allocation Module

  4. `04_tenants.png` — Tenant Registry & Contract Management Screen

  5. `05_billing.png` — Monthly Rent, Utility Billing & Late Fee Calculator

  6. `06_maintenance_receipt.png` — Maintenance Request Tracker & Printable Receipt Preview

### Gate 4 — Documentation & Video Demo Sync Gate (`/superpowers`)

* \[ \] Live system behavior matches every claim in `DormEase_Documentation.pdf` (no undocumented features or missing promised features).

* \[ \] Walkthrough recording follows the 6-scene sequence in Table 3 of `DormEase_Documentation.pdf` (0:00–5:00): Build & Login -> Dashboard & Rooms -> Tenant & Contract -> Billing & Receipts -> Maintenance Log -> Role Access & Wrap-Up.

* \[ \] Final PDF is updated with the actual screenshots and video link/filename before submission.
