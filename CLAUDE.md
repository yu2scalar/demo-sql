# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot 3.5.7 application demonstrating ScalarDB integration with both Java CRUD API and SQL API approaches. The project provides REST APIs for managing products, orders, and shopping orders using ScalarDB Cluster as the distributed transaction manager.

**Key Technologies:**
- Java 17
- Spring Boot 3.5.7 with Spring Web
- ScalarDB 3.16.1 (both Java CRUD API and SQL API)
- Lombok for boilerplate reduction
- ModelMapper for DTO mapping
- SpringDoc OpenAPI for API documentation

## Build and Development Commands

### Build the project
```bash
./gradlew build
```

### Run the application
```bash
./gradlew bootRun
```

### Run tests
```bash
./gradlew test
```

### Run a single test class
```bash
./gradlew test --tests "com.example.demo_sql.DemoSqlApplicationTests"
```

### Clean build artifacts
```bash
./gradlew clean
```

## Architecture Overview

### Dual Data Access Pattern

This project demonstrates **two distinct approaches** for accessing ScalarDB:

1. **Java CRUD API** (Traditional ScalarDB approach)
   - Uses `DistributedTransactionManager` for transaction management
   - Repository classes use ScalarDB's Get, Scan, Insert, Update, Delete, Upsert builders
   - Examples: `OrderRepository`, `ProductRepository`, `ShoppingOrderRepository`
   - Services: `OrderService`, `ProductService`, `ShoppingOrderService`
   - Controllers: `OrderController`, `ProductController`, `ShoppingOrderController`

2. **SQL API** (SQL-based approach)
   - Uses `SqlSessionFactory` and `SqlSession` for SQL execution
   - Repository classes extend `SqlRepository<T>` base class
   - Examples: `OrderSqlRepository`, `ProductSqlRepository`, `ShoppingOrderSqlRepository`
   - Services: `OrderSqlService`, `ProductSqlService`, `ShoppingOrderSqlService`
   - Controllers: `OrderSqlController`, `ProductSqlController`, `ShoppingOrderSqlController`
   - Generic SQL execution: `GenericSqlController` and `GenericSqlService`

### SqlRepository Base Class

The `SqlRepository<T>` base class (`src/main/java/com/example/demo_sql/repository/SqlRepository.java`) is a critical component that:
- Provides a unified CRUD interface matching the Java API pattern (insert, upsert, get, update, delete, scan)
- Dynamically generates SQL queries from Model objects using reflection
- Extracts partition keys and clustering keys from Models via `getPartitionKey()` and `getClusteringKey()` methods
- Includes SQL injection protection with validation patterns
- Performs column validation to ensure SQL result columns map to entity fields
- Handles automatic case conversion between snake_case (database) and camelCase (Java)

**Important:** When extending `SqlRepository<T>`, concrete repository classes only need to call `super(EntityClass.class)` in the constructor. All CRUD methods are inherited.

### Package Structure

```
com.example.demo_sql/
├── config/                    # Configuration beans
│   ├── ScalarDbConfig         # DistributedTransactionManager for Java CRUD API
│   └── ScalarDbSqlConfig      # SqlSessionFactory for SQL API
├── controller/                # REST API endpoints
│   ├── *Controller            # Java CRUD API endpoints
│   ├── *SqlController         # SQL API endpoints
│   └── GenericSqlController   # Generic SQL execution endpoint
├── service/                   # Business logic layer
│   ├── *Service               # Java CRUD API services
│   └── *SqlService            # SQL API services
├── repository/                # Data access layer
│   ├── *Repository            # Java CRUD API repositories
│   ├── *SqlRepository         # SQL API repositories
│   └── SqlRepository          # Base class for SQL repositories
├── model/                     # Entity/Domain models
│   ├── Order
│   ├── Product
│   └── ShoppingOrder
├── dto/                       # Data Transfer Objects
│   ├── ApiResponse            # Generic API response wrapper
│   ├── ResponseStatusDto      # Status response (code, message)
│   ├── SqlCommandDto          # For generic SQL execution
│   └── *Dto                   # Entity-specific DTOs
├── mapper/                    # DTO <-> Model mapping
│   └── *Mapper
└── exception/                 # Custom exceptions
    └── CustomException        # Wraps ScalarDB exceptions with error codes
```

### Configuration Files

- `scalardb.properties`: Configuration for Java CRUD API (DistributedTransactionManager)
  - Uses `scalar.db.transaction_manager=cluster`
  - Contact points: `indirect:envoy.coe.scalar.local`

- `scalardb_sql.properties`: Configuration for SQL API (SqlSessionFactory)
  - Uses `scalar.db.sql.connection_mode=cluster`
  - Contact points: `scalar.db.sql.cluster_mode.contact_points=indirect:envoy.coe.scalar.local`

- `application.properties`: Spring Boot configuration
  - Specifies config file locations via `scalardb.config.file` and `scalardb_sql.config.file`

### Transaction Management Pattern

**Java CRUD API:**
```java
DistributedTransaction transaction = null;
try {
    transaction = manager.start();
    // Perform CRUD operations
    repository.insertOrder(transaction, order);
    transaction.commit();
} catch (Exception e) {
    if (transaction != null) {
        transaction.rollback();
    }
    throw new CustomException(e, errorCode);
}
```

**SQL API:**
```java
try (SqlSession session = sessionFactory.createSession()) {
    session.begin();
    // Perform SQL operations
    repository.insert(session, order);
    session.commit();
} catch (Exception e) {
    // Auto-rollback via try-with-resources
    throw new CustomException(e, errorCode);
}
```

### Model Design Pattern

All Models follow this pattern:
- Static constants for NAMESPACE, TABLE, and column names (snake_case)
- Lombok annotations (@Data, @NoArgsConstructor, @AllArgsConstructor, @Builder)
- Java field names in camelCase
- Required methods:
  - `getPartitionKey()` - returns ScalarDB Key for partition key
  - `getClusteringKey()` (optional) - returns ScalarDB Key for clustering key if table has one

Example: `Order.java`
```java
public static final String NAMESPACE = "shopping";
public static final String TABLE = "order";
public static final String ID = "id";

public Key getPartitionKey() {
    return Key.newBuilder().addText(ID, getId()).build();
}
```

### Error Handling

Custom error codes in services:
- 9100: UnsatisfiedConditionException (e.g., update/delete on non-existent record)
- 9200: UnknownTransactionStatusException
- 9300: TransactionException (general)
- 9400: RuntimeException
- 9500: Other exceptions

### API Documentation

The application includes SpringDoc OpenAPI integration. Access Swagger UI at:
```
http://localhost:8080/swagger-ui.html
```

## Development Notes

### When Adding New Entities

1. Create Model class in `model/` with static constants, Lombok annotations, and key methods
2. Create DTO class in `dto/` for API request/response
3. Create Mapper in `mapper/` for DTO <-> Model conversion
4. For Java CRUD API:
   - Create Repository with ScalarDB CRUD operations
   - Create Service with transaction management
   - Create Controller with REST endpoints
5. For SQL API:
   - Create Repository extending `SqlRepository<T>`
   - Create Service using SqlSession
   - Create Controller with REST endpoints

### Working with SqlRepository

When using `SqlRepository<T>`:
- SQL queries are auto-generated - do not write manual SQL for basic CRUD
- Use `executeQuery(session, sql)` for custom queries only
- The base class validates SQL for injection patterns
- All SELECT result columns must map to entity fields or validation will fail
- BLOB types are not supported in INSERT/UPDATE operations

**Important Notes:**
- In ScalarDB 3.16.1, the `Value.get()` method returns `Optional` objects instead of raw values. The `SqlRepository` base class includes an `unwrapValue()` helper method to handle this automatically when extracting key values from partition keys and clustering keys.
- The `SqlRepository` automatically encloses SQL reserved keywords in double quotes when they appear as table names or column names. This is handled by the `quoteIdentifier()` and `formatTableName()` helper methods. For example, if you have a table named "order" or a column named "user", they will be quoted as `"order"` and `"user"` in generated SQL queries.

### ScalarDB SQL Reserved Keywords

The `SqlRepository` includes a comprehensive list of ScalarDB SQL reserved keywords that are automatically quoted when used as identifiers. The reserved keywords include:

- **ABAC related**: ABAC_COMPARTMENT, ABAC_GROUPS, ABAC_LEVEL, ABAC_POLICY, etc.
- **DDL/DML**: CREATE, ALTER, DROP, INSERT, UPDATE, DELETE, SELECT, etc.
- **Table/Schema**: TABLE, NAMESPACE, COLUMN, INDEX, PRIMARY, KEY, etc.
- **Conditions/Operators**: WHERE, AND, OR, NOT, BETWEEN, LIKE, IS, IN, etc.
- **Query modifiers**: FROM, TO, JOIN, GROUP, ORDER, BY, LIMIT, AS, etc.
- **Transaction**: BEGIN, COMMIT, ROLLBACK, etc.
- **User/Privileges**: USER, PASSWORD, READ, WRITE, ACCESS, etc.
- **Data types**: INT, BIGINT, FLOAT, DOUBLE, TEXT, BLOB, BOOLEAN, DATE, TIME, TIMESTAMP, etc.
- **Literals**: TRUE, FALSE, NULL

If your table name or column name matches any of these keywords (e.g., "order", "user", "group", "data"), they will automatically be enclosed in double quotes in the generated SQL. Keywords are case-insensitive.

**Example**: A table named `order` with column `user` will generate SQL like:
```sql
SELECT * FROM shopping."order" WHERE "user" = 'john'
```

### Configuration Changes

When modifying ScalarDB connection settings:
- Java CRUD API: edit `scalardb.properties`
- SQL API: edit `scalardb_sql.properties`
- Both use cluster mode connecting to `envoy.coe.scalar.local`

### Testing

Test files are located in `src/test/java/com/example/demo_sql/`. The project currently has minimal test coverage - when adding tests, follow the Spring Boot test conventions using `@SpringBootTest`.
