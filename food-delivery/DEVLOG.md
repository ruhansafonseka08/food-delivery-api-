# Development Log

## 2026-12-08
- **Did:** Created the initial Spring Boot project for my allocated Food Delivery domain (Variant A – distance-based delivery fee). Set up the Maven project structure and configured the required Java and Spring Boot dependencies. Added the project to GitHub and committed the initial project setup.
- **Problem:** Had to ensure that the project dependencies and configuration were compatible with the selected Spring Boot version and that the project could be built successfully.
- **Decision:** Established the initial project structure and dependency configuration, providing a foundation for implementing the food delivery API features in the following development sessions.

## 2026-12-09
- **Did:** Created the initial project documentation, including the README.md, DEVLOG.md and AI_USAGE.md files.
- **Problem:** Needed to establish proper project documentation and maintain a record of development activities and AI tool usage throughout the coursework.
- **Decision:** Created separate documentation files to explain the project, record development progress and maintain transparency regarding AI assistance.

## 2026-12-11
- **Did:** Implemented the core model classes, including Restaurant, MenuItem, Courier and Order. Developed the delivery inheritance hierarchy using an abstract Delivery class and its StandardDelivery, ExpressDelivery and ScheduledDelivery subclasses.
- **Problem:** Needed to represent the main entities of the food delivery domain and implement different delivery types while maintaining a suitable object-oriented design.
- **Decision:** Used separate model classes to represent the domain entities and applied inheritance to share common delivery attributes and behaviour across different delivery types.

## 2026-12-12
- **Did:** Introduced a generic CrudStore interface and implemented the InMemoryRestaurantRepository with seed data to support restaurant data management.
- **Problem:** Needed a consistent approach to performing CRUD operations and a way to store and retrieve restaurant information during development without using a database.
- **Decision:** Introduced a generic CRUD interface and an in-memory repository implementation to provide reusable data management functionality.

## 2026-12-13
- **Did:** Implemented custom exception handling by introducing NotFoundException and a GlobalExceptionHandler.
- **Problem:** Needed to handle situations where requested resources could not be found and provide consistent error responses instead of exposing unhandled exceptions.
- **Decision:** Created a custom exception and centralized exception handling using GlobalExceptionHandler to improve error management across the API.

## 2026-12-15
- **Did:** Implemented RestaurantService and RestaurantController with CRUD functionality. Added unit tests for RestaurantService using Mockito.
- **Problem:** Needed to separate business logic from HTTP request handling and verify that restaurant operations worked correctly.
- **Decision:** Followed the service and controller architecture, keeping business logic inside the service layer and using Mockito to test service behaviour independently.

## 2026-12-16
- **Did:** Implemented the MenuItem repository with seed data, followed by MenuItemService and MenuItemController. Added CRUD operations and an endpoint to retrieve menu items belonging to a particular restaurant.
- **Problem:** Needed to manage menu items independently while maintaining their relationship with restaurants and ensuring that the API could retrieve restaurant-specific menu information.
- **Decision:** Introduced separate repository, service and controller components for menu items and implemented the restaurant-specific menu retrieval functionality.

## 2026-12-17
- **Did:** Created the README.md documentation for the project. Implemented the Courier repository with seed data and developed CourierService and CourierController with CRUD operations and courier availability search.
- **Problem:** Needed to extend the API to support courier management and provide a way to identify available couriers for delivery operations.
- **Decision:** Implemented a dedicated courier management structure with repository, service and controller layers. Added availability search functionality to support future order assignment.

## 2026-12-18
- **Did:** Implemented fee rule variants and the in-memory order repository. Developed order placement functionality using OrderService and OrderController, including Clock configuration. Added OrderService unit tests using Mockito.
- **Problem:** Needed to implement the allocated distance-based delivery fee functionality while supporting order placement and ensuring that time-dependent operations could be tested reliably.
- **Decision:** Introduced separate fee rule implementations to support delivery fee calculations and used Clock configuration to make time-dependent business logic more testable. Added Mockito-based tests to verify order service behaviour.

## 2026-12-19
- **Did:** Implemented the order summary endpoint using Java Streams. Created PopularItemReport and PopularItemService with tests to support popular menu item reporting.
- **Problem:** Needed to process order information to generate useful summaries and identify popular menu items from the available order data.
- **Decision:** Used Java Streams to simplify data processing and introduced a separate reporting service and report model to keep popular item calculations organized and testable.

## 2026-12-20
- **Did:** Added UML class diagrams to the project documentation. Implemented the GET /menu-items/popular endpoint and added a RestaurantController WebMvcTest.
- **Problem:** Needed to document the application structure clearly and verify that controller endpoints handled HTTP requests and responses correctly.
- **Decision:** Added UML class diagrams to illustrate the application's design and used Spring Boot WebMvcTest to test the restaurant controller at the web layer.

## 2026-12-21
- **Did:** Added tests for CourierService, including courier availability search. Added MenuItemService and MenuItem model tests. Implemented the complete-order endpoint with corresponding service and controller tests.
- **Problem:** Needed to improve test coverage across the application and verify that the complete-order functionality worked correctly through both the service and controller layers.
- **Decision:** Expanded unit and web-layer testing to validate business logic, model behaviour and API responses. Added the complete-order endpoint to support the order completion workflow.

