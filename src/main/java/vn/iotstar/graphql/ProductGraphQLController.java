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
import vn.iotstar.dto.PageResponse;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Controller
public class ProductGraphQLController {

    private final IProductService productService;
    private final ICategoryService categoryService;

    public ProductGraphQLController(IProductService productService, ICategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @QueryMapping
    public List<Product> products() {
        return productService.findAll();
    }

    @QueryMapping
    public List<Product> productsByPriceAsc() {
        return productService.findAllOrderByUnitPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productService.findByCategoryId(categoryId);
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productService.findById(id).orElse(null);
    }

    @QueryMapping
    public PageResponse<Product> productsPage(
            @Argument String keyword,
            @Argument Long categoryId,
            @Argument String sortDir,
            @Argument Integer page,
            @Argument Integer size) {
        int pageIndex = (page != null && page >= 0) ? page : 0;
        int pageSize = (size != null && size > 0) ? size : 5;
        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(Sort.Direction.DESC, "unitPrice")
                : Sort.by(Sort.Direction.ASC, "unitPrice");
        Page<Product> result = productService.searchProducts(
                keyword, categoryId, PageRequest.of(pageIndex, pageSize, sort));
        return new PageResponse<>(
                result.getContent(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        if (input == null || !StringUtils.hasText(input.productName())) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        Category category = categoryService.findById(input.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với ID: " + input.categoryId()));

        Product product = new Product();
        product.setProductName(input.productName().trim());
        product.setQuantity(input.quantity() != null ? input.quantity() : 0);
        product.setUnitPrice(input.unitPrice() != null ? input.unitPrice() : 0.0);
        product.setImages(StringUtils.hasText(input.images()) ? input.images().trim() : "");
        product.setDescription(StringUtils.hasText(input.description()) ? input.description().trim() : "Chưa có mô tả");
        product.setDiscount(input.discount() != null ? input.discount() : 0.0);
        product.setStatus(input.status() != null ? input.status().shortValue() : (short) 1);
        product.setCreateDate(new Date());
        product.setCategory(category);
        return productService.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product existing = productService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm với ID: " + id));

        if (input.productName() != null && StringUtils.hasText(input.productName())) {
            existing.setProductName(input.productName().trim());
        }
        if (input.quantity() != null) {
            existing.setQuantity(input.quantity());
        }
        if (input.unitPrice() != null) {
            existing.setUnitPrice(input.unitPrice());
        }
        if (input.images() != null && !input.images().trim().isEmpty()) {
            existing.setImages(input.images().trim());
        }
        if (input.description() != null && StringUtils.hasText(input.description())) {
            existing.setDescription(input.description().trim());
        }
        if (input.discount() != null) {
            existing.setDiscount(input.discount());
        }
        if (input.status() != null) {
            existing.setStatus(input.status().shortValue());
        }
        if (input.categoryId() != null) {
            Category category = categoryService.findById(input.categoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với ID: " + input.categoryId()));
            existing.setCategory(category);
        }
        return productService.save(existing);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        if (productService.findById(id).isEmpty()) {
            return false;
        }
        productService.deleteById(id);
        return true;
    }

    @SchemaMapping(typeName = "Product", field = "createDate")
    public String createDate(Product product) {
        if (product.getCreateDate() == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(product.getCreateDate());
    }
}
