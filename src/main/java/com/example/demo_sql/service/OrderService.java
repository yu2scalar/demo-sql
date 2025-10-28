package com.example.demo_sql.service;

import com.example.demo_sql.model.Order;
import com.example.demo_sql.dto.OrderDto;
import com.example.demo_sql.dto.ResponseStatusDto;
import com.example.demo_sql.exception.CustomException;
import com.example.demo_sql.mapper.OrderMapper;
import com.example.demo_sql.repository.OrderRepository;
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
public class OrderService {
    DistributedTransactionManager manager;

    @Autowired
    OrderRepository orderRepository;

    public OrderService(DistributedTransactionManager manager) throws InstantiationException, IllegalAccessException {
        this.manager = manager;
    }

    // Create Record
    public ResponseStatusDto insertOrder(OrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            transaction = manager.start();
            order = orderRepository.insertOrder(transaction, order);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Upsert Record
    public ResponseStatusDto upsertOrder(OrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            transaction = manager.start();
            order = orderRepository.upsertOrder(transaction, order);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Retrieve Record
    public OrderDto getOrder(OrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            transaction = manager.start();
            order = orderRepository.getOrder(transaction, order);
            transaction.commit();
            return OrderMapper.mapToOrderDto(order);
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Update Record
    public ResponseStatusDto updateOrder(OrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            transaction = manager.start();
            order = orderRepository.updateOrder(transaction, order);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Delete Record
    public ResponseStatusDto deleteOrder(OrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            transaction = manager.start();
            orderRepository.deleteOrder(transaction, order);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Retrieve All Records
    public List<OrderDto> getOrderListAll() throws CustomException {
        DistributedTransaction transaction = null;
        List<Order> orderList = new ArrayList<>();
        try {
            transaction = manager.start();
            orderList = orderRepository.getOrderListAll(transaction);
            transaction.commit();
            return OrderMapper.mapToOrderDtoList(orderList);
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Retrieve Records by Partition Key
    public List<OrderDto> getOrderListByPk(OrderDto orderDto) throws CustomException {
        DistributedTransaction transaction = null;
        List<Order> orderList = new ArrayList<>();
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            Key partitionKey = order.getPartitionKey();
            transaction = manager.start();
            orderList = orderRepository.getOrderListByPk(transaction, partitionKey);
            transaction.commit();
            return OrderMapper.mapToOrderDtoList(orderList);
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