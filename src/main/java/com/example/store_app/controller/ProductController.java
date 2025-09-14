package com.example.store_app.controller;

import com.example.store_app.dto.ProductDto;
import com.example.store_app.entity.Product;
import com.example.store_app.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Product Management", description = "APIs for managing products")
public class ProductController {

    private final ProductService productService;

    @PostMapping("/import")
    @Operation(summary = "Import products from external API")
    public ResponseEntity<String> importProducts() {
        productService.importProducts();
        return ResponseEntity.ok("Products imported successfully");
    }

    @PostMapping
    @Operation(summary = "Create a new product")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductDto productDto) {
        Product product = productService.createProduct(productDto);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Optional<Product> product = productService.getProductById(id);
        return product.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Get all products with pagination and filtering")
    @Parameters({
            @Parameter(name = "page", description = "Page number (0-based)", example = "0"),
            @Parameter(name = "size", description = "Number of items per page", example = "10"),
            @Parameter(name = "minPrice", description = "Minimum price filter", example = "100.0"),
            @Parameter(name = "maxPrice", description = "Maximum price filter", example = "1000.0"),
            @Parameter(name = "category", description = "Category name filter", example = "electronics"),
            @Parameter(name = "sort", description = "Sort by field: id, price, title. Format: field,direction", example = "price,asc")
    })
    public ResponseEntity<Page<Product>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DecimalMin("0.0") BigDecimal minPrice,
            @RequestParam(required = false) @DecimalMin("0.0") BigDecimal maxPrice,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sort) {

        // Создаем Pageable с сортировкой
        Pageable pageable = createPageable(page, size, sort);
        return ResponseEntity.ok(productService.getProductsWithFilters(minPrice, maxPrice, category, pageable));
    }

    private Pageable createPageable(int page, int size, String sort) {
        if (sort != null && !sort.trim().isEmpty()) {
            try {
                String[] sortParams = sort.split(",");
                String field = sortParams[0];
                Sort.Direction direction = sortParams.length > 1 && "desc".equalsIgnoreCase(sortParams[1])
                        ? Sort.Direction.DESC : Sort.Direction.ASC;
                return PageRequest.of(page, size, Sort.by(direction, field));
            } catch (Exception e) {
                // При ошибке парсинга - используем сортировку по ID
                return PageRequest.of(page, size, Sort.by("id").ascending());
            }
        }
        // Сортировка по умолчанию - по ID
        return PageRequest.of(page, size, Sort.by("id").ascending());
    }

    @GetMapping("/categories")
    @Operation(summary = "Get all unique categories")
    public ResponseEntity<List<String>> getUniqueCategories() {
        return ResponseEntity.ok(productService.getUniqueCategories());
    }

    @GetMapping("/category/{categoryName}")
    @Operation(summary = "Get products by category")
    public ResponseEntity<Page<Product>> getProductsByCategory(
            @PathVariable String categoryName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(productService.getProductsByCategory(categoryName, pageable));
    }

    @GetMapping("/sorted")
    @Operation(summary = "Get products sorted by price and category")
    @Parameters({
            @Parameter(name = "priceSort", description = "Sort by price: 'lowest' (ascending) or 'highest' (descending)",
                    example = "lowest", schema = @Schema(allowableValues = {"lowest", "highest"})),
            @Parameter(name = "categorySort", description = "Sort by category: 'a-z' (ascending) or 'z-a' (descending)",
                    example = "a-z", schema = @Schema(allowableValues = {"a-z", "z-a"}))
    })
    public ResponseEntity<List<Product>> getSortedProducts(
            @RequestParam(required = false) String priceSort,
            @RequestParam(required = false) String categorySort) {

        return ResponseEntity.ok(productService.getProductsWithSorting(priceSort, categorySort));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product by ID")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDto productDto) {

        Optional<Product> updatedProduct = productService.updateProduct(id, productDto);
        return updatedProduct.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product by ID")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        boolean deleted = productService.deleteProduct(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}