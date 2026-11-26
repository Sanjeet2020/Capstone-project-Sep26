package com.sanj.projectcatalogueservice.controller;

import com.sanj.projectcatalogueservice.dto.ProductDto;
import com.sanj.projectcatalogueservice.model.Product;
import com.sanj.projectcatalogueservice.service.IProductService;
import com.sanj.projectcatalogueservice.service.PitchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ProductControllerTest {

    private IProductService productService;
    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        productService = mock(IProductService.class);
        PitchService pitchService = mock(PitchService.class);
        // standaloneSetup: no Spring context, no TokenValidationFilter and no database
        mockMvc = MockMvcBuilders.standaloneSetup(new ProductController(productService, pitchService)).build();
    }

    private Product patchedProduct() {
        Product patched = new Product();
        patched.setId(1L);
        patched.setName("Mascara");
        patched.setPrice(new BigDecimal("5.00"));
        patched.setDescription("Volumizing");
        return patched;
    }

    @Test
    public void whenOnlyPriceSent_thenReturns200WithUnchangedFields() throws Exception {
        when(productService.patchProduct(eq(1L), any(ProductDto.class))).thenReturn(patchedProduct());

        mockMvc.perform(patch("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\":5.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.price").value(5.00))
                .andExpect(jsonPath("$.name").value("Mascara"))
                .andExpect(jsonPath("$.description").value("Volumizing"));

        verify(productService).patchProduct(eq(1L), argThat(dto ->
                dto.getPrice() != null
                        && dto.getPrice().compareTo(new BigDecimal("5.00")) == 0
                        && dto.getName() == null
                        && dto.getDescription() == null
                        && dto.getImageUrl() == null
                        && dto.getCategory() == null));
    }

    @Test
    public void whenEmptyBodySent_thenReturns200AndServiceReceivesEmptyPatch() throws Exception {
        when(productService.patchProduct(eq(1L), any(ProductDto.class))).thenReturn(patchedProduct());

        mockMvc.perform(patch("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());

        verify(productService).patchProduct(eq(1L), argThat(dto ->
                dto.getName() == null
                        && dto.getPrice() == null
                        && dto.getDescription() == null
                        && dto.getImageUrl() == null
                        && dto.getCategory() == null));
    }

    @Test
    public void whenCategorySent_thenCategoryIsPassedToService() throws Exception {
        when(productService.patchProduct(eq(1L), any(ProductDto.class))).thenReturn(patchedProduct());

        mockMvc.perform(patch("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":{\"name\":\"skincare\",\"description\":\"Skin products\"}}"))
                .andExpect(status().isOk());

        verify(productService).patchProduct(eq(1L), argThat(dto ->
                dto.getCategory() != null
                        && "skincare".equals(dto.getCategory().getName())
                        && "Skin products".equals(dto.getCategory().getDescription())));
    }

    @Test
    public void whenCategoryHasNoName_thenReturns400AndServiceIsNotCalled() throws Exception {
        mockMvc.perform(patch("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":{}}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        verifyNoInteractions(productService);
    }

    @Test
    public void whenProductMissingOrInactive_thenReturns404() throws Exception {
        when(productService.patchProduct(eq(1L), any(ProductDto.class))).thenReturn(null);

        mockMvc.perform(patch("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\":5.00}"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }
}
