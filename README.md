# Travel booking website

An internship project: a travel booking site inspired by MakeMyTrip.

## What works now
- Sign up and log in with JWT tokens
- Passwords stored as BCrypt hashes
- Separate USER and ADMIN permissions
- Flight search by route, date, passengers, cabin and price
- Hotel search by city, dates, guests, price and stars
- Admin can add, edit, hide and show flights and hotels
- Automated tests

Bookings and the website pages are still being built. The hotel search does not check room bookings for the chosen dates yet.

## Built with
- Backend: Java 17, Spring Boot 4.1, Spring Security, MongoDB (`demo/demo`)
- Frontend: Next.js 16, React 19, TypeScript, Tailwind CSS 4 (`nextjs/my-app`)

## Run the backend
1. Install Java 17 or newer.
2. In `demo/demo`, copy `.env.example` to `.env` and fill in the values.
3. Run `.\mvnw.cmd spring-boot:run` on Windows, or `./mvnw spring-boot:run` on Mac and Linux.
4. Open http://localhost:8080

| Setting | What it is |
|---|---|
| `MONGODB_URI` | MongoDB connection string |
| `JWT_SECRET` | Random secret, at least 32 characters |
| `FRONTEND_URL` | Website address allowed to call the backend, for example `http://localhost:3000` |
| `DEMO_DATA` | Optional. `true` adds made-up flights for the next 45 days and made-up hotels |

## Run the website
1. Install Node.js 20.9 or newer.
2. In `nextjs/my-app`, run `npm install`, then `npm run dev`.
3. Open http://localhost:3000

## Run the tests
In `demo/demo`, run `.\mvnw.cmd test`. The tests do not use the real database.

## API so far
| Method | Path | Who can use it |
|---|---|---|
| POST | `/user/signup` | Everyone |
| POST | `/user/login` | Everyone |
| GET | `/user/me` | Logged-in users |
| GET | `/flights`, `/flights/{id}` | Everyone |
| GET | `/hotels`, `/hotels/{id}` | Everyone |
| POST | `/admin/flights`, `/admin/hotels` | Admins |
| PUT | `/admin/flights/{id}`, `/admin/hotels/{id}` | Admins |
| PATCH | `/admin/flights/{id}/activate`, `/deactivate` (same for hotels) | Admins |

## Pictures and demo data
The hotel pictures in `nextjs/my-app/public/images/hotels` are simple drawings made for this project. All airlines, flight numbers and hotels in the demo data are made up.
