package vn.iotstar.dto;

public record ProductInput(
        String productName,
        Integer quantity,
        Double unitPrice,
        String images,
        String description,
        Double discount,
        Integer status,
        Long categoryId
) {
}
