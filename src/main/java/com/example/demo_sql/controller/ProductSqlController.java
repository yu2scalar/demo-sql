package com.example.demo_sql.controller;

import com.example.demo_sql.service.ProductSqlService;
import com.example.demo_sql.dto.ProductDto;
import com.example.demo_sql.dto.ApiResponse;
import com.example.demo_sql.dto.ResponseStatusDto;
import com.example.demo_sql.dto.SqlCommandDto;
import com.example.demo_sql.exception.CustomException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RequestMapping(value = "/product-sql")
@RestController
public class ProductSqlController {
    @Autowired
    private ProductSqlService productSqlService;

    // INSERT using SQL
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> insertProduct(@RequestBody ProductDto productDto) {
        ResponseStatusDto status = productSqlService.insertProduct(productDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    // UPSERT using SQL (insert or update if exists)
    @PostMapping("/upsert")
    public ResponseEntity<ApiResponse<Void>> upsertProduct(@RequestBody ProductDto productDto) {
        ResponseStatusDto status = productSqlService.upsertProduct(productDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    // SELECT using SQL (get by key)
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> getProduct(@PathVariable("id") Integer id) {
        ProductDto productDto = ProductDto.builder()
            .id(id)
            .build();
        ProductDto result = productSqlService.getProduct(productDto);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // UPDATE using SQL
    @PutMapping
    public ResponseEntity<ApiResponse<Void>> updateProduct(@RequestBody ProductDto productDto) {
        ResponseStatusDto status = productSqlService.updateProduct(productDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    // DELETE using SQL
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable("id") Integer id) {
        ProductDto productDto = ProductDto.builder()
            .id(id)
            .build();
        ResponseStatusDto status = productSqlService.deleteProduct(productDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    // SELECT with partition key using SQL (returns List)
    @GetMapping("/scan-by-pk/{id}")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getProductByPk(@PathVariable("id") Integer id) {
        ProductDto productDto = ProductDto.builder()
            .id(id)
            .build();
        List<ProductDto> result = productSqlService.getProductListByPk(productDto);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // SELECT * (scan all) using SQL
    @GetMapping("/scan-all")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getProductListAll() {
        List<ProductDto> result = productSqlService.getProductListAll();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // Generic SQL execution endpoint
    @PostMapping("/execute-sql")
    public ResponseEntity<ApiResponse<List<ProductDto>>> executeSQL(@RequestBody SqlCommandDto sqlCommandDto) {
        List<ProductDto> result = productSqlService.executeSQL(sqlCommandDto);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @ExceptionHandler(value = CustomException.class)
    public ResponseEntity<ApiResponse<Void>> handleScalarDbException(CustomException ex) {
        ApiResponse<Void> errorResponse = ApiResponse.error(ex.getErrorCode(), ex.getMessage());
        return switch (ex.getErrorCode()) {
            case 9100, 9400 -> new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
            case 9200, 9300 -> new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
            default -> new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        };
    }
}
