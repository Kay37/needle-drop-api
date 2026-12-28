package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;

import java.math.BigDecimal;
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

    @Test
    public void update_shouldSave_everyField()
    {
        // arrange
        int productId = productService.search(null, null, null, null).get(0).getProductId();
        Product changes = new Product(0, "New Name", new BigDecimal("12.34"), 3, "New description", "New subcategory", 77, true, "new-image.jpg");

        // act
        productService.update(productId, changes);
        Product actual = productService.getById(productId);

        // assert
        assertEquals("New Name", actual.getName(), "Because the name was changed.");
        assertEquals(new BigDecimal("12.34"), actual.getPrice(), "Because the price was changed.");
        assertEquals(3, actual.getCategoryId(), "Because the category was changed.");
        assertEquals("New description", actual.getDescription(), "Because the description was changed.");
        assertEquals("New subcategory", actual.getSubCategory(), "Because the subcategory was changed.");
        assertEquals(77, actual.getStock(), "Because the stock was changed.");
        assertTrue(actual.isFeatured(), "Because the product was changed to featured.");
        assertEquals("new-image.jpg", actual.getImageUrl(), "Because the image was changed.");
    }
}
