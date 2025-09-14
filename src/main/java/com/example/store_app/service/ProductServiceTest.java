package com.example.store_app.service;

import com.example.store_app.dto.ProductDto;
import com.example.store_app.entity.Category;
import com.example.store_app.entity.Product;
import com.example.store_app.entity.Rating;
import com.example.store_app.mapper.ProductMapper;
import com.example.store_app.repository.CategoryRepository;
import com.example.store_app.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ExternalApiService externalApiService;

    @InjectMocks
    private ProductService productService;

    @Test
    void testGetProductById() {
        Long productId = 1L;
        Product product = createTestProduct(productId);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProductById(productId);

        assertTrue(result.isPresent());
        assertEquals(productId, result.get().getId());
    }

    @Test
    void testGetAllProducts() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Product> products = List.of(createTestProduct(1L), createTestProduct(2L));
        Page<Product> page = new PageImpl<>(products, pageable, products.size());

        when(productRepository.findAll(pageable)).thenReturn(page);

        Page<Product> result = productService.getAllProducts(pageable);

        assertEquals(2, result.getTotalElements());
    }

    @Test
    void testCreateProduct() {
        ProductDto productDto = createTestProductDto();
        Product product = createTestProduct(1L);
        Category category = Category.builder().id(1L).name("electronics").build();

        when(categoryRepository.findByName("electronics")).thenReturn(Optional.of(category));
        when(productMapper.toEntity(productDto)).thenReturn(product);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product result = productService.createProduct(productDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void testDeleteProduct() {
        Long productId = 1L;

        when(productRepository.existsById(productId)).thenReturn(true);

        boolean result = productService.deleteProduct(productId);

        assertTrue(result);
        verify(productRepository, times(1)).deleteById(productId);
    }

    private Product createTestProduct(Long id) {
        return Product.builder()
                .id(id)
                .title("Test Product")
                .price(new BigDecimal("99.99"))
                .description("Test Description")
                .category(Category.builder().name("electronics").build())
                .image("test.jpg")
                .rating(Rating.builder().rate(4.5).count(100).build())
                .build();
    }

    private ProductDto createTestProductDto() {
        ProductDto.RatingDto ratingDto = new ProductDto.RatingDto(4.5, 100);

        return ProductDto.builder()
                .id(1L)
                .title("Test Product")
                .price(new BigDecimal("99.99"))
                .description("Test Description")
                .category("electronics")
                .image("test.jpg")
                .rating(ratingDto)
                .build();
    }
}