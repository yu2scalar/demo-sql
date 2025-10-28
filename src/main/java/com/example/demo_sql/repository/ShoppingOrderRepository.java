package com.example.demo_sql.repository;

import com.example.demo_sql.model.ShoppingOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.scalar.db.api.*;
import com.scalar.db.exception.transaction.*;
import com.scalar.db.io.Key;
import org.springframework.stereotype.Repository;

@Repository
public class ShoppingOrderRepository {

    private int scanLimit = 100; // Default scan limit
    
    public void setScanLimit(int scanLimit) {
        this.scanLimit = scanLimit;
    }
    
    public int getScanLimit() {
        return scanLimit;
    }

    // Get Record by Partition & Clustering Key
    public ShoppingOrder getShoppingOrder(DistributedTransaction transaction, ShoppingOrder order) throws CrudException {
        Key partitionKey = order.getPartitionKey();
        
        Get get = Get.newBuilder()
            .namespace(ShoppingOrder.NAMESPACE)
            .table(ShoppingOrder.TABLE)
            .partitionKey(partitionKey)
            
            .projections(ShoppingOrder.ID, ShoppingOrder.PRODUCT_ID, ShoppingOrder.ORDER_QTY, ShoppingOrder.ORDER_DATETIME)
            .build();
        Optional<Result> result = transaction.get(get);
        if (result.isEmpty()) {
            throw new RuntimeException("No record found in ShoppingOrder");
        }
        return buildShoppingOrder(result.get());
    }

    // Insert Record
    public ShoppingOrder insertShoppingOrder(DistributedTransaction transaction, ShoppingOrder order) throws CrudException {
        Key partitionKey = order.getPartitionKey();
        
        Insert insert = Insert.newBuilder()
            .namespace(ShoppingOrder.NAMESPACE)
            .table(ShoppingOrder.TABLE)
            .partitionKey(partitionKey)
            .intValue(ShoppingOrder.PRODUCT_ID, order.getProductId())
            .intValue(ShoppingOrder.ORDER_QTY, order.getOrderQty())
            .timestampValue(ShoppingOrder.ORDER_DATETIME, order.getOrderDatetime())
            .build();
        transaction.insert(insert);
        return order;
    }

    // Update Record
    public ShoppingOrder updateShoppingOrder(DistributedTransaction transaction, ShoppingOrder order) throws CrudException {
        Key partitionKey = order.getPartitionKey();
        
        MutationCondition condition = ConditionBuilder.updateIfExists();

        Update update = Update.newBuilder()
            .namespace(ShoppingOrder.NAMESPACE)
            .table(ShoppingOrder.TABLE)
            .partitionKey(partitionKey)
            .intValue(ShoppingOrder.PRODUCT_ID, order.getProductId())
            .intValue(ShoppingOrder.ORDER_QTY, order.getOrderQty())
            .timestampValue(ShoppingOrder.ORDER_DATETIME, order.getOrderDatetime())
            .condition(condition)
            .build();
        transaction.update(update);
        return order;
    }

    // Upsert Record
    public ShoppingOrder upsertShoppingOrder(DistributedTransaction transaction, ShoppingOrder order) throws CrudException {
        Key partitionKey = order.getPartitionKey();
        
        Upsert upsert = Upsert.newBuilder()
            .namespace(ShoppingOrder.NAMESPACE)
            .table(ShoppingOrder.TABLE)
            .partitionKey(partitionKey)
            .intValue(ShoppingOrder.PRODUCT_ID, order.getProductId())
            .intValue(ShoppingOrder.ORDER_QTY, order.getOrderQty())
            .timestampValue(ShoppingOrder.ORDER_DATETIME, order.getOrderDatetime())
            .build();
        transaction.upsert(upsert);
        return order;
    }

    // Delete Record
    public void deleteShoppingOrder(DistributedTransaction transaction, ShoppingOrder order) throws CrudException {
        Key partitionKey = order.getPartitionKey();
        
        MutationCondition condition = ConditionBuilder.deleteIfExists();
        Delete delete = Delete.newBuilder()
            .namespace(ShoppingOrder.NAMESPACE)
            .table(ShoppingOrder.TABLE)
            .partitionKey(partitionKey)
            
            .condition(condition)
            .build();
        transaction.delete(delete);
    }

    // Scan All Records
    public List<ShoppingOrder> getShoppingOrderListAll(DistributedTransaction transaction) throws CrudException {
        Scan scan = Scan.newBuilder()
            .namespace(ShoppingOrder.NAMESPACE)
            .table(ShoppingOrder.TABLE)
            .all()
            .projections(ShoppingOrder.ID, ShoppingOrder.PRODUCT_ID, ShoppingOrder.ORDER_QTY, ShoppingOrder.ORDER_DATETIME)
            .limit(scanLimit)
            .build();
        List<Result> results = transaction.scan(scan);
        List<ShoppingOrder> orderList = new ArrayList<>();
        for (Result result : results) {
            orderList.add(buildShoppingOrder(result));
        }
        return orderList;
    }

    // Scan Records by Partition Key
    public List<ShoppingOrder> getShoppingOrderListByPk(DistributedTransaction transaction, Key partitionKey) throws CrudException {
        Scan scan = Scan.newBuilder()
            .namespace(ShoppingOrder.NAMESPACE)
            .table(ShoppingOrder.TABLE)
            .partitionKey(partitionKey)
            .projections(ShoppingOrder.ID, ShoppingOrder.PRODUCT_ID, ShoppingOrder.ORDER_QTY, ShoppingOrder.ORDER_DATETIME)
            .limit(scanLimit)
            .build();
        List<Result> results = transaction.scan(scan);
        List<ShoppingOrder> orderList = new ArrayList<>();
        for (Result result : results) {
            orderList.add(buildShoppingOrder(result));
        }
        return orderList;
    }

    // Object Builder from ScalarDB Result
    private ShoppingOrder buildShoppingOrder(Result result) {
        return ShoppingOrder.builder()
            .id(result.getText(ShoppingOrder.ID))
            .productId(result.getInt(ShoppingOrder.PRODUCT_ID))
            .orderQty(result.getInt(ShoppingOrder.ORDER_QTY))
            .orderDatetime(result.getTimestamp(ShoppingOrder.ORDER_DATETIME))
            .build();
    }
}