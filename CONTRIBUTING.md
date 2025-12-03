# Contributing

## Before You Start

1. Fork the repository
2. Create a feature branch from `develop`
3. Follow the coding standards below

## Commit Rules

- **Max 17 words** per commit message
- Short, keyword-style messages
- Examples:
  - `feat: add tenant creation endpoint`
  - `fix: resolve JWT refresh token issue`
  - `refactor: simplify rate limiting logic`

## Branch Naming

- `feat/short-description`
- `fix/issue-number-description`
- `refactor/what-changed`

## Pull Request Process

1. Update tests if needed
2. Ensure CI passes
3. Request review from maintainers
4. Squash commits before merge

## Code Standards

### Backend (Java)
- Follow existing package structure
- Use MapStruct for DTOs
- No business logic in controllers
- Always handle exceptions (CATCH not CRASH)

### Frontend (React)
- No `useEffect` for data fetching (use React Query)
- All text must use i18n
- TypeScript strict mode
- Components in PascalCase

## Questions?

Open an issue or contact contact@davnstech.com

