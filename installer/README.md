# Installer

Scripts to set up the SaaS Boilerplate.

## Usage

### Linux/macOS

```bash
chmod +x install.sh
./install.sh
```

### Windows

```powershell
.\install.ps1
```

## What it does

1. Checks prerequisites (Java, Node, Docker)
2. Prompts for configuration (database, domain, etc.)
3. Generates `.env` files
4. Starts Docker containers
5. Runs database migrations
6. Creates initial super admin

