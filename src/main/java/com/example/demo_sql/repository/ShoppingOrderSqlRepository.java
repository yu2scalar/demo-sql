package com.example.demo_sql.repository;

import com.example.demo_sql.model.ShoppingOrder;
import org.springframework.stereotype.Repository;

/**
 * SQL Repository for ShoppingOrder.
 * Extends SqlRepository base class which provides:
 * - insert(session, model)
 * - upsert(session, model)
 * - get(session, model)
 * - update(session, model)
 * - delete(session, model)
 * - scan(session)
 * - scan(session, model) // by partition key
 * - executeQuery(session, sql)
 */
@Repository
public class ShoppingOrderSqlRepository extends SqlRepository<ShoppingOrder> {

    public ShoppingOrderSqlRepository() {
        super(ShoppingOrder.class);
    }
}
