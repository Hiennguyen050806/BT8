package vn.iotstar.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.ApiResponse;
import vn.iotstar.entity.Category;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IStorageService;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/category")
public class CategoryApiController {

    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public CategoryApiController(ICategoryService categoryService, IStorageService storageService) {
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAllCategory() {
        return ResponseEntity.ok(new ApiResponse(true, "Thành công", categoryService.findAll()));
    }

    @PostMapping("/getCategory")
    public ResponseEntity<ApiResponse> getCategory(@RequestParam("id") Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            return ResponseEntity.ok(new ApiResponse(true, "Thành công", category.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse(false, "Không tìm thấy Category", null));
    }

    @PostMapping("/addCategory")
    public ResponseEntity<ApiResponse> addCategory(
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "iconText", required = false) String iconText,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        if (!StringUtils.hasText(categoryName)) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Tên danh mục không được để trống", null));
        }
        Optional<Category> optCategory = categoryService.findByCategoryName(categoryName.trim());
        if (optCategory.isPresent()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Category đã tồn tại trong hệ thống", optCategory.get()));
        }

        Category category = new Category();
        category.setCategoryName(categoryName.trim());
        if (icon != null && !icon.isEmpty()) {
            String filename = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, filename);
            category.setIcon("/images/" + filename);
        } else if (StringUtils.hasText(iconText)) {
            category.setIcon(iconText.trim());
        } else {
            category.setIcon("fa-solid fa-folder");
        }

        Category saved = categoryService.save(category);
        return ResponseEntity.ok(new ApiResponse(true, "Thêm thành công", saved));
    }

    @PutMapping("/updateCategory")
    public ResponseEntity<ApiResponse> updateCategory(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "iconText", required = false) String iconText,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Không tìm thấy Category", null));
        }

        Category existing = optCategory.get();
        if (StringUtils.hasText(categoryName)) {
            existing.setCategoryName(categoryName.trim());
        }
        if (icon != null && !icon.isEmpty()) {
            String filename = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, filename);
            existing.setIcon("/images/" + filename);
        } else if (StringUtils.hasText(iconText)) {
            existing.setIcon(iconText.trim());
        }

        Category updated = categoryService.save(existing);
        return ResponseEntity.ok(new ApiResponse(true, "Cập nhật thành công", updated));
    }

    @DeleteMapping("/deleteCategory")
    public ResponseEntity<ApiResponse> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Không tìm thấy Category", null));
        }
        categoryService.deleteById(categoryId);
        return ResponseEntity.ok(new ApiResponse(true, "Xóa thành công", optCategory.get()));
    }
}
