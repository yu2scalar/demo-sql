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

The `SqlRepository<T>` base class (`src/main/java/com/example/demo_sql/repository/SqlRepository.java`) is the most complex and critical component of this project. It provides:

#### Core Functionality
- **Unified CRUD interface** matching the Java API pattern:
  - `insert(session, model)` - Insert new record
  - `upsert(session, model)` - Insert or update if exists
  - `get(session, model)` - Get record by partition key (and clustering key if exists)
  - `update(session, model)` - Update existing record
  - `delete(session, model)` - Delete record by key
  - `scan(session)` - Get all records
  - `scan(session, model)` - Get records by partition key
  - `executeQuery(session, sql)` - Execute custom SQL

- **Dynamic SQL generation** from Model objects using reflection
- **Automatic key extraction** from Models via `getPartitionKey()` and `getClusteringKey()` methods
- **Case conversion** between snake_case (database) and camelCase (Java)

#### Security Features
- **SQL injection protection** with multiple validation patterns:
  - Comment pattern detection
  - Dangerous keyword detection (DDL operations)
  - SQL injection pattern detection (OR 1=1, UNION SELECT, etc.)
  - Multiple query detection
  - Value sanitization with quote escaping

- **Column validation** ensures SQL result columns map to entity fields

#### ScalarDB 3.16.1 Specific Features

**1. Optional Value Unwrapping**

In ScalarDB 3.16.1, the `Value.get()` method returns `Optional` objects. The `SqlRepository` includes an `unwrapValue()` helper method that:
- Detects if the returned value is an Optional instance
- Unwraps the Optional to get the actual value
- Throws meaningful exception if value is null (keys cannot be null)
- Otherwise returns the value as-is

This prevents SQL queries from generating invalid syntax like:
```sql
-- Wrong (without unwrapping):
SELECT * FROM shopping.order WHERE id = Optional[order003]

-- Correct (with unwrapping):
SELECT * FROM shopping.order WHERE id = 'order003'
```

**2. Reserved Keyword Quoting**

The `SqlRepository` includes a comprehensive set of 87 ScalarDB SQL reserved keywords. Helper methods automatically quote identifiers:

- `quoteIdentifier(identifier)` - Quotes identifier if it's a reserved keyword (case-insensitive)
- `formatTableName(namespace, tableName)` - Formats fully qualified table name with proper quoting

Reserved keyword categories include:
- **ABAC**: ABAC_COMPARTMENT, ABAC_GROUPS, ABAC_LEVEL, ABAC_POLICY, etc.
- **DDL/DML**: CREATE, ALTER, DROP, INSERT, UPDATE, DELETE, SELECT, GRANT, REVOKE, etc.
- **Table/Schema**: TABLE, TABLES, NAMESPACE, NAMESPACES, COLUMN, INDEX, PRIMARY, KEY, CLUSTERING, etc.
- **Conditions**: WHERE, AND, OR, NOT, BETWEEN, LIKE, ESCAPE, IS, IN, IF, EXISTS, etc.
- **Query modifiers**: FROM, TO, INTO, ON, JOIN, INNER, LEFT, RIGHT, OUTER, GROUP, ORDER, BY, ASC, DESC, LIMIT, AS, etc.
- **Transaction**: BEGIN, START, TRANSACTION, COMMIT, ROLLBACK, ABORT, PREPARE, VALIDATE, SUSPEND, RESUME, etc.
- **User/Privileges**: USER, USERS, SUPERUSER, PASSWORD, PRIVILEGES, GRANTS, READ, WRITE, ACCESS, OPTION, etc.
- **Data types**: INT, BIGINT, FLOAT, DOUBLE, TEXT, BLOB, BOOLEAN, DATE, TIME, TIMESTAMP, TIMESTAMPTZ, etc.
- **Literals**: TRUE, FALSE, NULL

**Example with reserved keywords:**
```sql
-- Table named "order" with column "user" and "data":
SELECT * FROM shopping."order" WHERE "user" = 'john' AND "data" = 'test'

-- Table named "product" (not reserved) with column "type" (reserved):
INSERT INTO shopping.product ("type", name) VALUES ('electronics', 'Laptop')
```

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
│   ├── *SqlRepository         # SQL API repositories (extend base)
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
│   └── *Mapper                # Stateless mapping utilities
└── exception/                 # Custom exceptions
    └── CustomException        # Wraps ScalarDB exceptions with error codes
```

### Configuration Files

- **`scalardb.properties`**: Configuration for Java CRUD API (DistributedTransactionManager)
  - Uses `scalar.db.transaction_manager=cluster`
  - Contact points: `indirect:envoy.coe.scalar.local`
  - Authentication: `scalar.db.cluster.auth.enabled=true`

- **`scalardb_sql.properties`**: Configuration for SQL API (SqlSessionFactory)
  - Uses `scalar.db.sql.connection_mode=cluster`
  - Contact points: `scalar.db.sql.cluster_mode.contact_points=indirect:envoy.coe.scalar.local`
  - Authentication: `scalar.db.cluster.auth.enabled=true`

- **`application.properties`**: Spring Boot configuration
  - Application name: `demo-sql`
  - Specifies config file: `scalardb.config.file=scalardb.properties`
  - The SQL config file is referenced in code via `@Value` annotation in `ScalarDbSqlConfig`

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
        try {
            transaction.rollback();
        } catch (RollbackException ex) {
            log.error("Rollback failed", ex);
        }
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

**Key Differences:**
- Java CRUD API requires manual transaction start/commit/rollback
- SQL API uses try-with-resources for automatic cleanup
- Java CRUD API passes transaction to repository methods
- SQL API passes session to repository methods

### Model Design Pattern

All Models follow this pattern:

**Required Elements:**
- Static constants for NAMESPACE, TABLE, and column names (snake_case)
- Lombok annotations: `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder`
- Java field names in camelCase (automatically converted to snake_case for database)
- `getPartitionKey()` method - returns ScalarDB Key for partition key
- `getClusteringKey()` method (optional) - returns ScalarDB Key if table has clustering key

**Example:** `Order.java`
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    public static final String NAMESPACE = "shopping";
    public static final String TABLE = "order";
    public static final String ID = "id";
    public static final String PRODUCT_ID = "product_id";
    public static final String ORDER_QTY = "order_qty";
    public static final String ORDER_DATETIME = "order_datetime";

    private String id;              // Partition key
    private Integer productId;
    private Integer orderQty;
    private LocalDateTime orderDatetime;

    public Key getPartitionKey() {
        return Key.newBuilder().addText(ID, getId()).build();
    }
}
```

**Important Notes:**
- Column name constants use snake_case matching database columns
- Field names use camelCase following Java conventions
- The `SqlRepository` automatically converts between the two
- If a column name is a reserved keyword, it will be automatically quoted in SQL

### Error Handling

**Custom Error Codes** (defined in services):
- `9100`: `UnsatisfiedConditionException` - Update/delete failed due to condition (e.g., record doesn't exist)
- `9200`: `UnknownTransactionStatusException` - Transaction state is unknown
- `9300`: `TransactionException` - General transaction error
- `9400`: `RuntimeException` - Runtime error
- `9500`: Other exceptions

**Exception Handling Flow:**
1. Repository throws ScalarDB exceptions
2. Service catches and wraps in `CustomException` with appropriate error code
3. Controller can catch `CustomException` and return appropriate HTTP response
4. Failed transactions are rolled back in the service layer

### API Documentation

The application includes SpringDoc OpenAPI 2.3.0 integration.

**Access Swagger UI:**
```
http://localhost:8080/swagger-ui.html
```

This provides interactive API documentation for all REST endpoints, including:
- Java CRUD API endpoints (e.g., `/api/orders`, `/api/products`)
- SQL API endpoints (e.g., `/api/sql/orders`, `/api/sql/products`)
- Generic SQL execution endpoint

## Development Guidelines

### When Adding New Entities

**Step-by-step process:**

1. **Create Model class** in `model/`
   - Add static constants (NAMESPACE, TABLE, column names)
   - Add Lombok annotations
   - Define fields with appropriate types
   - Implement `getPartitionKey()` (and `getClusteringKey()` if needed)

2. **Create DTO class** in `dto/`
   - Mirror Model fields needed for API requests/responses
   - Use Lombok annotations for boilerplate

3. **Create Mapper** in `mapper/`
   - Static methods for Model ↔ DTO conversion
   - Typically uses ModelMapper or manual mapping

4. **For Java CRUD API approach:**
   - Create Repository extending nothing, injecting `DistributedTransactionManager`
   - Implement CRUD methods using ScalarDB builders (Get, Scan, Insert, Update, Delete, Upsert)
   - Create Service injecting Repository and DistributedTransactionManager
   - Implement business logic with manual transaction management
   - Create Controller with REST endpoints

5. **For SQL API approach:**
   - Create Repository extending `SqlRepository<T>` with just a constructor
   - Create Service injecting Repository and SqlSessionFactory
   - Implement business logic using SqlSession
   - Create Controller with REST endpoints

### Working with SqlRepository

**Best Practices:**

- **For basic CRUD operations:** Don't write custom SQL - use inherited methods
  - `insert(session, model)` for new records
  - `upsert(session, model)` for insert-or-update
  - `get(session, model)` to retrieve by key
  - `update(session, model)` to modify existing
  - `delete(session, model)` to remove by key
  - `scan(session)` to get all records
  - `scan(session, model)` to get by partition key

- **For custom queries:** Use `executeQuery(session, sql)`
  - Ensure all SELECT columns map to entity fields
  - The method validates SQL for injection patterns
  - Use parameterization for safety

- **Limitations:**
  - BLOB types are not supported in INSERT/UPDATE operations
  - SELECT * must return columns that map to entity fields
  - DDL operations are blocked by validation
  - Multiple queries in one string are rejected

**Example Repository Implementation:**
```java
@Repository
public class OrderSqlRepository extends SqlRepository<Order> {
    public OrderSqlRepository() {
        super(Order.class);
    }
    // That's it! All CRUD methods are inherited.
}
```

**Example Service Usage:**
```java
@Service
public class OrderSqlService {
    @Autowired
    private OrderSqlRepository repository;

    @Autowired
    private SqlSessionFactory sessionFactory;

    public OrderDto getOrder(OrderDto orderDto) {
        try (SqlSession session = sessionFactory.createSession()) {
            session.begin();
            Order model = OrderMapper.mapToOrder(orderDto);
            Order result = repository.get(session, model);
            session.commit();
            return OrderMapper.mapToOrderDto(result);
        } catch (Exception e) {
            throw new CustomException(e, errorCode);
        }
    }
}
```

### Common Pitfalls and Troubleshooting

**Issue: "Optional[value]" appearing in SQL queries**
- **Cause:** ScalarDB 3.16.1's `Value.get()` returns Optional objects
- **Solution:** Already fixed in `SqlRepository.unwrapValue()` method
- **Verify:** Check that queries generate `WHERE id = 'order003'` not `WHERE id = Optional[order003]`

**Issue: Syntax error with table/column names like "order", "user", "data"**
- **Cause:** These are SQL reserved keywords
- **Solution:** Already fixed - `SqlRepository` automatically quotes reserved keywords
- **Verify:** Check that queries generate `"order"` instead of `order` for reserved names

**Issue: "Cannot map columns to entity" validation error**
- **Cause:** Custom SQL SELECT returns columns that don't exist in entity
- **Solution:** Either add missing fields to entity or modify SELECT to only return mapped columns
- **Example:** If entity has `id` and `name`, don't SELECT columns like `extra_column`

**Issue: Transaction rollback not happening**
- **Java CRUD API:** Ensure rollback is in catch block with proper null check
- **SQL API:** Use try-with-resources to ensure automatic rollback
- **Common mistake:** Forgetting to start transaction with `begin()`

**Issue: BLOB fields causing insert/update to fail**
- **Cause:** BLOB is not supported in auto-generated INSERT/UPDATE SQL
- **Solution:** Use Java CRUD API for BLOB operations, or write custom SQL with `executeQuery()`

### Configuration Changes

When modifying ScalarDB connection settings:

- **Java CRUD API:** Edit `scalardb.properties`
  - Connection: `scalar.db.contact_points`
  - Transaction mode: `scalar.db.transaction_manager`
  - Auth: `scalar.db.cluster.auth.enabled`, username, password

- **SQL API:** Edit `scalardb_sql.properties`
  - Connection: `scalar.db.sql.cluster_mode.contact_points`
  - Mode: `scalar.db.sql.connection_mode`
  - Auth: `scalar.db.cluster.auth.enabled`, username, password

- **Both:** Currently connect to `indirect:envoy.coe.scalar.local` with cluster mode

### Testing

Test files are located in `src/test/java/com/example/demo_sql/`.

**Current Status:**
- Minimal test coverage (only basic Spring Boot application test exists)

**When Adding Tests:**
- Use `@SpringBootTest` for integration tests
- Consider using `@DataJpaTest` if adding JPA
- Mock ScalarDB connections if needed for unit tests
- Test both Java CRUD API and SQL API approaches
- Test error handling and transaction rollback scenarios

**Example Test Structure:**
```java
@SpringBootTest
public class OrderServiceTest {
    @Autowired
    private OrderService orderService;

    @Test
    public void testInsertOrder() {
        // Test implementation
    }
}
```

## Known Limitations

1. **BLOB Support:** BLOB types are not supported in SqlRepository's auto-generated INSERT/UPDATE operations. Use Java CRUD API or custom SQL for BLOB handling.

2. **Column Mapping:** All columns returned by SELECT queries must map to entity fields. SELECT * requires all table columns to have corresponding entity fields.

3. **Custom SQL Validation:** The SQL validator is conservative and may reject some valid queries. If needed, modify validation patterns in SqlRepository.

4. **Clustering Key Ordering:** When using clustering keys, ensure WHERE clauses respect ScalarDB's clustering key ordering requirements.

5. **Transaction Isolation:** ScalarDB uses snapshot isolation. Be aware of isolation semantics when designing concurrent operations.

## Additional Resources

- **ScalarDB Documentation:** https://scalardb.scalar-labs.com/docs/latest/
- **ScalarDB SQL Lexer (Reserved Keywords):** `/home/yu2/claude/db/scalardb-sql/direct-mode/src/main/antlr/SqlLexer.g4`
- **Project Source:** `/home/yu2/IdeaProjects/demo-sql`
