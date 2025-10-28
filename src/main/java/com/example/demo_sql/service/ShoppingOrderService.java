package com.example.demo_sql.service;

import com.example.demo_sql.model.ShoppingOrder;
import com.example.demo_sql.dto.ShoppingOrderDto;
import com.example.demo_sql.dto.ResponseStatusDto;
import com.example.demo_sql.exception.CustomException;
import com.example.demo_sql.mapper.ShoppingOrderMapper;
import com.example.demo_sql.repository.ShoppingOrderRepository;
import com.scalar.db.api.DistributedTransaction;
import com.scalar.db.api.DistributedTransactionManager;
import com.scalar.db.io.Key;
import com.scalar.db.exception.transaction.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ShoppingOrderService {
    DistributedTransactionManager manager;

    @Autowired
    ShoppingOrderRepository orderRepository;

    public ShoppingOrderService(DistributedTransactionManager manager) throws InstantiationException, IllegalAccessException {
        this.manager = manager;
    }

    // Create Record
    public ResponseStatusDto insertShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
            transaction = manager.start();
            order = orderRepository.insertShoppingOrder(transaction, order);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Upsert Record
    public ResponseStatusDto upsertShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
            transaction = manager.start();
            order = orderRepository.upsertShoppingOrder(transaction, order);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Retrieve Record
    public ShoppingOrderDto getShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
            transaction = manager.start();
            order = orderRepository.getShoppingOrder(transaction, order);
            transaction.commit();
            return ShoppingOrderMapper.mapToShoppingOrderDto(order);
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Update Record
    public ResponseStatusDto updateShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
            transaction = manager.start();
            order = orderRepository.updateShoppingOrder(transaction, order);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Delete Record
    public ResponseStatusDto deleteShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
            transaction = manager.start();
            orderRepository.deleteShoppingOrder(transaction, order);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Retrieve All Records
    public List<ShoppingOrderDto> getShoppingOrderListAll() throws CustomException {
        DistributedTransaction transaction = null;
        List<ShoppingOrder> orderList = new ArrayList<>();
        try {
            transaction = manager.start();
            orderList = orderRepository.getShoppingOrderListAll(transaction);
            transaction.commit();
            return ShoppingOrderMapper.mapToShoppingOrderDtoList(orderList);
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Retrieve Records by Partition Key
    public List<ShoppingOrderDto> getShoppingOrderListByPk(ShoppingOrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        List<ShoppingOrder> orderList = new ArrayList<>();
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
            Key partitionKey = order.getPartitionKey();
            transaction = manager.start();
            orderList = orderRepository.getShoppingOrderListByPk(transaction, partitionKey);
            transaction.commit();
            return ShoppingOrderMapper.mapToShoppingOrderDtoList(orderList);
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    private void handleTransactionException(Exception e, DistributedTransaction transaction) {
        log.error(e.getMessage(), e);
        if (transaction != null) {
            try {
                transaction.rollback();
            } catch (RollbackException ex) {
                log.error(ex.getMessage(), ex);
            }
        }
    }

    private int determineErrorCode(Exception e) {
        if (e instanceof UnsatisfiedConditionException) return 9100;
        if (e instanceof UnknownTransactionStatusException) return 9200;
        if (e instanceof TransactionException) return 9300;
        if (e instanceof RuntimeException) return 9400;
        return 9500;
    }
}