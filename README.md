# Food Delivery API

5COSC019C Object Oriented Programming – Enterprise Application Coursework (2026/27)

A Spring Boot REST API for a food delivery service: restaurants, menu items, orders and couriers.
Data is stored in memory (no database) and is lost when the application stops.

## Allocation 

| Item | Value |
|------|-------|
| Student ID | w2182536 |
| Domain | 6 – Food Delivery |
| Key business operation | Place an order and assign a courier |
| Variant | **A – Distance-based fee** |
| Personal extension (F9) | Most popular menu items report: new class `PopularItemReport`, endpoint `GET /menu-items/popular` |

## Tech stack

- Java 17+ (project configured for Java 21)
- Spring Boot 4.2.0
- Maven wrapper (`mvnw`)
- springdoc-openapi 3.2.1 (Swagger UI)
- JUnit 5 and Mockito

## How to run

```bash
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd spring-boot:run`.

- API base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

Example data (at least 5 records per main entity) is loaded automatically at start-up.

## How to run the tests

```bash
./mvnw test
```

## Configuration (`application.properties`)

| Property | Value | Meaning |
|----------|-------|---------|
| `fee.rule` | `distance` | Active fee rule: `flat` (standard, base fee only) or `distance` (variant A) |
| `fee.rate-per-km` | `0.50` | Extra charge per km, used by the distance rule |
| `delivery.fee.standard` | `2.00` | Base fee for a standard delivery |
| `delivery.fee.express` | `5.00` | Base fee for an express delivery |
| `delivery.fee.scheduled` | `3.00` | Base fee for a scheduled delivery |

### Switching the variant rule (T8)

Edit one line in `src/main/resources/application.properties`, then restart:

```properties
fee.rule=distance
```

Use `flat` to switch back to the standard rule. No Java code needs to change.

## Business rules

**Place an order (`POST /orders`)**

1. All items in an order must come from the same restaurant, otherwise **400 Bad Request**.
2. A courier already on a delivery cannot be assigned, otherwise **409 Conflict**.

**Variant A – distance-based fee.**
Delivery fee = base fee of the delivery type + (distance in km × rate per km).
The base fee comes from the `Delivery` subclass (`calculateFee()`), and the distance part is added by the active fee rule.
With `fee.rule=flat` only the base fee is charged.

## Endpoints

_Keep this table up to date as endpoints are added._

### Restaurants
| Method | Path | Description |
|--------|------|-------------|
| POST | `/restaurants` | Create a restaurant |
| GET | `/restaurants` | List all restaurants |
| GET | `/restaurants/{id}` | Get a restaurant by ID |
| PUT | `/restaurants/{id}` | Update a restaurant |
| DELETE | `/restaurants/{id}` | Delete a restaurant |
| GET | `/restaurants/{id}/menu-items` | List a restaurant's menu items (one-to-many, F5) |

### Menu items
| Method | Path | Description |
|--------|------|-------------|
| POST | `/menu-items` | Create a menu item |
| GET | `/menu-items` | List menu items |
| GET | `/menu-items/{id}` | Get a menu item by ID |
| PUT | `/menu-items/{id}` | Update a menu item |
| DELETE | `/menu-items/{id}` | Delete a menu item |

### Couriers
| Method | Path | Description |
|--------|------|-------------|
| POST | `/couriers` | Create a courier |
| GET | `/couriers` | List couriers; search with `?available=true` (F8) |
| GET | `/couriers/{id}` | Get a courier by ID |
| PUT | `/couriers/{id}` | Update a courier |
| DELETE | `/couriers/{id}` | Delete a courier |

### Orders
| Method | Path | Description |
|--------|------|-------------|
| POST | `/orders` | Place an order and assign a courier (key operation, F6/F7) |
| GET | `/orders` | List orders |
| GET | `/orders/{id}` | Get an order by ID |

### Summary and extension
| Method | Path | Description |
|--------|------|-------------|
| GET | `/orders/summary` | Summary: total revenue and number of orders (F8) |
| GET | `/menu-items/popular` | Most popular menu items by number of orders (F9) |

## Error responses

Errors return JSON with a status, error name and message.

| Status | When |
|--------|------|
| 400 | Invalid input, or an order mixing restaurants |
| 404 | The requested ID does not exist |
| 409 | The courier is already on a delivery |

## Project structure

```
src/main/java/com/westminster/food_delivery/
  controller/   REST controllers (HTTP only, no logic)
  service/      Business rules
  repository/   Repository interfaces and in-memory implementations
  model/        Entities, including the abstract Delivery hierarchy
  exception/    Custom exceptions and the global handler
  config/       @Configuration classes and fee rules
```

### Class hierarchy

`Delivery` (abstract) → `StandardDelivery`, `ExpressDelivery`, `ScheduledDelivery`.
Each subclass overrides `calculateFee()`; the service calls it through the `Delivery` type.

## Requirement map

| ID | Where |
|----|-------|
| F1–F2 | Controllers for restaurants, menu items, couriers |
| F3 | Repository constructors load sample data |
| F4, T7 | Exception handler (`@ControllerAdvice`) |
| F5 | `GET /restaurants/{id}/menu-items` |
| F6–F7 | `OrderService` and the distance fee rule |
| F8 | `GET /couriers?available=true` and `GET /orders/summary` (streams) |
| F9 | `PopularItemReport` and `GET /menu-items/popular` |
| T4 | `Delivery` hierarchy |
| T8 | Fee rule interface, `@ConditionalOnProperty`, config class |

## Documentation

- `DEVLOG.md` – development log
- `AI_USAGE.md` – declaration of generative AI use
