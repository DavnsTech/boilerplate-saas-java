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

<h1 align="center">🚀 SaaS Boilerplate Java</h1>

<p align="center">
  <strong>Production-ready multi-tenant SaaS foundation</strong><br/>
  Skip months of boilerplate work and start building your product
</p>

<p align="center">
  <a href="#-features">Features</a> •
  <a href="#-quick-start">Quick Start</a> •
  <a href="#-tech-stack">Tech Stack</a> •
  <a href="#-project-structure">Structure</a> •
  <a href="#-deployment">Deployment</a> •
  <a href="#-contributing">Contributing</a>
</p>

---

## ✨ Features

| Category | Features |
|----------|----------|
| 🏢 **Multi-tenant** | Column isolation, tenant context, automatic filtering |
| 🔐 **Authentication** | JWT + httpOnly cookies, SSO per tenant (OIDC/SAML) |
| 👥 **Authorization** | 5-level RBAC (Super Admin → Tenant User) |
| 💳 **Payments** | Stripe subscriptions, webhooks, invoices |
| 🎛️ **Admin Panel** | Dashboard, tenant/user/module management |
| 🎨 **Theming** | Dark/light mode, custom themes per tenant |
| 🌍 **i18n** | French/English, easily extendable |
| 📧 **Email** | SMTP, Microsoft Graph API, Gmail API |
| 📱 **SMS** | Twilio integration |
| 💬 **Chat** | WebSocket real-time messaging |
| 🎫 **Support** | Ticket system |
| 📝 **CMS** | Page builder, landing editor |
| ⚖️ **Legal** | GDPR document generator |
| 📊 **Metrics** | Revenue, growth, plan distribution |
| 💾 **Backup** | Scheduled backups, restore |
| 📋 **Logs** | Centralized log viewer |
| 🔒 **Security** | AES encryption, rate limiting |

## 🎛 Tech Stack

| Layer | Technologies |
|-------|-------------|
| **Backend** | Java 21, Spring Boot 3.3, Maven, JPA/Hibernate |
| **Frontend** | React 18, TypeScript 5, Vite, Tailwind CSS |
| **State** | Zustand, React Query |
| **Database** | PostgreSQL, MySQL, H2 (dev) |
| **Cache** | Redis (optional) |
| **Payments** | Stripe |
| **Testing** | JUnit 5, Vitest, Playwright |
| **CI/CD** | GitHub Actions, Docker |

## 🚀 Quick Start

### Option 1: H2 Mode (Zero Config)

```bash
# Terminal 1 - Backend
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Terminal 2 - Frontend
cd frontend
npm install && npm run dev
```

🌐 Open http://localhost:5173 → Go to `/demo`

📧 **Demo credentials:** `super@admin.com` / `Demo@2024!`

### Option 2: Docker Mode

```bash
cd docker
docker compose -f docker-compose.dev.yml up -d
cd ../backend && mvn spring-boot:run
cd ../frontend && npm install && npm run dev
```

## 📁 Project Structure

```
├── backend/
│   └── src/main/java/com/saas/
│       ├── admin/          → Admin panel API
│       ├── auth/           → JWT, roles, permissions
│       ├── billing/        → Stripe integration
│       ├── chat/           → WebSocket messaging
│       ├── cms/            → Page management
│       ├── legal/          → GDPR generator
│       ├── module/         → Feature flags
│       ├── notification/   → Email & SMS
│       ├── sso/            → SSO per tenant
│       ├── tenant/         → Multi-tenant core
│       └── wiki/           → Wiki & notes
│
├── frontend/
│   └── src/
│       ├── api/            → API client
│       ├── components/     → UI components
│       ├── hooks/          → Custom hooks
│       ├── i18n/           → Translations
│       ├── pages/          → Routes
│       └── stores/         → Zustand stores
│
├── docker/                 → Docker configs
└── e2e/                    → Playwright tests
```

## 🌍 Environment Variables

| Variable | Description |
|----------|-------------|
| `SPRING_PROFILES_ACTIVE` | `h2`, `postgres`, `mysql` |
| `DATABASE_URL` | JDBC connection string |
| `JWT_SECRET` | JWT signing key |
| `STRIPE_SECRET_KEY` | Stripe API key |
| `ENCRYPTION_KEY` | AES key for SSO secrets |

## 🚢 Deployment

### Production

```bash
cd docker
cp env/app.env.example env/app.env
# Configure env/app.env
docker compose up -d
```

### High Availability

```bash
docker compose -f docker-compose.ha.yml up -d
```

## 🔌 API Endpoints

```
POST   /api/v1/auth/login          → Login
POST   /api/v1/auth/register       → Register
GET    /admin/stats                → Dashboard stats
GET    /admin/tenants              → List tenants
GET    /admin/users                → List users
PUT    /admin/modules/{code}/toggle → Toggle module
POST   /api/v1/billing/checkout    → Stripe checkout
```

## 🤝 Contributing

PRs welcome! See [CONTRIBUTING.md](CONTRIBUTING.md)

**Commit format:** Single short phrase, max 17 words

## 📜 License

GNU GPLv3 - See [LICENSE](LICENSE)

---

<p align="center">
  Built with ❤️ by <a href="https://davnstech.com"><strong>Davnstech.com</strong></a>
</p>

<p align="center">
  <sub>Questions? contact@davnstech.com</sub>
</p>
