# Technical Plan — Checkpoint 02 (Core Flow)

## Architecture
- **Pattern:** Layered Spring Boot monolith (`controller` -> `service` -> `repository` -> PostgreSQL 16).
- **Rendering:** Server-side Thymeleaf templates sharing `templates/fragments/layout.html` + thin JSON endpoints (`/api/cart/**`) for AJAX cart interactions.
- **Security:** `SecurityConfig` keeps storefront/cart/checkout open to guests, protects `/account/**` & `/orders/**` for authenticated users, and restricts `/admin/**` to `ROLE_ADMIN`. CSRF remains enabled; layout exposes `_csrf` meta tags for `fetch()`.

## User Flows

```mermaid
flowchart TD
    A[Visitor lands on /] --> B[Browse /products, search, filter, sort]
    B --> C[View /products/slug + pick size S/M/L/XL]
    C --> D[AJAX Add to Cart /api/cart/add]
    D --> E{Logged in?}
    E -- No (Guest) --> F[Cart uses guestPrice via PricingService]
    E -- Yes (Member) --> G[Cart uses memberPrice via PricingService]
    F --> H[Checkout /checkout - enter shipping info]
    G --> H2[Checkout /checkout - prefilled from User]
    H --> I[POST /checkout - validate stock, decrement, save Order]
    H2 --> I
    I --> J[Order Confirmation /checkout/confirmation/ref]
    J --> K{Member?}
    K -- Yes --> L[View in /account/orders]
    K -- No --> M[Done]

    N[Admin logs in /login] --> O[Admin Dashboard /admin]
    O --> P[Manage Categories /admin/categories]
    O --> Q[Manage Products /admin/products]
    O --> R[View Orders /admin/orders]
```

## Components to Add / Extend

### Services (`com.triplet.shop.service`)
| Service | Responsibility |
| --- | --- |
| `ProductService` | Active catalog search/filter/sort, slug lookup, admin CRUD, delete guard (`orderItemRepository.existsByProductId`). |
| `CategoryService` | List/CRUD, slug uniqueness check, delete guard (`productRepository.existsByCategoryId`). |
| `CartService` (extend) | Key by `(productId, size)` + stock validation helper + resolve cart view DTOs via `PricingService`. |
| `OrderService` | `@Transactional` checkout (guest or member): validate active products & stock, compute subtotal/deliveryFee/total via `PricingService`, generate unique `reference`, decrement `Product.stock`, snapshot `OrderItem`, clear cart. |
| `UserService` | Customer registration (unique email check, BCrypt encode, `Role.CUSTOMER`), profile update. |

### Controllers & Endpoints

#### Storefront & AJAX (`controller/shop`)
| Route | Method | Controller | Auth | Response / Template |
| --- | --- | --- | --- | --- |
| `/` | GET | `HomeController` (extend) | Public | `shop/home.html` |
| `/products` | GET | `ProductController` | Public | `shop/products.html` (query: `q`, `category`, `minPrice`, `maxPrice`, `sort`) |
| `/products/{slug}` | GET | `ProductController` | Public | `shop/product-detail.html` |
| `/cart` | GET | `CartController` | Public | `shop/cart.html` |
| `/api/cart/add` | POST | `CartApiController` | Public | JSON `{success, message, cartCount, subtotal}` |
| `/api/cart/update` | POST | `CartApiController` | Public | JSON `{success, message, cartCount, subtotal, lineTotal}` |
| `/api/cart/remove` | POST | `CartApiController` | Public | JSON `{success, cartCount, subtotal}` |
| `/checkout` | GET / POST | `CheckoutController` | Public | `shop/checkout.html` -> redirect `/checkout/confirmation/{ref}` |
| `/checkout/confirmation/{ref}` | GET | `CheckoutController` | Public | `shop/order-confirmation.html` |

#### Customer Account (`controller/shop`)
| Route | Method | Controller | Auth | Response / Template |
| --- | --- | --- | --- | --- |
| `/register` | GET / POST | `AuthController` | Public | `shop/register.html` -> redirect `/login?registered` |
| `/account/profile` | GET / POST | `AccountController` | Auth | `shop/profile.html` |
| `/account/orders` | GET | `AccountController` | Auth | `shop/orders.html` |
| `/account/orders/{ref}` | GET | `AccountController` | Auth | `shop/order-detail.html` |

#### Admin (`controller/admin`)
| Route | Method | Controller | Auth | Response / Template |
| --- | --- | --- | --- | --- |
| `/admin` | GET | `AdminDashboardController` (extend) | ADMIN | `admin/dashboard.html` (KPI counts) |
| `/admin/categories` | GET / POST | `AdminCategoryController` | ADMIN | `admin/categories.html` (+ edit/delete endpoints) |
| `/admin/products` | GET / POST | `AdminProductController` | ADMIN | `admin/products.html`, `admin/product-form.html` (+ edit/delete/toggle) |
| `/admin/orders` | GET | `AdminOrderController` | ADMIN | `admin/orders.html` |
| `/admin/orders/{id}` | GET | `AdminOrderController` | ADMIN | `admin/order-detail.html` |

## Key Implementation Details
- **Delivery Fee:** Simple constant in `OrderService` (e.g., `30,000 VND`, free for subtotal >= `500,000 VND`).
- **Global Navbar Cart Count:** Small `@ControllerAdvice` (`GlobalModelAttributes`) exposing `cartCount` and `isMember` to `fragments/layout.html`.
- **CSRF for AJAX:** Add `<meta name="_csrf" ...>` and `<meta name="_csrf_header" ...>` in `layout.html`; `static/js/cart.js` reads them on every `fetch(..., { method: 'POST' })`.
- **Tests (`src/test/java`):** JUnit 5 unit tests for `PricingService`, `CartService`, and `OrderService` (Mockito repositories).
