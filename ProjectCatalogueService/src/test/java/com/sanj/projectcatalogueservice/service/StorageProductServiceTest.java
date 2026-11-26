package com.sanj.projectcatalogueservice.service;

import com.sanj.projectcatalogueservice.dto.CategoryDto;
import com.sanj.projectcatalogueservice.dto.ProductDto;
import com.sanj.projectcatalogueservice.mapper.ProductMapper;
import com.sanj.projectcatalogueservice.model.Category;
import com.sanj.projectcatalogueservice.model.Product;
import com.sanj.projectcatalogueservice.model.enums.State;
import com.sanj.projectcatalogueservice.repository.CategoryRepository;
import com.sanj.projectcatalogueservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class StorageProductServiceTest {

    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private StorageProductService service;
    private Product product;

    @BeforeEach
    public void setup() {
        productRepository = mock(ProductRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        // Real mapper, mocked repositories: no Spring context and no database involved
        service = new StorageProductService(productRepository, categoryRepository, new ProductMapper());

        Category category = new Category();
        category.setName("beauty");
        category.setDescription("Beauty products");

        product = new Product();
        product.setId(1L);
        product.setName("Mascara");
        product.setPrice(new BigDecimal("9.99"));
        product.setDescription("Volumizing");
        product.setImageUrl("http://img/1.png");
        product.setCategory(category);
        product.setState(State.ACTIVE);
    }

    private void givenProductExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    public void whenOnlyPricePatched_thenOnlyPriceChanges() {
        givenProductExists();
        ProductDto patch = new ProductDto();
        patch.setPrice(new BigDecimal("5.00"));

        Product result = service.patchProduct(1L, patch);

        assertNotNull(result);
        assertEquals(new BigDecimal("5.00"), result.getPrice());
        assertEquals("Mascara", result.getName());
        assertEquals("Volumizing", result.getDescription());
        assertEquals("http://img/1.png", result.getImageUrl());
        assertEquals("beauty", result.getCategory().getName());
        assertNotNull(result.getLasUpdatedAt());
        verify(productRepository).save(product);
        verifyNoInteractions(categoryRepository);
    }

    @Test
    public void whenPatchIsEmpty_thenProductIsUnchanged() {
        givenProductExists();

        Product result = service.patchProduct(1L, new ProductDto());

        assertEquals("Mascara", result.getName());
        assertEquals(new BigDecimal("9.99"), result.getPrice());
        assertEquals("Volumizing", result.getDescription());
        assertEquals("http://img/1.png", result.getImageUrl());
        assertEquals("beauty", result.getCategory().getName());
        verify(productRepository).save(product);
    }

    @Test
    public void whenProductMissing_thenReturnsNullAndDoesNotSave() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        Product result = service.patchProduct(1L, new ProductDto());

        assertNull(result);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoInteractions(categoryRepository);
    }

    @Test
    public void whenProductInactive_thenReturnsNullAndDoesNotSave() {
        product.setState(State.INACTIVE);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductDto patch = new ProductDto();
        patch.setPrice(new BigDecimal("5.00"));
        Product result = service.patchProduct(1L, patch);

        assertNull(result);
        assertEquals(new BigDecimal("9.99"), product.getPrice());
        verify(productRepository, never()).save(any(Product.class));
        verifyNoInteractions(categoryRepository);
    }

    @Test
    public void whenCategoryPatchedAndExists_thenExistingCategoryIsUsed() {
        givenProductExists();
        Category existingCategory = new Category();
        existingCategory.setName("skincare");
        existingCategory.setDescription("Old description");
        when(categoryRepository.findByName("skincare")).thenReturn(Optional.of(existingCategory));

        CategoryDto categoryPatch = new CategoryDto();
        categoryPatch.setName("skincare");
        categoryPatch.setDescription("Skin products");
        ProductDto patch = new ProductDto();
        patch.setCategory(categoryPatch);

        Product result = service.patchProduct(1L, patch);

        assertSame(existingCategory, result.getCategory());
        verify(categoryRepository).findByName("skincare");
        verify(productRepository).save(product);
    }

    @Test
    public void whenCategoryPatchedAndMissing_thenNewCategoryIsCreated() {
        givenProductExists();
        when(categoryRepository.findByName("skincare")).thenReturn(Optional.empty());

        CategoryDto categoryPatch = new CategoryDto();
        categoryPatch.setName("skincare");
        categoryPatch.setDescription("Skin products");
        ProductDto patch = new ProductDto();
        patch.setCategory(categoryPatch);

        Product result = service.patchProduct(1L, patch);

        assertEquals("skincare", result.getCategory().getName());
        assertEquals("Skin products", result.getCategory().getDescription());
        assertEquals(State.ACTIVE, result.getCategory().getState());
        assertNotNull(result.getCategory().getCreatedAt());
        verify(productRepository).save(product);
    }
}
