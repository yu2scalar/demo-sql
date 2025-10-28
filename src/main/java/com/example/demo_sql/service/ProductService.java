package com.example.demo_sql.service;

import com.example.demo_sql.model.Product;
import com.example.demo_sql.dto.ProductDto;
import com.example.demo_sql.dto.ResponseStatusDto;
import com.example.demo_sql.exception.CustomException;
import com.example.demo_sql.mapper.ProductMapper;
import com.example.demo_sql.repository.ProductRepository;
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
public class ProductService {
    DistributedTransactionManager manager;

    @Autowired
    ProductRepository productRepository;

    public ProductService(DistributedTransactionManager manager) throws InstantiationException, IllegalAccessException {
        this.manager = manager;
    }

    // Create Record
    public ResponseStatusDto insertProduct(ProductDto productDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            transaction = manager.start();
            product = productRepository.insertProduct(transaction, product);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Upsert Record
    public ResponseStatusDto upsertProduct(ProductDto productDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            transaction = manager.start();
            product = productRepository.upsertProduct(transaction, product);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Retrieve Record
    public ProductDto getProduct(ProductDto productDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            transaction = manager.start();
            product = productRepository.getProduct(transaction, product);
            transaction.commit();
            return ProductMapper.mapToProductDto(product);
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Update Record
    public ResponseStatusDto updateProduct(ProductDto productDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            transaction = manager.start();
            product = productRepository.updateProduct(transaction, product);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Delete Record
    public ResponseStatusDto deleteProduct(ProductDto productDto) throws CustomException {
        DistributedTransaction transaction = null;
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            transaction = manager.start();
            productRepository.deleteProduct(transaction, product);
            transaction.commit();
            return ResponseStatusDto.builder().code(0).message("").build();
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Retrieve All Records
    public List<ProductDto> getProductListAll() throws CustomException {
        DistributedTransaction transaction = null;
        List<Product> productList = new ArrayList<>();
        try {
            transaction = manager.start();
            productList = productRepository.getProductListAll(transaction);
            transaction.commit();
            return ProductMapper.mapToProductDtoList(productList);
        } catch (Exception e) {
            handleTransactionException(e, transaction);
            throw new CustomException(e, determineErrorCode(e));
        }
    }

    // Retrieve Records by Partition Key
    public List<ProductDto> getProductListByPk(ProductDto productDto) throws CustomException {
        DistributedTransaction transaction = null;
        List<Product> productList = new ArrayList<>();
        try {
            Product product = ProductMapper.mapToProduct(productDto);
            Key partitionKey = product.getPartitionKey();
            transaction = manager.start();
            productList = productRepository.getProductListByPk(transaction, partitionKey);
            transaction.commit();
            return ProductMapper.mapToProductDtoList(productList);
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