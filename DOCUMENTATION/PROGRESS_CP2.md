# Progress Note — Checkpoint 02 (Core Flow)

**Team:** Triple T · **Scope:** `specs/002-checkpoint2-core-flow/`

## Completed in CP2
| Area | What works | Owner |
|---|---|---|
| Browsing | Home, catalog (category filter, keyword search, price range, sort), product detail with size selector, stock, guest vs member price | Backend + Frontend (Customer) |
| Guest purchase | Session cart keyed by product + size, edit/remove, checkout, stock check and decrement, simulated payment, confirmation page | Backend + Frontend (Customer) |
| AJAX | Add/update/remove cart via `/api/cart/*` with CSRF header; badge and totals update without reload | Backend + Frontend (Customer) |
| Accounts | Register, login, profile update, order history and order detail; member price follows the user from product page to checkout | Backend + Frontend (Accounts) |
| Admin | Sidebar layout, dashboard counts, category CRUD (blocked when it has products), product CRUD with image upload and show/hide, order list and detail | Backend + Frontend (Admin) |
| Responsive UI | Customer, account and admin pages designed for desktop and mobile (<= 768px); tables turn into cards, admin sidebar becomes a slide-in menu | Frontend |
| Data | `DATABASE/schema.sql`, `DATABASE/sample-database-data.sql`, `DataSeeder` | Backend |
| Tests | `PricingService`, `CartService`, `OrderService` unit tests | Backend |
| QA docs | 15 new test cases (TC-006 to TC-020) in `DOCUMENTATION/TEST_CASES.xlsx`, each with an empty proof sheet for screenshots | Frontend (Admin/Accounts) |

## Deferred to CP3
- Coupon apply/validation at checkout and admin coupon CRUD
- Admin order status update and stock restore on cancel (TC-005)
- Sales/revenue report
- Docker image for the app, full execution of `TEST_CASES.xlsx`, final report, demo video

## Known limits / notes
- Registration errors redirect back to an empty form (the controller does not keep the typed values).
- Product and order lists are filtered in the browser only; server-side filtering is a CP3 item.
- Test cases are written but **not yet executed**; status stays `Not Run` until the team runs the walkthrough on the integrated `develop` branch.
