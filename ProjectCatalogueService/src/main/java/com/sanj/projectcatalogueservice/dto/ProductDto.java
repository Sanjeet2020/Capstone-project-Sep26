package com.sanj.projectcatalogueservice.dto;

import com.sanj.projectcatalogueservice.model.Category;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductDto {
    private Long id;
    private String name;
    private BigDecimal price; //BigDecimal in prod
    private String description;
    private String imageUrl;
    private CategoryDto category;
}
