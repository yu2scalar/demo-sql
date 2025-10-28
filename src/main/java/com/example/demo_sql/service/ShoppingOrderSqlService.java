package com.example.demo_sql.service;

import com.example.demo_sql.model.ShoppingOrder;
import com.example.demo_sql.dto.ShoppingOrderDto;
import com.example.demo_sql.dto.ResponseStatusDto;
import com.example.demo_sql.dto.SqlCommandDto;
import com.example.demo_sql.exception.CustomException;
import com.example.demo_sql.mapper.ShoppingOrderMapper;
import com.example.demo_sql.repository.ShoppingOrderSqlRepository;
import com.scalar.db.sql.SqlSession;
import com.scalar.db.sql.SqlSessionFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ShoppingOrderSqlService {
    SqlSessionFactory sqlSessionFactory;

    @Autowired
    ShoppingOrderSqlRepository orderRepository;

    public ShoppingOrderSqlService(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    // INSERT using SQL
    public ResponseStatusDto insertShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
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
    public ResponseStatusDto upsertShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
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
    public ShoppingOrderDto getShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            order = orderRepository.get(sqlSession, order);

            sqlSession.commit();
            return ShoppingOrderMapper.mapToShoppingOrderDto(order);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // UPDATE using SQL
    public ResponseStatusDto updateShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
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
    public ResponseStatusDto deleteShoppingOrder(ShoppingOrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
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
    public List<ShoppingOrderDto> getShoppingOrderListAll() throws CustomException {
        SqlSession sqlSession = null;
        List<ShoppingOrder> orderList = new ArrayList<>();
        try {
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            orderList = orderRepository.scan(sqlSession);

            sqlSession.commit();
            return ShoppingOrderMapper.mapToShoppingOrderDtoList(orderList);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // SELECT with partition key using SQL
    public List<ShoppingOrderDto> getShoppingOrderListByPk(ShoppingOrderDto orderDto) throws CustomException {
        SqlSession sqlSession = null;
        List<ShoppingOrder> orderList = new ArrayList<>();
        try {
            ShoppingOrder order = ShoppingOrderMapper.mapToShoppingOrder(orderDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            orderList = orderRepository.scan(sqlSession, order);

            sqlSession.commit();
            return ShoppingOrderMapper.mapToShoppingOrderDtoList(orderList);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Generic SQL execution (for flexibility - allows custom queries)
    public List<ShoppingOrderDto> executeSQL(SqlCommandDto sqlCommandDto) throws CustomException {
        SqlSession sqlSession = null;
        List<ShoppingOrder> orderList = new ArrayList<>();
        try {
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            orderList = orderRepository.executeQuery(sqlSession, sqlCommandDto.getSqlCommand());

            sqlSession.commit();
            return ShoppingOrderMapper.mapToShoppingOrderDtoList(orderList);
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
