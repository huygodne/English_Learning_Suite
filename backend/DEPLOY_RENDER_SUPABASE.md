# Deploy Spring Boot on Render with Supabase PostgreSQL

Supabase hosts PostgreSQL. Render hosts the Spring Boot API. Vercel hosts the
existing frontend.

## 1. Create the Supabase database

1. Create a Supabase project and save its database password.
2. Open **SQL Editor** and run `supabase/00_create_schema.sql` once. This creates
   the private-to-the-Data-API `app` schema used by Hibernate.
3. Open **Connect** and select the **Session pooler** connection. Use its host
   and port `5432`; do not use Transaction pooler port `6543` for this Spring/JPA
   backend.

The JDBC URL to set in Render is:

```text
jdbc:postgresql://<session-pooler-host>:5432/postgres?sslmode=require
```

Use the username shown by Supabase, normally `postgres.<project-ref>`, and the
database password saved when creating the project.

## 2. Create the Render web service

1. In Render, choose **New → Web Service** and connect the GitHub repository.
2. Select branch `main` (or the branch you deploy from).
3. Set **Root Directory** to `backend`.
4. Set **Runtime** to **Docker**. Render should find `Dockerfile` in that root.
5. Choose the **Free** instance if this is a demo. Create the service; it will
   build the image and start the API.

The Dockerfile packages the app with Java 21 and binds Spring Boot to Render's
`PORT` environment variable. You do not need to set a start command or `PORT`.

## 3. Add Render environment variables

In the service's **Environment** tab, add:

```env
SUPABASE_DB_URL=jdbc:postgresql://<session-pooler-host>:5432/postgres?sslmode=require
DB_USERNAME=postgres.<project-ref>
DB_PASSWORD=<supabase-database-password>
DB_SCHEMA=app
JPA_DDL_AUTO=update
DB_POOL_MAX_SIZE=5
DB_POOL_MIN_IDLE=1
JWT_SECRET=<random-secret-at-least-32-characters>
FRONTEND_URL=https://<your-vercel-domain>
GEMINI_API_KEY=<gemini-api-key>
SPRING_MAIL_USERNAME=<gmail-address>
SPRING_MAIL_PASSWORD=<gmail-app-password>
```

Use the exact host, username, and port displayed in Supabase Connect. If the
database password contains URL-reserved characters, it does not need encoding
here because it is set separately as `DB_PASSWORD`.

Save the variables and trigger a deploy. On first startup, Hibernate creates or
updates tables in schema `app` because `JPA_DDL_AUTO=update`.

## 4. Add sample content (optional)

After the first deploy has created the tables, run
`supabase/01_seed_data.sql` in Supabase SQL Editor if you want the sample lessons
and tests bundled with the repository. This script truncates tables and replaces
the app's data, so only run it on a fresh database.

## 5. Connect the Vercel frontend

After Render finishes deploying, copy the service URL from its dashboard, for
example `https://english-learning-api.onrender.com`.

In Vercel **Settings → Environment Variables**, set:

```env
VITE_API_BASE_URL=https://<your-render-service>.onrender.com
```

Do not append `/api`; the frontend adds that path itself. Redeploy the Vercel
frontend after setting the variable.

## 6. Smoke test

Open the Render service URL in a browser. Spring Security may return `401` or
`403` on an API path that requires login; that still confirms the service is
responding. Then test registration/login from the Vercel site and inspect Render
logs if a request fails.

## Free-plan behavior

Render Free web services spin down after 15 minutes without inbound traffic and
may take around a minute to start on the next request. Their local filesystem
is ephemeral, so newly uploaded files under `uploads` disappear on restart,
redeploy, or spin-down. Supabase Free projects can also pause after a period of
inactivity. These free tiers work for demos, with those availability and storage
limits.

