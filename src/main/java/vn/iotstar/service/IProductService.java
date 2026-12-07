package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.entity.Product;

import java.util.List;
import java.util.Optional;

public interface IProductService {
    List<Product> findAll();

    List<Product> findAllOrderByUnitPriceAsc();

    List<Product> findByCategoryId(Long categoryId);

    Page<Product> searchProducts(String keyword, Long categoryId, Pageable pageable);

    Optional<Product> findById(Long id);

    Product save(Product product);

    void deleteById(Long id);

    long count();
}
