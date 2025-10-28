package com.example.demo_sql.service;

import com.example.demo_sql.model.Order;
import com.example.demo_sql.dto.OrderDto;
import com.example.demo_sql.dto.ResponseStatusDto;
import com.example.demo_sql.dto.SqlCommandDto;
import com.example.demo_sql.exception.CustomException;
import com.example.demo_sql.mapper.OrderMapper;
import com.example.demo_sql.repository.OrderSqlRepository;
import com.scalar.db.sql.SqlSession;
import com.scalar.db.sql.SqlSessionFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class OrderSqlService {
    SqlSessionFactory sqlSessionFactory;

    @Autowired
    OrderSqlRepository orderRepository;

    public OrderSqlService(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    // INSERT using SQL
    public ResponseStatusDto insertOrder(OrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            order = orderRepository.insert(sqlSession, order);

            sqlSession.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // UPSERT using SQL (insert or update if exists)
    public ResponseStatusDto upsertOrder(OrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            order = orderRepository.upsert(sqlSession, order);

            sqlSession.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // SELECT using SQL (get by partition and clustering key)
    public OrderDto getOrder(OrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            order = orderRepository.get(sqlSession, order);

            sqlSession.commit();
            return OrderMapper.mapToOrderDto(order);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // UPDATE using SQL
    public ResponseStatusDto updateOrder(OrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            order = orderRepository.update(sqlSession, order);

            sqlSession.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // DELETE using SQL
    public ResponseStatusDto deleteOrder(OrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            orderRepository.delete(sqlSession, order);

            sqlSession.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // SELECT * (scan all) using SQL
    public List<OrderDto> getOrderListAll() throws CustomException {
        SqlSession sqlSession = null;
        List<Order> orderList = new ArrayList<>();
        try {
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            orderList = orderRepository.scan(sqlSession);

            sqlSession.commit();
            return OrderMapper.mapToOrderDtoList(orderList);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // SELECT with partition key using SQL
    public List<OrderDto> getOrderListByPk(OrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        List<Order> orderList = new ArrayList<>();
        try {
            Order order = OrderMapper.mapToOrder(orderDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            orderList = orderRepository.scan(sqlSession, order);

            sqlSession.commit();
            return OrderMapper.mapToOrderDtoList(orderList);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Generic SQL execution (for flexibility - allows custom queries)
    public List<OrderDto> executeSQL(SqlCommandDto sqlCommandDto) throws CustomException {
        SqlSession sqlSession = null;
        List<Order> orderList = new ArrayList<>();
        try {
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            orderList = orderRepository.executeQuery(sqlSession, sqlCommandDto.getSqlCommand());

            sqlSession.commit();
            return OrderMapper.mapToOrderDtoList(orderList);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    private void handleSqlSessionException(Exception e, SqlSession sqlSession) {
        log.error(e.getMessage(), e);
        if (sqlSession != null) {
            try {
                sqlSession.rollback();
            } catch (Exception ex) {
                log.error(ex.getMessage(), ex);
            }
        }
    }

    private int determineErrorCode(Exception e) {
        // SQL-specific error codes (can be enhanced with specific SQL exceptions)
        if (e instanceof RuntimeException) return 9400;
        return 9500;
    }
}
