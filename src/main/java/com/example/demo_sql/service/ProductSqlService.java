package com.example.demo_sql.service;

import com.example.demo_sql.model.Product;
import com.example.demo_sql.dto.ProductDto;
import com.example.demo_sql.dto.ResponseStatusDto;
import com.example.demo_sql.dto.SqlCommandDto;
import com.example.demo_sql.exception.CustomException;
import com.example.demo_sql.mapper.ProductMapper;
import com.example.demo_sql.repository.ProductSqlRepository;
import com.scalar.db.sql.SqlSession;
import com.scalar.db.sql.SqlSessionFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ProductSqlService {
    SqlSessionFactory sqlSessionFactory;

    @Autowired
    ProductSqlRepository productRepository;

    public ProductSqlService(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    // INSERT using SQL
    public ResponseStatusDto insertProduct(ProductDto productDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            product = productRepository.insert(sqlSession, product);

            sqlSession.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // UPSERT using SQL (insert or update if exists)
    public ResponseStatusDto upsertProduct(ProductDto productDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            product = productRepository.upsert(sqlSession, product);

            sqlSession.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // SELECT using SQL (get by partition and clustering key)
    public ProductDto getProduct(ProductDto productDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            product = productRepository.get(sqlSession, product);

            sqlSession.commit();
            return ProductMapper.mapToProductDto(product);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // UPDATE using SQL
    public ResponseStatusDto updateProduct(ProductDto productDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            product = productRepository.update(sqlSession, product);

            sqlSession.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // DELETE using SQL
    public ResponseStatusDto deleteProduct(ProductDto productDto) throws CustomException {
        SqlSession sqlSession = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            productRepository.delete(sqlSession, product);

            sqlSession.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // SELECT * (scan all) using SQL
    public List<ProductDto> getProductListAll() throws CustomException {
        SqlSession sqlSession = null;
        List<Product> productList = new ArrayList<>();
        try {
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            productList = productRepository.scan(sqlSession);

            sqlSession.commit();
            return ProductMapper.mapToProductDtoList(productList);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // SELECT with partition key using SQL
    public List<ProductDto> getProductListByPk(ProductDto productDto) throws CustomException {
        SqlSession sqlSession = null;
        List<Product> productList = new ArrayList<>();
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            productList = productRepository.scan(sqlSession, product);

            sqlSession.commit();
            return ProductMapper.mapToProductDtoList(productList);
        } catch (Exception e) {
            handleSqlSessionException(e, sqlSession);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Generic SQL execution (for flexibility - allows custom queries)
    public List<ProductDto> executeSQL(SqlCommandDto sqlCommandDto) throws CustomException {
        SqlSession sqlSession = null;
        List<Product> productList = new ArrayList<>();
        try {
            sqlSession = sqlSessionFactory.createSqlSession();
            sqlSession.begin();

            productList = productRepository.executeQuery(sqlSession, sqlCommandDto.getSqlCommand());

            sqlSession.commit();
            return ProductMapper.mapToProductDtoList(productList);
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
