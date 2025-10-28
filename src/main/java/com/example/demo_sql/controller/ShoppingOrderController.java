package com.example.demo_sql.controller;

import com.example.demo_sql.service.ShoppingOrderService;
import com.example.demo_sql.dto.ShoppingOrderDto;
import com.example.demo_sql.dto.ApiResponse;
import com.example.demo_sql.dto.ResponseStatusDto;
import com.example.demo_sql.exception.CustomException;
import com.scalar.db.exception.transaction.CrudException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

@RequestMapping(value = "/shopping-order")
@RestController
public class ShoppingOrderController {
    @Autowired
    private ShoppingOrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> insertShoppingOrder(@RequestBody ShoppingOrderDto orderDto) {
        ResponseStatusDto status = orderService.insertShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    @PostMapping("/upsert")
    public ResponseEntity<ApiResponse<Void>> upsertShoppingOrder(@RequestBody ShoppingOrderDto orderDto) {
        ResponseStatusDto status = orderService.upsertShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ShoppingOrderDto>> getShoppingOrder(@PathVariable("id") String id) {
        ShoppingOrderDto orderDto = ShoppingOrderDto.builder()
            .id(id)
            .build();
        ShoppingOrderDto result = orderService.getShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<Void>> updateShoppingOrder(@RequestBody ShoppingOrderDto orderDto) {
        ResponseStatusDto status = orderService.updateShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteShoppingOrder(@PathVariable("id") String id) {
        ShoppingOrderDto orderDto = ShoppingOrderDto.builder()
            .id(id)
            .build();
        ResponseStatusDto status = orderService.deleteShoppingOrder(orderDto);
        return ResponseEntity.ok(ApiResponse.fromResponseStatus(status));
    }

    @GetMapping("/scan-by-pk/{id}")
    public ResponseEntity<ApiResponse<List<ShoppingOrderDto>>> getShoppingOrderByPk(@PathVariable("id") String id) {
        ShoppingOrderDto orderDto = ShoppingOrderDto.builder()
            .id(id)
            .build();
        List<ShoppingOrderDto> result = orderService.getShoppingOrderListByPk(orderDto);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/scan-all")
    public ResponseEntity<ApiResponse<List<ShoppingOrderDto>>> getShoppingOrderListAll() {
        List<ShoppingOrderDto> result = orderService.getShoppingOrderListAll();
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