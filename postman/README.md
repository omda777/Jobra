# Jobra Postman

## Files

| File | Purpose |
|---|---|
| `Jobra.postman_collection.json` | All implemented API requests, grouped by feature |
| `Jobra.postman_environment.json` | **Jobra Local** environment with every variable pre-filled |

## Import

1. Postman -> **Import** -> drop both files.
2. In the top-right environment dropdown select **Jobra Local**.
3. Run the requests in the order below.

## First run

1. **Auth / Register** -> `201` (or `409` if the email/mobile already exists).
2. **Auth / Login** -> `200`, saves `JWT_TOKEN` and `USER_ID` into the environment.
3. **Security / CSRF Token** -> `200`, saves `CSRF_TOKEN`.
4. **Company / Get All Companies** -> `200`.
5. **Contact / Send Contact Message** -> `201`.

## Environment variables

| Variable | Default | Notes |
|---|---|---|
| `BASE_URL` | `http://localhost:8080` | Change this to target another host |
| `API_VERSION` | `1.0` | Sent as `application/vnd.jobra+json;v=1.0` |
| `USER_NAME` | `New User` | Must be 5-100 characters |
| `USER_EMAIL` | `new.user@jobra.dev` | Must be unique in `users` |
| `USER_MOBILE` | `0101234567` | Exactly 10 digits, unique |
| `USER_PASSWORD` | `Str0ng!Pass2026` | 8-50 chars, checked against HaveIBeenPwned |
| `USER_ID` | *(empty)* | Filled by Login |
| `JWT_TOKEN` | *(empty)* | Filled by Login, secret |
| `CSRF_TOKEN` | *(empty)* | Filled by the CSRF request / pre-request script |

`USER_*` defaults create a brand-new account. To log in as an existing user instead, change
`USER_EMAIL` and `USER_PASSWORD`, then skip **Register**.

## CSRF

`/api/auth/**` is exempt from CSRF (there is no token yet during register/login).
Every other non-safe method needs **both**:

- the `XSRF-TOKEN` cookie (Postman stores it automatically), and
- the `X-XSRF-TOKEN` header with the same value.

The collection has a pre-request script that fetches `/api/csrf-token` on every
POST/PUT/PATCH/DELETE outside `/api/auth/**` and sets the header for you. You can also run
**Security / CSRF Token** manually before those requests.

## Protected endpoints (future)

Protected endpoints expect:

```
Authorization: Bearer {{JWT_TOKEN}}
```

There are no protected controllers yet, so every request in this collection is public
(`auth`, `csrf-token`, `companies`, `contacts`).

> The frontend references jobs/profile/admin endpoints, but those controllers do not exist
> in the backend yet; they are intentionally not included here.
