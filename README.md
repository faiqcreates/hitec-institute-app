# HITEC Institute App — v1 (Login + Role Dashboards + Announcements)

Two folders:
- `backend/` — Node.js + Express + PostgreSQL REST API
- `android/` — Kotlin Android Studio project (MVVM, Retrofit, Role-based routing)

## 1. Backend setup

```bash
cd backend
npm install
cp .env.example .env
```

Edit `.env` — set your PostgreSQL connection string and a strong `JWT_SECRET`.

Create the database and load the schema:
```bash
createdb institute_app
psql -U youruser -d institute_app -f schema.sql
```

Run it:
```bash
npm run dev
```
Server starts on `http://localhost:5000`. Test it: `GET http://localhost:5000/api/health` → `{"status":"ok"}`.

Create the first admin (use your own email and a strong password):
```bash
npm run create-admin -- "Admin Name" admin@example.com "your-password"
```

Only a logged-in admin can create other accounts. Log in as the admin to get a token:
```bash
curl -X POST http://localhost:5000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"your-password"}'
```

Then use that token to create a student:
```bash
curl -X POST http://localhost:5000/api/auth/register \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"fullName":"Sample Student","email":"student@example.com","password":"test123","role":"student","regNumber":"S-001","department":"Computer Engineering"}'
```

## 2. Android setup

1. Open `android/` folder in Android Studio (Open an existing project).
2. Let Gradle sync (it will download dependencies — needs internet).
3. If testing on an **emulator**: the app is already pointed at `http://10.0.2.2:5000/api/`
   (that's how the emulator reaches your machine's `localhost:5000`). Just run the backend
   locally and hit Run in Android Studio.
4. If testing on a **real phone**: change `BASE_URL` in `android/app/build.gradle` to your
   computer's LAN IP, e.g. `http://192.168.1.15:5000/api/`, and make sure phone + computer are
   on the same Wi-Fi.
5. Run the app, log in with an account you created above.

## What's wired up in v1
- JWT auth, role stored in token (`student` / `teacher` / `admin`)
- Login routes automatically to the correct dashboard by role
- Student dashboard: live announcements feed (pull-to-refresh) from the real backend
- Teacher / Admin dashboards: scaffolded and ready — logic marked with `// TODO`

## What to build next (same pattern each time: route → ViewModel → Activity/Fragment)
1. **Timetable tab** (student) — `GET /api/timetable/class/:classId` is already live on the backend
2. **Attendance tab** (student) — `GET /api/attendance/student/:studentId` is already live
3. **Attendance marking** (teacher) — `POST /api/attendance` accepts bulk records, already live
4. **Announcement composer** (teacher/admin) — `POST /api/announcements`, already live
5. **User management** (admin) — reuse `/api/auth/register`
6. Assignments, grades, fees — add new tables/routes following the `schema.sql` pattern
