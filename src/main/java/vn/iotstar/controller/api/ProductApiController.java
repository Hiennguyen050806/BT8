package vn.iotstar.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.ApiResponse;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/product")
public class ProductApiController {

    private final IProductService productService;
    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public ProductApiController(IProductService productService,
                                ICategoryService categoryService,
                                IStorageService storageService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAllProduct() {
        return ResponseEntity.ok(new ApiResponse(true, "Thành công", productService.findAll()));
    }

    @PostMapping("/getProduct")
    public ResponseEntity<ApiResponse> getProduct(@RequestParam("id") Long id) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            return ResponseEntity.ok(new ApiResponse(true, "Thành công", product.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse(false, "Không tìm thấy Product", null));
    }

    @PostMapping("/addProduct")
    public ResponseEntity<ApiResponse> addProduct(
            @RequestParam("productName") String productName,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status,
            @RequestParam(value = "images", required = false) String images,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Không tìm thấy Category với ID: " + categoryId, null));
        }

        Product product = new Product();
        product.setProductName(productName.trim());
        product.setUnitPrice(unitPrice != null ? unitPrice : 0.0);
        product.setDiscount(discount != null ? discount : 0.0);
        product.setDescription(StringUtils.hasText(description) ? description.trim() : "Chưa có mô tả");
        product.setQuantity(quantity != null ? quantity : 0);
        product.setStatus(status != null ? status : (short) 1);
        product.setCategory(optCategory.get());
        product.setCreateDate(new Date());

        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, filename);
            product.setImages("/images/" + filename);
        } else if (StringUtils.hasText(images)) {
            product.setImages(images.trim());
        } else {
            product.setImages("");
        }

        Product saved = productService.save(product);
        return ResponseEntity.ok(new ApiResponse(true, "Thêm sản phẩm thành công", saved));
    }

    @PutMapping("/updateProduct")
    public ResponseEntity<ApiResponse> updateProduct(
            @RequestParam("productId") Long productId,
            @RequestParam("productName") String productName,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status,
            @RequestParam(value = "images", required = false) String images,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {

        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Không tìm thấy Product", null));
        }
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Không tìm thấy Category với ID: " + categoryId, null));
        }

        Product existing = optProduct.get();
        existing.setProductName(productName.trim());
        existing.setUnitPrice(unitPrice != null ? unitPrice : existing.getUnitPrice());
        existing.setDiscount(discount != null ? discount : existing.getDiscount());
        existing.setDescription(StringUtils.hasText(description) ? description.trim() : existing.getDescription());
        existing.setQuantity(quantity != null ? quantity : existing.getQuantity());
        existing.setStatus(status != null ? status : existing.getStatus());
        existing.setCategory(optCategory.get());

        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, filename);
            existing.setImages("/images/" + filename);
        } else if (StringUtils.hasText(images)) {
            existing.setImages(images.trim());
        }

        Product updated = productService.save(existing);
        return ResponseEntity.ok(new ApiResponse(true, "Cập nhật sản phẩm thành công", updated));
    }

    @DeleteMapping("/deleteProduct")
    public ResponseEntity<ApiResponse> deleteProduct(@RequestParam("productId") Long productId) {
        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Không tìm thấy Product", null));
        }
        productService.deleteById(productId);
        return ResponseEntity.ok(new ApiResponse(true, "Xóa sản phẩm thành công", optProduct.get()));
    }
}
