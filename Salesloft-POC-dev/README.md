# VIS-1028 Roster Management System

PostgreSQL schema implementation for shift assignment CRUD and weekly roster storage.

## Prerequisites

- Java 17+
- Maven 3.8+
- Docker and Docker Compose
- PostgreSQL 15+ (if running manually)

## Quick Start

### Option 1 - Docker (Recommended)

```bash
git clone <repo-url>
cd VIS-1028
cp .env.example .env
```

Fill in the values marked `REQUIRED` in `.env` (database password, `JWT_SECRET`,
Azure OpenAI key), then:

```bash
docker compose up -d --build
```

Services will be available at:
- Frontend: http://localhost:3000 (proxies `/api/` to the backend)
- Backend API: http://localhost:8080
- Agents service: http://localhost:8000
- PostgreSQL: localhost:5432

Flyway applies migrations `V1..V22` automatically on backend startup — there is no
manual schema import step. Watch it with `docker compose logs -f backend`.

Backend, agents and Postgres bind to `127.0.0.1` only. The frontend is the sole
publicly-published service.

#### Demo accounts

`SEED_DEMO_DATA` defaults to `false`. Set it to `true` in `.env` to have Flyway seed
`manager1` / `staff1` with password `Password123!`. **Never enable it on a deployed
environment** — the credentials are public. Create real accounts via
`POST /api/v1/auth/signup` instead.

### Option 2 - Manual Setup

#### Backend Setup

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

The backend will run on http://localhost:8080

## Running Tests

### Backend Tests

```bash
cd backend
mvn test
```

## Deployment

Two supported paths. Both use the same images and the same environment contract;
they differ only in who builds and who delivers secrets.

### Path A — Manual VM deploy

Builds on the box from source using `docker-compose.yml`.

Requirements: Linux host with Docker + Compose v2, **at least 4 GB RAM** (the Maven
stage of `backend/Dockerfile` will OOM on a t3.micro), ports 22/80 open.

```bash
git clone <repo-url> && cd Salesloft-POC
cp .env.example .env

# Fill in .env, and for a public host also set:
#   FRONTEND_PORT=80
#   SEED_DEMO_DATA=false
#   JWT_SECRET=$(openssl rand -base64 48)

docker compose up -d --build
docker compose ps
```

The app is then on `http://<host>/`. For HTTPS, run
`sudo scripts/setup_apache_proxy.sh <domain> <email>` and set
`FRONTEND_PORT=127.0.0.1:8081` so Apache owns :80/:443.

### Path B — AWS pipeline (CodeBuild → ECR → CodeDeploy → EC2)

Uses `docker-compose.prod.yml`, which pulls pre-built images and expects an
**external RDS database** (there is no `db` service in it).

**One-time setup:**

```bash
# 1. ECR repositories
for r in salesloft-frontend salesloft-backend salesloft-agents; do
  aws ecr create-repository --repository-name $r --region eu-north-1 \
    --image-scanning-configuration scanOnPush=true
done

# 2. Secrets in SSM Parameter Store (read at deploy time by the instance role)
for p in db_url db_username db_password jwt_secret security_password \
         azure_openai_api_key azure_openai_endpoint; do
  aws ssm put-parameter --region eu-north-1 --name "/salesloft/prod/$p" \
    --type SecureString --value "<value>" --overwrite
done
```

**EC2 instance** (Amazon Linux 2023, t3.small+ is enough since CodeBuild does the building):

```bash
sudo dnf install -y docker ruby wget
sudo systemctl enable --now docker
sudo usermod -aG docker ec2-user
sudo mkdir -p /usr/local/lib/docker/cli-plugins
sudo curl -SL https://github.com/docker/compose/releases/latest/download/docker-compose-linux-x86_64 \
  -o /usr/local/lib/docker/cli-plugins/docker-compose
sudo chmod +x /usr/local/lib/docker/cli-plugins/docker-compose
wget https://aws-codedeploy-eu-north-1.s3.eu-north-1.amazonaws.com/latest/install
chmod +x install && sudo ./install auto && sudo systemctl enable --now codedeploy-agent
```

**IAM:**

| Role | Needs |
|---|---|
| EC2 instance role | `AmazonEC2ContainerRegistryReadOnly`, `AmazonS3ReadOnlyAccess`, `AmazonSSMManagedInstanceCore`, plus `ssm:GetParameter` on `/salesloft/prod/*` and `kms:Decrypt` |
| CodeBuild role | ECR push (`GetAuthorizationToken`, `BatchCheckLayerAvailability`, `InitiateLayerUpload`, `UploadLayerPart`, `CompleteLayerUpload`, `PutImage`) + CloudWatch Logs |

The CodeBuild project must have **`privilegedMode: true`** — `docker build` fails without it.

**Deploy lifecycle** (`appspec.yml`):

| Hook | Script | Does |
|---|---|---|
| `ApplicationStop` | `scripts/stop_app.sh` | `compose down` (skipped on first deploy) |
| `AfterInstall` | `scripts/deploy.sh` | fetch secrets → ECR login → `pull` → `up -d` |
| `ValidateService` | `scripts/health_check.sh` | polls container health, fails the deploy if unhealthy |

`scripts/fetch_secrets.sh` regenerates `/home/ec2-user/app/.env` from SSM on every
deploy — do not hand-edit that file, it is overwritten.

## Environment Variables

- `SPRING_DATASOURCE_URL` - PostgreSQL connection URL (e.g., jdbc:postgresql://localhost:5432/vis_roster)
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password
- `POSTGRES_USER` - PostgreSQL user for Docker setup
- `POSTGRES_PASSWORD` - PostgreSQL password for Docker setup
- `POSTGRES_DB` - PostgreSQL database name
- `POSTGRES_PORT` - PostgreSQL port (default: 5432)

## Database Schema

This ticket implements the following tables:

### shift_assignments
Stores individual shift assignments for staff members with overlap validation support.

### weekly_rosters
Stores weekly roster metadata with draft/published lifecycle support.

### roster_shift_assignments
Junction table linking weekly rosters to their shift assignments.

## API Endpoints

No HTTP endpoints in this schema-only ticket. Persistence layer only (entities, repositories, migration).
