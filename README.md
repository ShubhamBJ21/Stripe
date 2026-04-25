# 🚀 Stripe Payment Backend

Production-grade Stripe payment system built with **Spring Boot 4.0.5**, **Java 21**, and **PostgreSQL**.

---

## 📐 Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        REST Controllers                         │
│  CustomerController │ PaymentController │ SubscriptionController │
│  OrderController    │ ProductController │ RefundController       │
│  PriceController    │ WebhookController │                        │
└──────────────────────────┬──────────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────────┐
│                        Service Layer                            │
│  CustomerService │ PaymentService │ SubscriptionService          │
│  OrderService    │ ProductService │ RefundService                │
│  PriceService    │ WebhookService │                              │
└──────────────────────────┬──────────────────────────────────────┘
                           │
              ┌────────────┼────────────┐
              ▼                         ▼
┌──────────────────────┐  ┌──────────────────────┐
│   JPA Repositories   │  │   Stripe Java SDK    │
│   (PostgreSQL DB)    │  │   (External API)     │
└──────────────────────┘  └──────────────────────┘
```

### Package-by-Feature Structure
```
com.saas.stripe/
├── config/          → Stripe API key initialization
├── common/          → ApiResponse, GlobalExceptionHandler
├── customer/        → Customer CRUD (Stripe + DB)
├── order/           → Local order management
├── payment/         → PaymentIntent lifecycle
├── product/         → Stripe product creation
├── price/           → Recurring price creation
├── subscription/    → Full subscription lifecycle
├── refund/          → Full & partial refunds
└── webhook/         → Webhook verification & processing
```

---

## 💳 Payment Flow

```
Client                    Backend                   Stripe
  │                         │                         │
  │  POST /customers        │                         │
  │────────────────────────>│  Customer.create()      │
  │                         │────────────────────────>│
  │                         │<────────────────────────│
  │  POST /payments/intent  │                         │
  │────────────────────────>│  PaymentIntent.create() │
  │  (client_secret)        │────────────────────────>│
  │<────────────────────────│<────────────────────────│
  │                         │                         │
  │  (Frontend confirms     │                         │
  │   via Stripe.js)        │                         │
  │                         │                         │
  │                         │  POST /webhooks/stripe  │
  │                         │<────────────────────────│
  │                         │  (payment_intent.       │
  │                         │   succeeded)            │
  │                         │  → Update DB status     │
  │                         │                         │
```

> ⚠️ **Source of Truth**: The system relies on **Stripe webhooks** as the source of truth to ensure **eventual consistency**. Never trust frontend payment success — always wait for the webhook confirmation.

---

## 🔧 Setup

### Prerequisites
- Java 21+
- PostgreSQL 15+
- Stripe account (test mode)

### 1. Create Database
```sql
CREATE DATABASE stripe_db;
```

### 2. Configure Environment Variables
```bash
export STRIPE_SECRET_KEY=sk_test_...
export STRIPE_PUBLISHABLE_KEY=pk_test_...
export STRIPE_WEBHOOK_SECRET=whsec_...
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
```

### 3. Run
```bash
./mvnw spring-boot:run
```

### 4. Test Webhooks Locally (Stripe CLI)
```bash
stripe listen --forward-to localhost:8080/api/webhooks/stripe
```

---

## 📦 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/customers` | Create Stripe customer |
| GET | `/api/customers/{id}` | Get customer by ID |
| POST | `/api/orders` | Create local order |
| GET | `/api/orders/{id}` | Get order by ID |
| POST | `/api/payments/create-intent` | Create PaymentIntent |
| POST | `/api/payments/confirm` | Confirm payment |
| GET | `/api/payments/{paymentIntentId}` | Get payment details |
| POST | `/api/products` | Create Stripe product |
| POST | `/api/prices` | Create recurring price |
| POST | `/api/subscriptions` | Create subscription |
| GET | `/api/subscriptions/{id}` | Get subscription |
| POST | `/api/subscriptions/{id}/cancel` | Cancel subscription |
| PUT | `/api/subscriptions/{id}` | Upgrade/downgrade |
| POST | `/api/refunds` | Create refund (full/partial) |
| POST | `/api/webhooks/stripe` | Receive Stripe webhooks |

---

## 🛡️ Webhook Idempotency

- Each webhook event's `event_id` is stored in `webhook_events` table
- Duplicate events are detected and skipped
- Failed processing retries up to 3 times
- Raw payload is stored for debugging

### Handled Event Types
- `payment_intent.succeeded`
- `payment_intent.payment_failed`
- `invoice.paid`
- `invoice.payment_failed`
- `customer.subscription.updated`
- `customer.subscription.deleted`

---

## 🗄️ Database Tables

- **customers** — Local mirror of Stripe customers
- **orders** — Application orders
- **payments** — PaymentIntent tracking
- **products** — Stripe products
- **subscriptions** — Subscription lifecycle
- **webhook_events** — Idempotent event log

---

## 🧪 Testing Flow (Postman)

1. **Create Customer** → `POST /api/customers`
2. **Create Product** → `POST /api/products`
3. **Create Price** → `POST /api/prices`
4. **Create Subscription** → `POST /api/subscriptions`
5. **Create PaymentIntent** → `POST /api/payments/create-intent`
6. **Confirm Payment** → `POST /api/payments/confirm`
7. **Create Refund** → `POST /api/refunds`
8. **Check Webhook Events** → Verify via DB or Stripe Dashboard
