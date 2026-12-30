# SmartPay Payment Processing API

A Spring Boot learning project that simulates creating and retrieving payments. It does not process real money.

## Features

- Create a payment and retrieve it by ID.
- Reject duplicate idempotency keys.
- Validate payment requests.
- Return clear errors for duplicates and missing payments.
- Document and test endpoints with Swagger UI.

## Run locally

Use the Java version specified in `pom.xml`. From the project root, run:

```bash
./mvnw spring-boot:run
```

If the app is already running in IntelliJ, stop it before running this command.

Open Swagger UI at http://localhost:8080/swagger-ui/index.html.

## Endpoints

- `POST /api/payments` creates a payment.
- `GET /api/payments/{id}` retrieves a payment.

Example request body:

```json
{
  "idempotencyKey": "payment-001",
  "amount": 25.00,
  "currency": "USD"
}
```

A successful creation returns HTTP 201. Reusing the same key returns HTTP 409. A missing payment returns HTTP 404.

## Simulation and storage

An amount of `13.00` produces a `FAILED` status; other valid amounts produce `SUCCESS`. This is a simulation, not a payment gateway.

The app uses a file-based H2 database at ./data/smartpaydb when started from the project root. Payments and idempotency keys persist across backend restarts. The data/ folder is ignored by Git and should be backed up separately with the backend stopped. This configuration is for local development, not production. Backend tests use a separate in-memory database.


## Run tests

```bash
./mvnw test
```
## Run the frontend

From the project root, install the frontend dependencies:

```bash
npm --prefix frontend install
```

Start the Spring Boot backend using the instructions above. In a separate terminal, start Angular with the local API proxy:

```bash
npm --prefix frontend start -- --proxy-config proxy.conf.json
```

Open http://localhost:4200. The proxy forwards `/api/` requests to the backend on port 8080.

The dashboard can create and look up simulated payments. It limits amounts to two decimal places and IDs to JavaScript's safe integer range.

## Frontend tests and build

Run the frontend tests:

```bash
npm --prefix frontend test -- --watch=false
```
q
Create a production build:

```bash
npm --prefix frontend run build
```

The build is generated under `frontend/dist`. Building does not deploy the application.
