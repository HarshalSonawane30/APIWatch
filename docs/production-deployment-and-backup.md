# APIWatch deployment and Oracle backup runbook

## Frontend build

Copy `apiwatch-frontend/.env.production.example` to `.env.production` and set
`VITE_API_BASE_URL` to the public HTTPS backend URL. Vite embeds this value in
the browser bundle, so it must contain no credentials or other secrets.

From `apiwatch-frontend`, run:

```powershell
npm ci
npm run build
```

The deployable static files are written to `apiwatch-frontend/dist`.

## Backend production environment

Run the backend with the `prod` Spring profile and configure these values in
the hosting platform's secret/environment settings:

| Variable | Value |
| --- | --- |
| `DB_URL` | JDBC URL for the hosted Oracle database |
| `DB_USERNAME` | Application schema user |
| `DB_PASSWORD` | Application schema password |
| `JWT_SECRET` | Strong signing secret, at least 256 bits |
| `APIWATCH_ENCRYPTION_KEY` | Stable Base64 encoded 32-byte AES key |
| `MAIL_USERNAME` | SMTP account, if email alerts are enabled |
| `MAIL_PASSWORD` | SMTP credential/app password, if email alerts are enabled |
| `CORS_ALLOWED_ORIGINS` | Exact frontend origin, e.g. `https://app.example.com` |

The production profile validates the existing schema (`ddl-auto=validate`) and
does not expose detailed actuator health information. Apply database migrations
before deploying entity changes. A cloud backend should use a hosted database;
do not expose a development Oracle XE instance directly to the public internet.

## Oracle Data Pump backup and restore drill

Data Pump requires Oracle utilities, a database directory object, and suitable
privileges. A database administrator must prepare a directory object that
points to a protected server-side backup directory and grant the required
access to the schema operator. The dump file is created on the database host,
not in the current PowerShell directory. Store copies outside the database
host and outside this repository, with encryption and retention appropriate to
the data.

Example schema export (PowerShell; connect using a password prompt):

```powershell
expdp APIWATCH@localhost:1521/XE `
  DIRECTORY=DATA_PUMP_DIR `
  DUMPFILE=apiwatch_%U.dmp `
  LOGFILE=apiwatch_export.log `
  SCHEMAS=APIWATCH `
  FLASHBACK_TIME=SYSTIMESTAMP
```

Review the export log and verify the dump file exists and has a plausible size.
Do not mark the backup complete based only on the command exit code.

For a restore drill, prepare a separate empty test schema and tablespace first,
then remap the source schema. Never run a restore over the live `APIWATCH`
schema as a verification step.

```powershell
impdp SYSTEM@localhost:1521/XE `
  DIRECTORY=DATA_PUMP_DIR `
  DUMPFILE=apiwatch_%U.dmp `
  LOGFILE=apiwatch_restore_test.log `
  REMAP_SCHEMA=APIWATCH:APIWATCH_TEST
```

Check the import log, connect as `APIWATCH_TEST`, and verify representative
row counts and application access before recording a successful restore test.
Set the schedule and retention from the service's required recovery point
objective (RPO) and recovery time objective (RTO); daily backups and a monthly
restore drill are only a starting example.

## CI workflow

`.github/workflows/backend-ci.yml` builds and tests the backend against a
throwaway Oracle XE service and builds the frontend on pushes and pull requests
to `main`. The workflow uses disposable CI-only credentials; production
credentials are not needed by these jobs.
