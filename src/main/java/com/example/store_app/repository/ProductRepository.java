package com.example.store_app.repository;

import com.example.store_app.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    Page<Product> findAll(Pageable pageable);

    Optional<Product> findById(Long id);

    @Query("SELECT p FROM Product p WHERE p.category.name = :categoryName")
    Page<Product> findByCategoryName(@Param("categoryName") String categoryName, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    Page<Product> findByPriceBetween(@Param("minPrice") BigDecimal minPrice,
                                     @Param("maxPrice") BigDecimal maxPrice,
                                     Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.category.name = :categoryName AND p.price BETWEEN :minPrice AND :maxPrice")
    Page<Product> findByCategoryNameAndPriceBetween(@Param("categoryName") String categoryName,
                                                    @Param("minPrice") BigDecimal minPrice,
                                                    @Param("maxPrice") BigDecimal maxPrice,
                                                    Pageable pageable);

    boolean existsById(Long id);

    // 1. ТОЛЬКО по категории (группировка) - РАБОТАЕТ ПРАВИЛЬНО
    @Query("SELECT p FROM Product p ORDER BY p.category.name ASC")
    List<Product> findAllSortedByCategoryAsc();

    @Query("SELECT p FROM Product p ORDER BY p.category.name DESC")
    List<Product> findAllSortedByCategoryDesc();

    // 2. ТОЛЬКО по цене (БЕЗ учета категорий)
    @Query(value = "SELECT p.* FROM products p ORDER BY p.price ASC", nativeQuery = true)
    List<Product> findProductsOrderByPriceAsc();

    @Query(value = "SELECT p.* FROM products p ORDER BY p.price DESC", nativeQuery = true)
    List<Product> findProductsOrderByPriceDesc();

    // 3. КОМБИНИРОВАННАЯ: сначала категория, потом цена внутри категории - РАБОТАЕТ ПРАВИЛЬНО
    @Query("SELECT p FROM Product p ORDER BY p.category.name ASC, p.price ASC")
    List<Product> findAllSortedByCategoryAscPriceAsc();

    @Query("SELECT p FROM Product p ORDER BY p.category.name ASC, p.price DESC")
    List<Product> findAllSortedByCategoryAscPriceDesc();

    @Query("SELECT p FROM Product p ORDER BY p.category.name DESC, p.price ASC")
    List<Product> findAllSortedByCategoryDescPriceAsc();

    @Query("SELECT p FROM Product p ORDER BY p.category.name DESC, p.price DESC")
    List<Product> findAllSortedByCategoryDescPriceDesc();
}