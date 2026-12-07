package vn.iotstar.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.IProductService;

import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> findAllOrderByUnitPriceAsc() {
        return productRepository.findAllByOrderByUnitPriceAsc();
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        return productRepository.findByCategory_CategoryIdOrderByUnitPriceAsc(categoryId);
    }

    @Override
    public Page<Product> searchProducts(String keyword, Long categoryId, Pageable pageable) {
        boolean hasKeyword = StringUtils.hasText(keyword);
        if (hasKeyword && categoryId != null) {
            return productRepository.findByProductNameContainingIgnoreCaseAndCategory_CategoryId(
                    keyword.trim(), categoryId, pageable);
        } else if (hasKeyword) {
            return productRepository.findByProductNameContainingIgnoreCase(keyword.trim(), pageable);
        } else if (categoryId != null) {
            return productRepository.findByCategory_CategoryId(categoryId, pageable);
        }
        return productRepository.findAll(pageable);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Product save(Product product) {
        return productRepository.save(product);
    }

    @Override
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public long count() {
        return productRepository.count();
    }
}
