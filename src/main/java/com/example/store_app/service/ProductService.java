package com.example.store_app.service;

import com.example.store_app.dto.ProductDto;
import com.example.store_app.entity.Category;
import com.example.store_app.entity.Product;
import com.example.store_app.enums.SortDirection;
import com.example.store_app.mapper.ProductMapper;
import com.example.store_app.repository.CategoryRepository;
import com.example.store_app.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final ExternalApiService externalApiService;

    @Transactional
    public void importProducts() {
        List<ProductDto> productDtos = externalApiService.fetchProducts();

        for (ProductDto dto : productDtos) {
            Category category = categoryRepository.findByName(dto.getCategory())
                    .orElseGet(() -> categoryRepository.save(
                            Category.builder().name(dto.getCategory()).build()));

            Product product = productMapper.toEntity(dto);
            product.setCategory(category);

            productRepository.save(product);
        }

        log.info("Imported {} products", productDtos.size());
    }

    @Transactional
    public void syncProducts() {
        List<ProductDto> externalProducts = externalApiService.fetchProducts();

        for (ProductDto externalProduct : externalProducts) {
            Optional<Product> existingProduct = productRepository.findById(externalProduct.getId());

            Category category = categoryRepository.findByName(externalProduct.getCategory())
                    .orElseGet(() -> categoryRepository.save(
                            Category.builder().name(externalProduct.getCategory()).build()));

            Product product = productMapper.toEntity(externalProduct);
            product.setCategory(category);

            productRepository.save(product);
        }

        log.info("Synchronized {} products", externalProducts.size());
    }

    @Transactional
    public Product createProduct(ProductDto productDto) {
        Category category = categoryRepository.findByName(productDto.getCategory())
                .orElseGet(() -> categoryRepository.save(
                        Category.builder().name(productDto.getCategory()).build()));

        Product product = productMapper.toEntity(productDto);
        product.setCategory(category);

        return productRepository.save(product);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Page<Product> getProductsByCategory(String categoryName, Pageable pageable) {
        return productRepository.findByCategoryName(categoryName, pageable);
    }

    public Page<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.findByPriceBetween(minPrice, maxPrice, pageable);
    }

    public Page<Product> getProductsByCategoryAndPriceRange(String categoryName,
                                                            BigDecimal minPrice,
                                                            BigDecimal maxPrice,
                                                            Pageable pageable) {
        return productRepository.findByCategoryNameAndPriceBetween(categoryName, minPrice, maxPrice, pageable);
    }

    public Page<Product> getProductsWithFilters(BigDecimal minPrice, BigDecimal maxPrice,
                                                String category, Pageable pageable) {
        Specification<Product> spec = Specification.<Product>where(null);

        if (category != null && !category.trim().isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("category").get("name"), category));
        }

        if (minPrice != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }

        if (maxPrice != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }
        return productRepository.findAll(spec, pageable);
    }

    @Transactional
    public Optional<Product> updateProduct(Long id, ProductDto productDto) {
        return productRepository.findById(id).map(existingProduct -> {
            Category category = categoryRepository.findByName(productDto.getCategory())
                    .orElseGet(() -> categoryRepository.save(
                            Category.builder().name(productDto.getCategory()).build()));

            Product updatedProduct = productMapper.toEntity(productDto);
            updatedProduct.setId(id);
            updatedProduct.setCategory(category);
            updatedProduct.setCreatedAt(existingProduct.getCreatedAt());

            return productRepository.save(updatedProduct);
        });
    }

    @Transactional
    public boolean deleteProduct(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<String> getUniqueCategories() {
        return categoryRepository.findAllUniqueCategoryNames();
    }

    public List<Product> getProductsWithSorting(String priceSort, String categorySort) {
        try {
            // 1. Только категория - группировка по категориям
            if (priceSort == null && categorySort != null) {
                SortDirection categoryDirection = SortDirection.fromValue(categorySort);
                boolean categoryAsc = categoryDirection == SortDirection.A_Z;
                return categoryAsc ?
                        productRepository.findAllSortedByCategoryAsc() :
                        productRepository.findAllSortedByCategoryDesc();
            }

            // 2. Только цена - простая сортировка по цене (без группировки)
            if (priceSort != null && categorySort == null) {
                SortDirection priceDirection = SortDirection.fromValue(priceSort);
                boolean priceAsc = priceDirection == SortDirection.LOWEST;
                return priceAsc ?
                        productRepository.findProductsOrderByPriceAsc() :
                        productRepository.findProductsOrderByPriceDesc();
            }

            // 3. Оба параметра - сначала категория (группировка), потом цена внутри категории
            if (priceSort != null && categorySort != null) {
                SortDirection priceDirection = SortDirection.fromValue(priceSort);
                SortDirection categoryDirection = SortDirection.fromValue(categorySort);

                boolean priceAsc = priceDirection == SortDirection.LOWEST;
                boolean categoryAsc = categoryDirection == SortDirection.A_Z;

                if (categoryAsc && priceAsc) {
                    return productRepository.findAllSortedByCategoryAscPriceAsc();
                } else if (categoryAsc) {
                    return productRepository.findAllSortedByCategoryAscPriceDesc();
                } else if (priceAsc) {
                    return productRepository.findAllSortedByCategoryDescPriceAsc();
                } else {
                    return productRepository.findAllSortedByCategoryDescPriceDesc();
                }
            }

            // 4. Без параметров - без сортировки
            return productRepository.findAll();

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid sort parameter. Use 'lowest'/'highest' for price and 'a-z'/'z-a' for category");
        }
    }
}