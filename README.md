# Travel booking website

An internship project: a travel booking site inspired by MakeMyTrip.

## What works now
- Sign up and log in with JWT tokens
- Passwords stored as BCrypt hashes
- Separate USER and ADMIN permissions
- Flight search by route, date, passengers, cabin and price
- Hotel search by city, dates, guests, price and stars (hides rooms that are full on the chosen dates)
- Admin can add, edit, hide and show flights and hotels (without overwriting concurrent bookings)
- Flight and hotel bookings with 10-minute seat/room holds and automatic expiry
- Razorpay TEST mode payments (with server-side signature checks) or Demo payment fallback
- Automated tests
- Website for phones, tablets and computers: search, results, hotel pages, login, booking, demo payment, my trips and profile
- Admin pages to manage flights and hotels and see all bookings

The six extra internship features are still being built.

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
| `RAZORPAY_KEY_ID` | Optional. Razorpay **test** key id (`rzp_test_...`). Leave empty for Demo payment |
| `RAZORPAY_KEY_SECRET` | Optional. Razorpay **test** key secret. Leave empty for Demo payment |
| `BOOKING_HOLD_MINUTES` | Optional. Minutes to hold seats/rooms for unpaid bookings (default `10`) |

## Run the website
1. Install Node.js 20.9 or newer.
2. Start the backend first (see above).
3. In `nextjs/my-app`, run `npm install`, then `npm run dev`.
4. Open http://localhost:3000

If the backend is not on http://localhost:8080, copy `.env.example` to `.env.local` and set `NEXT_PUBLIC_API_URL`.

Useful files in `nextjs/my-app/app`:

| File | What it does |
|---|---|
| `lib/api.ts` | The only file that calls the backend |
| `lib/session.ts` | Saves the login and tells pages who is logged in |
| `lib/site.ts` | Site name, backend address, airports and cities |
| `components/` | Parts shared by several pages |

## Where the login is stored
The login token is kept in the browser's `localStorage`, so a refresh does not log you out. The risk is that a harmful script running on the site could read it. To lower that risk, the site never inserts raw HTML and the token expires after 24 hours. A safer choice for a real product is an `httpOnly` cookie. The backend checks the token and role on every private request, so changing the role in the browser gives no extra access.

## Make an admin
Sign up on the website, then change that user's `role` from `USER` to `ADMIN` in the `Users` collection in MongoDB. Log out and in again to see the Admin link.

The admin lists show only flights and hotels that visitors can see. Once a hidden one has left the page, it cannot be found again from the website yet.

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
| POST | `/bookings/flights`, `/bookings/hotels` | Logged-in users |
| GET | `/bookings`, `/bookings/{id}` | Logged-in users (own only) |
| POST | `/bookings/{id}/payments/start`, `/bookings/{id}/payments/confirm` | Logged-in users (own only) |
| GET | `/admin/bookings` | Admins |

## Pictures and demo data
The hotel pictures in `nextjs/my-app/public/images/hotels` are simple drawings made for this project. All airlines, flight numbers and hotels in the demo data are made up.
