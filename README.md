# Hotel Booking Management System

Full-stack hotel booking starter project using Spring Boot, PostgreSQL, JWT authentication, and React.

## Structure

- `backend/` - Spring Boot REST API with JPA, Spring Security, JWT, email notification hooks, and tests.
- `frontend/` - React client for admin and customer workflows.
- `database/schema.sql` - PostgreSQL schema and booking-to-billing trigger.

## Backend Setup

1. Create a PostgreSQL database:

   ```bash
   psql -U postgres -c "CREATE DATABASE hotel_ms;"
   ```

2. Run the schema and trigger:

   ```bash
   psql -U postgres -d hotel_ms -f database/schema.sql
   ```

3. Configure database credentials in `backend/src/main/resources/application.properties`.

   Defaults:

   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/hotel_ms
   spring.datasource.username=postgres
   spring.datasource.password=postgres
   ```

   You can override them without editing the file:

   ```powershell
   $env:DB_USERNAME="postgres"
   $env:DB_PASSWORD="your_password"
   $env:DB_URL="jdbc:postgresql://localhost:5432/hotel_ms"
   ```

4. Start the API:

   ```bash
   cd backend
   mvn spring-boot:run
   ```

The API runs at `http://localhost:8080`.

## Swagger API Testing

After the backend starts, open:

```text
http://localhost:8080/swagger-ui.html
```

If that does not redirect in your browser, open:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger only works while the Spring Boot backend is running successfully. If the backend stops because PostgreSQL is not running or the password is wrong, the browser will show nothing because there is no server on port `8080`.

For protected endpoints:

1. Call `POST /api/users/login`.
2. Copy the returned `token`.
3. Click **Authorize** in Swagger UI.
4. Enter:

   ```text
   Bearer YOUR_TOKEN_HERE
   ```

The OpenAPI JSON is available at:

```text
http://localhost:8080/v3/api-docs
```

## Email Setup

Billing emails are sent from `EmailService` after a successful booking. The recipient is the booking user's email address.

To send real email through Gmail, use a Gmail App Password, not your normal Gmail password:

```powershell
$env:MAIL_ENABLED="true"
$env:MAIL_USERNAME="your_gmail@gmail.com"
$env:MAIL_PASSWORD="your_16_character_app_password"
```

Then start the backend in the same terminal:

```powershell
cd backend
mvn spring-boot:run
```

The email body includes booking ID, hotel, room type, check-in/check-out, nights, room price, and total amount owed.

## Pagination

List endpoints support Spring pagination query parameters:

```text
GET /api/hotels?page=0&size=10&sort=name,asc
GET /api/hotels/{hotelId}/rooms?page=0&size=10
GET /api/bookings/my?page=0&size=10&sort=createdAt,desc
GET /api/bookings?page=0&size=10&sort=createdAt,desc
```

Paginated responses include `content`, `totalElements`, `totalPages`, `number`, and `size`.

## Implemented Requirements

- JWT authentication with Spring Security
- BCrypt password hashing
- Email notification hook on successful booking
- Room availability logic using date-overlap checks and room capacity
- JUnit tests for booking availability and cancellation behavior
- Swagger/OpenAPI documentation for testing endpoints

Lombok is intentionally not used, so the DTOs and entities keep explicit getters and setters.

## Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

The React app runs at `http://localhost:5173`.

## Default Roles

Users register as `CUSTOMER` unless `role` is explicitly sent as `ADMIN`.

Example register body:

```json
{
  "name": "Admin User",
  "email": "admin@example.com",
  "password": "password",
  "role": "ADMIN"
}
```

## Main API Endpoints

- `POST /api/users/register`
- `POST /api/users/login`
- `GET /api/hotels`
- `POST /api/hotels` - admin
- `GET /api/hotels/{id}`
- `POST /api/rooms` - admin
- `GET /api/hotels/{hotelId}/rooms`
- `POST /api/bookings` - customer
- `GET /api/bookings/my` - customer
- `GET /api/bookings` - admin
- `DELETE /api/bookings/{id}` - customer owner or admin
- `GET /api/billings/{bookingId}` - booking owner or admin
