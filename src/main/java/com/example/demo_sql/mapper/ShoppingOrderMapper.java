package com.example.demo_sql.mapper;

import com.example.demo_sql.model.ShoppingOrder;
import com.example.demo_sql.dto.ShoppingOrderDto;
import java.util.ArrayList;
import java.util.List;
import org.modelmapper.ModelMapper;

public class ShoppingOrderMapper {
    private static final ModelMapper modelMapper = new ModelMapper();

    // Convert Model to DTO
    public static ShoppingOrderDto mapToShoppingOrderDto(ShoppingOrder order) {
        return modelMapper.map(order, ShoppingOrderDto.class);
    }

    // Convert DTO to Model
    public static ShoppingOrder mapToShoppingOrder(ShoppingOrderDto orderDto) {
        return modelMapper.map(orderDto, ShoppingOrder.class);
    }

    // Convert Model List to DTO List
    public static List<ShoppingOrderDto> mapToShoppingOrderDtoList(List<ShoppingOrder> orderList) {
        List<ShoppingOrderDto> orderDtoList = new ArrayList<>();
        for (ShoppingOrder order : orderList) {
            orderDtoList.add(mapToShoppingOrderDto(order));
        }
        return orderDtoList;
    }
}