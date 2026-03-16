<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react&logoColor=black" alt="React"/>
  <img src="https://img.shields.io/badge/TypeScript-5-3178C6?style=for-the-badge&logo=typescript&logoColor=white" alt="TypeScript"/>
  <img src="https://img.shields.io/badge/Tailwind-3-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white" alt="Tailwind"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/PostgreSQL-316192?style=flat-square&logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white" alt="Redis"/>
  <img src="https://img.shields.io/badge/Stripe-008CDD?style=flat-square&logo=stripe&logoColor=white" alt="Stripe"/>
  <img src="https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white" alt="Docker"/>
  <img src="https://img.shields.io/github/license/DavnsTech/boilerplate-saas-java?style=flat-square" alt="License"/>
</p>

<h1 align="center">SaaS Boilerplate Java</h1>

<p align="center">
  <strong>Production-ready multi-tenant B2B SaaS foundation</strong><br/>
  Skip months of boilerplate. Start building your product.
</p>

<p align="center">
  <a href="#features">Features</a> &middot;
  <a href="#tech-stack">Tech Stack</a> &middot;
  <a href="#quick-start">Quick Start</a> &middot;
  <a href="#project-structure">Structure</a> &middot;
  <a href="#environment-variables">Configuration</a> &middot;
  <a href="#deployment">Deployment</a> &middot;
  <a href="#security">Security</a> &middot;
  <a href="#contributing">Contributing</a>
</p>

---

## Preview

<p align="center">
  <img src="docs/screenshots/landing-page.png" alt="Landing Page" width="100%"/>
</p>

<p align="center">
  <img src="docs/screenshots/admin-panel.png" alt="Admin Dashboard" width="48%"/>
  <img src="docs/screenshots/admin-tenants.png" alt="Tenant Management" width="48%"/>
</p>

<p align="center">
  <img src="docs/screenshots/admin-modules.png" alt="Module Management" width="48%"/>
  <img src="docs/screenshots/login-page.png" alt="Login Page" width="48%"/>
</p>

---

## Features

| Category | Details |
|----------|---------|
| **Multi-tenant** | Column-based isolation, tenant context via ThreadLocal, automatic query filtering |
| **Authentication** | JWT (access + refresh) with httpOnly cookies, SSO per tenant (OIDC), account lockout |
| **Authorization** | 5-level RBAC: Super Admin, Staff Global, Tenant Admin, Tenant Staff, Tenant User |
| **Payments** | Stripe subscriptions, checkout sessions, billing portal, webhook handling, invoices |
| **Admin Panel** | Dashboard with KPIs, tenant/user/module/theme/translation management |
| **Theming** | Light/dark mode, custom color themes per tenant, Geist typography |
| **i18n** | English/French built-in, extendable via admin panel |
| **Notifications** | SMTP email with Thymeleaf templates, Twilio SMS |
| **Chat** | WebSocket real-time messaging with room support |
| **CMS** | Page builder with public/private pages |
| **Legal** | GDPR document generator |
| **Metrics** | Revenue tracking, tenant growth, plan distribution |
| **Backup** | Scheduled + manual backups with compression |
| **Logs** | Centralized log viewer with level filtering and stats |
| **Security** | AES-GCM encryption, Bucket4j rate limiting, BCrypt (12 rounds), CORS restrictions |
| **Audit** | AOP-based audit logging with retention cleanup |

## Tech Stack

| Layer | Technologies |
|-------|-------------|
| **Backend** | Java 21, Spring Boot 3.3, Spring Security, Spring Data JPA, Flyway, MapStruct |
| **Frontend** | React 18, TypeScript 5, Vite, Tailwind CSS, Lucide React |
| **State** | Zustand (client), React Query (server) |
| **Database** | PostgreSQL, MySQL, MariaDB, H2 (dev) |
| **Cache** | Caffeine (local), Redis (distributed, optional) |
| **Payments** | Stripe Java SDK |
| **Testing** | JUnit 5, TestContainers, Vitest, Testing Library |
| **Infra** | Docker, Docker Compose, Nginx |

## Quick Start

### Option 1: H2 Mode (zero config)

```bash
# Backend
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Frontend (separate terminal)
cd frontend
npm install && npm run dev
```

Open http://localhost:5173 and navigate to `/demo` for the admin panel.

**Demo credentials:** `super@admin.com` / `Demo@2024!`

### Option 2: Docker (PostgreSQL + Redis)

```bash
cd docker
cp .env.example .env   # Configure your secrets
docker compose -f docker-compose.dev.yml up -d

cd ../backend
mvn spring-boot:run

cd ../frontend
npm install && npm run dev
```

## Project Structure

```
backend/src/main/java/com/saas/
  admin/          Admin panel API (dashboard, themes, translations)
  auth/           JWT authentication, roles, permissions
  audit/          AOP-based audit logging
  backup/         Backup/restore with compression
  billing/        Stripe integration (checkout, webhooks, invoices)
  chat/           WebSocket real-time messaging
  cms/            Page management
  config/         Security, async, cache, WebSocket config
  core/           Base entities, exceptions, rate limiting
  jobs/           Scheduled tasks (cleanup)
  legal/          GDPR document generator
  logging/        Centralized log viewer
  metrics/        Dashboard KPIs
  module/         Feature flag system per tenant
  notification/   Email (SMTP) and SMS (Twilio)
  setup/          Initial setup controller
  sso/            SSO per tenant with AES-GCM encryption
  tenant/         Multi-tenant core (context, filter, resolver)
  wiki/           Knowledge base

frontend/src/
  api/            Axios client, auth and admin API
  components/     ThemeToggle, LanguageSwitcher, ProtectedRoute
  hooks/          useAuth (login, register, logout mutations)
  i18n/           i18next config, en.json, fr.json
  pages/          Public pages + admin panel views
  providers/      ThemeProvider (dynamic CSS variables)
  routes/         AppRoutes with lazy loading
  stores/         Zustand (auth, theme)

docker/
  Dockerfile.backend      Multi-stage Java build
  Dockerfile.frontend     Nginx static serving
  docker-compose.yml      Production setup
  docker-compose.dev.yml  Development (PostgreSQL + Redis)
  docker-compose.ha.yml   High availability
  .env.example            Required environment variables
```

## Environment Variables

All secrets must be set via environment variables. No defaults are provided for sensitive values.

| Variable | Required | Description |
|----------|----------|-------------|
| `SPRING_PROFILES_ACTIVE` | Yes | `h2`, `postgres`, `mysql`, or `mariadb` |
| `JWT_SECRET` | Yes | JWT signing key (minimum 32 characters) |
| `ENCRYPTION_KEY` | Yes | AES encryption key (minimum 32 characters) |
| `DB_HOST` | Production | Database host |
| `DB_PORT` | Production | Database port |
| `DB_NAME` | Production | Database name |
| `DB_USER` | Production | Database user |
| `DB_PASSWORD` | Production | Database password |
| `STRIPE_API_KEY` | Optional | Stripe secret API key |
| `STRIPE_WEBHOOK_SECRET` | Optional | Stripe webhook signing secret |
| `REDIS_HOST` | Optional | Redis host (default: localhost) |
| `CORS_ORIGINS` | Optional | Allowed origins (default: localhost:5173,localhost:3000) |
| `SMTP_HOST` | Optional | SMTP server host |
| `SMTP_USERNAME` | Optional | SMTP username |
| `SMTP_PASSWORD` | Optional | SMTP password |

See `docker/.env.example` for a complete list.

## Security

This boilerplate includes several security measures:

- **No hardcoded secrets** — all sensitive values require explicit env var configuration
- **JWT validation** — expired, malformed, and invalid signatures are logged separately
- **CORS** — restricted to specific allowed headers (no wildcards)
- **Rate limiting** — Bucket4j with Caffeine cache eviction (no memory leaks)
- **Encryption** — AES-256-GCM for SSO client secrets with fail-fast key validation
- **Account lockout** — after 5 failed login attempts (15 min cooldown)
- **Webhook verification** — Stripe events rejected if webhook secret is not configured
- **Audit logging** — AOP-based with batch cleanup job
- **Input validation** — Jakarta validation on all DTOs
- **Password hashing** — BCrypt with strength 12

## Deployment

### Production

```bash
cd docker
cp .env.example .env
# Edit .env with your production secrets
docker compose up -d
```

### High Availability

```bash
docker compose -f docker-compose.ha.yml up -d
```

## API Overview

```
Authentication
  POST  /api/v1/auth/login              Login
  POST  /api/v1/auth/register           Register
  POST  /api/v1/auth/refresh            Refresh token

Admin
  GET   /admin/stats                    Dashboard KPIs
  GET   /admin/tenants                  List tenants
  POST  /admin/tenants                  Create tenant
  GET   /admin/users                    List users
  PUT   /admin/modules/{code}/toggle    Toggle module

Billing
  POST  /api/v1/billing/checkout        Stripe checkout session
  POST  /api/v1/webhooks/stripe         Stripe webhook endpoint

Public
  GET   /api/health                     Health check
  GET   /api/v1/public/pages/{slug}     Public CMS page
```

## Contributing

PRs welcome.

**Commit rules:**
- Maximum 5 words
- No description body
- One logical change per commit

## License

GNU GPLv3 — See [LICENSE](LICENSE)

---

<p align="center">
  Built by <a href="https://davnstech.com"><strong>Davnstech.com</strong></a>
</p>

<p align="center">
  <sub>Questions? contact@davnstech.com</sub>
</p>
