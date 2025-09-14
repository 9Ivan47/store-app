package com.example.store_app.mapper;

import com.example.store_app.dto.ProductDto;
import com.example.store_app.entity.Category;
import com.example.store_app.entity.Product;
import com.example.store_app.entity.Rating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "category.name", target = "category")
    @Mapping(source = "rating", target = "rating")
    ProductDto toDto(Product product);

    @Mapping(source = "category", target = "category", qualifiedByName = "mapCategory")
    @Mapping(source = "rating", target = "rating", qualifiedByName = "mapRating")
    Product toEntity(ProductDto productDto);

    @Named("mapCategory")
    default Category mapCategory(String categoryName) {
        if (categoryName == null) {
            return null;
        }
        return Category.builder().name(categoryName).build();
    }

    @Named("mapRating")
    default Rating mapRating(ProductDto.RatingDto ratingDto) {
        if (ratingDto == null) {
            return null;
        }
        return Rating.builder()
                .rate(ratingDto.getRate())
                .count(ratingDto.getCount())
                .build();
    }
}