package com.example.demo_sql.controller;

import com.example.demo_sql.service.ShoppingOrderSqlService;
import com.example.demo_sql.dto.ShoppingOrderDto;
import com.example.demo_sql.dto.ApiResponse;
import com.example.demo_sql.dto.ResponseStatusDto;
import com.example.demo_sql.dto.SqlCommandDto;
import com.example.demo_sql.exception.CustomException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RequestMapping(value = "/shopping-order-sql")
@RestController
public class ShoppingOrderSqlController {
    @Autowired
    private ShoppingOrderSqlService orderSqlService;

    // INSERT using SQL
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> insertShoppingOrder(@RequestBody ShoppingOrderDto orderDto) {
        ResponseStatusDto status = orderSqlService.insertShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    // UPSERT using SQL (insert or update if exists)
    @PostMapping("/upsert")
    public ResponseEntity<ApiResponse<Void>> upsertShoppingOrder(@RequestBody ShoppingOrderDto orderDto) {
        ResponseStatusDto status = orderSqlService.upsertShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    // SELECT using SQL (get by key)
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ShoppingOrderDto>> getShoppingOrder(@PathVariable("id") String id) {
        ShoppingOrderDto orderDto = ShoppingOrderDto.builder()
            .id(id)
            .build();
        ShoppingOrderDto result = orderSqlService.getShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // UPDATE using SQL
    @PutMapping
    public ResponseEntity<ApiResponse<Void>> updateShoppingOrder(@RequestBody ShoppingOrderDto orderDto) {
        ResponseStatusDto status = orderSqlService.updateShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    // DELETE using SQL
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteShoppingOrder(@PathVariable("id") String id) {
        ShoppingOrderDto orderDto = ShoppingOrderDto.builder()
            .id(id)
            .build();
        ResponseStatusDto status = orderSqlService.deleteShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    // SELECT with partition key using SQL (returns List)
    @GetMapping("/scan-by-pk/{id}")
    public ResponseEntity<ApiResponse<List<ShoppingOrderDto>>> getShoppingOrderByPk(@PathVariable("id") String id) {
        ShoppingOrderDto orderDto = ShoppingOrderDto.builder()
            .id(id)
            .build();
        List<ShoppingOrderDto> result = orderSqlService.getShoppingOrderListByPk(orderDto);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // SELECT * (scan all) using SQL
    @GetMapping("/scan-all")
    public ResponseEntity<ApiResponse<List<ShoppingOrderDto>>> getShoppingOrderListAll() {
        List<ShoppingOrderDto> result = orderSqlService.getShoppingOrderListAll();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // Generic SQL execution endpoint
    @PostMapping("/execute-sql")
    public ResponseEntity<ApiResponse<List<ShoppingOrderDto>>> executeSQL(@RequestBody SqlCommandDto sqlCommandDto) {
        List<ShoppingOrderDto> result = orderSqlService.executeSQL(sqlCommandDto);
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
