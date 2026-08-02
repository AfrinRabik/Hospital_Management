# HMS Backend (Phase 1) — Auth, Roles, Departments, Doctors

Spring Boot 3 / Java 21 backend for the Hospital Management System.
This is **Phase 1** of the full build: authentication for all 4 roles
(Admin, Receptionist, Doctor, Patient), JWT security, department CRUD,
and doctor management CRUD. Appointments, EMR, prescriptions, and
billing/Razorpay land in the following phases.

Nothing here needs to run on your machine — this is built to be pushed
straight to GitHub and deployed on Render.

## What's included
- JWT authentication (access + refresh tokens), BCrypt passwords
- Roles: ADMIN, RECEPTIONIST, DOCTOR, PATIENT with `@PreAuthorize` guards
- Register / Login / Refresh / Logout / Change / Forgot / Reset password
- Department CRUD (Admin-only writes, everyone can read)
- Doctor CRUD (Admin-only writes) + search + availability toggle
- Global exception handling with consistent JSON error shape
- Bean validation on every request DTO
- Swagger/OpenAPI at `/swagger-ui.html`
- Health endpoint at `/api/v1/health` for Render's health checks
- Auto-seeds a default Admin account + 10 departments on first boot
- Dockerfile, ready for Render's Docker runtime

## Deploy to Render — step by step

### 1. Push this folder to GitHub
Create a new **public or private** GitHub repo and push this entire
`hms-backend` folder to it (as the repo root, or a subfolder — just note
the path when configuring Render).

### 2. Create a MySQL database first (see the Aiven section below)
You need `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`
before the backend can start.

### 3. Create the Web Service on Render
1. Render Dashboard → **New +** → **Web Service**
2. Connect your GitHub repo
3. Render will detect the `Dockerfile` automatically — Runtime: **Docker**
4. Instance type: Free (or Starter for no cold-starts)
5. Health Check Path: `/api/v1/health`

### 4. Set Environment Variables
In the service → **Environment** tab, add every variable listed in
`.env.example`. Minimum required to boot:
```
DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD
JWT_SECRET   (generate with: openssl rand -base64 64)
CORS_ALLOWED_ORIGINS   (your Vercel frontend URL, once you have it)
FRONTEND_URL
ADMIN_DEFAULT_EMAIL, ADMIN_DEFAULT_PASSWORD
```
Mail and Razorpay vars can be left blank for now — mail sending is
skipped gracefully when `MAIL_ENABLED=false`, and Razorpay is wired up
in the billing phase.

### 5. Deploy
Click **Create Web Service**. Render builds the Docker image and starts
it. First boot will auto-create the `users`, `departments`, `doctors`,
`patients`, `receptionists` tables via Hibernate, seed the 10 departments,
and create your default Admin account from `ADMIN_DEFAULT_EMAIL` /
`ADMIN_DEFAULT_PASSWORD`.

### 6. Verify
- `https://<your-service>.onrender.com/api/v1/health` → `{"status":"UP",...}`
- `https://<your-service>.onrender.com/swagger-ui.html` → full API docs
- `POST /api/v1/auth/login` with your admin credentials → returns JWT tokens

That's it — no local setup, no `mvn` on your machine required. Render
builds the jar inside the Docker container itself.

## Setting up the cloud MySQL database (Aiven — recommended, free tier)

1. Go to **aiven.io** → sign up (free tier available, no credit card
   needed for the free plan)
2. **Create service** → select **MySQL** → pick a free/shared plan →
   pick any region (ideally close to your Render region, e.g. Oregon/US)
3. Wait ~2 minutes for the service to go "Running"
4. Open the service → **Overview** tab → you'll see:
   - **Host** → this is your `DB_HOST`
   - **Port** → this is your `DB_PORT`
   - **User** (usually `avnadmin`) → this is your `DB_USERNAME`
   - **Password** → this is your `DB_PASSWORD`
   - **Default database name** → this is your `DB_NAME` (or create a new
     database called `hms_db` from the **Databases** tab)
5. Aiven MySQL requires SSL — that's already handled in
   `application.yml` (`useSSL=true&requireSSL=true`), so no extra
   config needed on your end.
6. Copy those 5 values into Render's Environment tab exactly as described
   above.

**Alternatives to Aiven** (any works the same way, just swap host/port/
credentials): Railway (MySQL plugin), Render's own managed MySQL (paid),
PlanetScale, FreeSQLDatabase, or a MySQL instance on any VPS. As long as
the backend can reach the host over the internet and SSL is supported,
nothing else in this project needs to change.

## API overview (Swagger has the full contract)
```
POST   /api/v1/auth/register
POST   /api/v1/auth/login
POST   /api/v1/auth/refresh
POST   /api/v1/auth/logout
POST   /api/v1/auth/change-password
POST   /api/v1/auth/forgot-password
POST   /api/v1/auth/reset-password

GET    /api/v1/departments
GET    /api/v1/departments/active
GET    /api/v1/departments/{id}
POST   /api/v1/departments          (ADMIN)
PUT    /api/v1/departments/{id}     (ADMIN)
DELETE /api/v1/departments/{id}     (ADMIN)

GET    /api/v1/doctors
GET    /api/v1/doctors/{id}
GET    /api/v1/doctors/department/{departmentId}
GET    /api/v1/doctors/search?query=
POST   /api/v1/doctors              (ADMIN)
PUT    /api/v1/doctors/{id}         (ADMIN)
DELETE /api/v1/doctors/{id}         (ADMIN)
PATCH  /api/v1/doctors/{id}/availability  (ADMIN, DOCTOR)

GET    /api/v1/health
```

## Project structure
```
src/main/java/com/hms/
  config/       SecurityConfig, OpenApiConfig, DataSeeder
  security/     JwtService, JwtAuthFilter, UserDetailsServiceImpl
  entity/       User, Role, Department, Doctor, Patient, Receptionist
  dto/          auth/, department/, doctor/
  repository/   Spring Data JPA repositories
  service/      interfaces + impl/
  controller/   REST controllers
  exception/    GlobalExceptionHandler + custom exceptions
  util/         ApiResponse<T> wrapper
```

## What's next (upcoming phases)
- Phase 2: Appointments (booking, double-booking prevention, status flow),
  Patient/Receptionist admin views, doctor availability slots
- Phase 3: EMR, Diagnoses, Prescriptions (+ PDF), Lab Reports
- Phase 4: Billing + Razorpay integration
- Phase 5: React frontend (Vite + Tailwind), wired to all of the above
- Phase 6: Final deployment packaging (docker-compose, Vercel config)
