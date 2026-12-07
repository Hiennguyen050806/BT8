package vn.iotstar.graphql;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.PageResponse;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

import java.util.List;

@Controller
public class CategoryGraphQLController {

    private final ICategoryService categoryService;
    private final IProductService productService;

    public CategoryGraphQLController(ICategoryService categoryService, IProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @QueryMapping
    public List<Category> categories() {
        return categoryService.findAll();
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryService.findById(id).orElse(null);
    }

    @QueryMapping
    public PageResponse<Category> categoriesPage(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        int pageIndex = (page != null && page >= 0) ? page : 0;
        int pageSize = (size != null && size > 0) ? size : 5;
        Page<Category> result = categoryService.findByCategoryNameContaining(
                keyword, PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.DESC, "categoryId")));
        return new PageResponse<>(
                result.getContent(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        if (input == null || !StringUtils.hasText(input.categoryName())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }
        if (categoryService.findByCategoryName(input.categoryName().trim()).isPresent()) {
            throw new IllegalArgumentException("Danh mục '" + input.categoryName().trim() + "' đã tồn tại");
        }
        Category category = new Category();
        category.setCategoryName(input.categoryName().trim());
        category.setIcon(StringUtils.hasText(input.icon()) ? input.icon().trim() : "fa-solid fa-folder");
        return categoryService.save(category);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category existing = categoryService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với ID: " + id));
        if (input != null && StringUtils.hasText(input.categoryName())) {
            existing.setCategoryName(input.categoryName().trim());
        }
        if (input != null && input.icon() != null && !input.icon().trim().isEmpty()) {
            existing.setIcon(input.icon().trim());
        }
        return categoryService.save(existing);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        if (categoryService.findById(id).isEmpty()) {
            return false;
        }
        categoryService.deleteById(id);
        return true;
    }

    @SchemaMapping(typeName = "Category", field = "products")
    public List<Product> products(Category category) {
        return productService.findByCategoryId(category.getCategoryId());
    }
}
