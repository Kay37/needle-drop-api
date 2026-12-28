package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

//! These tests prove that our product search works as intended and returns every matching product.
//! They're there to catch the search bug where only featured products came back.
@DataJpaTest
@Import(ProductService.class)
@Sql(scripts = "classpath:test-insert-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ProductServiceTest
{
    @Autowired
    private ProductService productService;

    @Test
    public void search_withNoFilters_shouldReturn_everyProduct()
    {
        // arrange
        int productsInTestDatabase = 12;

        // act
        List<Product> actual = productService.search(null, null, null, null);

        // assert
        assertEquals(productsInTestDatabase, actual.size(), "Because no filters were used, so every product matches.");
    }

    @Test
    public void search_byCategory_shouldReturn_everyMatchingProduct()
    {
        // arrange
        int categoryId = 2;
        int productsInCategory = 6;

        // act
        List<Product> actual = productService.search(categoryId, null, null, null);

        // assert
        assertEquals(productsInCategory, actual.size(), "Because 6 products match, so 6 should be returned.");
    }

    @Test
    public void search_shouldReturn_featuredAndNotFeaturedProducts()
    {
        // act
        List<Product> actual = productService.search(null, null, null, null);

        // assert
        assertTrue(actual.stream().anyMatch(p -> p.isFeatured()), "Because featured products should be in the results.");
        assertTrue(actual.stream().anyMatch(p -> !p.isFeatured()), "Because products that aren't featured should be there too.");
    }
}
