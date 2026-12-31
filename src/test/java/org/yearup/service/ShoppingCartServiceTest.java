package org.yearup.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ProductRepository;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

//! These tests prove that the shopping cart adds, updates and clears the right items for the right person,
//! and that shoppers only see what they need to see.
@DataJpaTest
@Import(ShoppingCartService.class)
@Sql(scripts = "classpath:test-insert-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ShoppingCartServiceTest
{
    private static final int GEORGE = 1;
    private static final int ADMIN = 2;

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private EntityManager entityManager;

    private Product abbeyRoad;
    private Product rumours;

    @BeforeEach
    public void findTwoProducts()
    {
        List<Product> products = productRepository.findAll();
        abbeyRoad = products.get(0);
        rumours = products.get(1);
    }

    @Test
    public void addProduct_firstTime_shouldHave_quantityOfOne()
    {
        // arrange
        int productId = abbeyRoad.getProductId();

        // act
        shoppingCartService.addProduct(GEORGE, productId);
        ShoppingCart actual = openCart(GEORGE);

        // assert
        assertEquals(1, actual.getItems().size(), "Because only one product was added.");
        assertEquals(1, actual.get(productId).getQuantity(), "Because it was added for the first time.");
    }

    @Test
    public void addProduct_secondTime_shouldAdd_oneToTheQuantity()
    {
        // arrange
        int productId = abbeyRoad.getProductId();
        shoppingCartService.addProduct(GEORGE, productId);

        // act
        shoppingCartService.addProduct(GEORGE, productId);
        ShoppingCart actual = openCart(GEORGE);

        // assert
        assertEquals(1, actual.getItems().size(), "Because it's the same product, so it should still be one item.");
        assertEquals(2, actual.get(productId).getQuantity(), "Because the same product was added twice.");
    }

    @Test
    public void updateQuantity_shouldChange_theQuantityInTheCart()
    {
        // arrange
        int productId = abbeyRoad.getProductId();
        shoppingCartService.addProduct(GEORGE, productId);

        // act
        shoppingCartService.updateQuantity(GEORGE, productId, 5);
        ShoppingCart actual = openCart(GEORGE);

        // assert
        assertEquals(5, actual.get(productId).getQuantity(), "Because the quantity was changed to 5.");
    }

    @Test
    public void updateQuantity_productNotInCart_shouldChange_nothing()
    {
        // arrange
        int inCart = abbeyRoad.getProductId();
        int notInCart = rumours.getProductId();
        shoppingCartService.addProduct(GEORGE, inCart);

        // act
        shoppingCartService.updateQuantity(GEORGE, notInCart, 3);
        ShoppingCart actual = openCart(GEORGE);

        // assert
        assertFalse(actual.contains(notInCart), "Because updating a quantity should never add a product to the cart.");
        assertEquals(1, actual.get(inCart).getQuantity(), "Because the product that is in the cart wasn't touched.");
    }

    @Test
    public void clearCart_shouldLeave_anEmptyCart()
    {
        // arrange
        shoppingCartService.addProduct(GEORGE, abbeyRoad.getProductId());
        shoppingCartService.addProduct(GEORGE, rumours.getProductId());

        // act
        shoppingCartService.clearCart(GEORGE);
        ShoppingCart actual = openCart(GEORGE);

        // assert
        assertTrue(actual.getItems().isEmpty(), "Because everything in the cart was cleared.");
    }

    @Test
    public void clearCart_shouldNotClear_someoneElsesCart()
    {
        // arrange
        shoppingCartService.addProduct(GEORGE, abbeyRoad.getProductId());
        shoppingCartService.addProduct(ADMIN, abbeyRoad.getProductId());

        // act
        shoppingCartService.clearCart(GEORGE);

        // assert
        assertTrue(openCart(GEORGE).getItems().isEmpty(), "Because George cleared their cart.");
        assertEquals(1, openCart(ADMIN).getItems().size(), "Because the admin didn't clear theirs.");
    }

    @Test
    public void getByUserId_shouldShow_theRightProductAndTotal()
    {
        // arrange
        int productId = abbeyRoad.getProductId();
        shoppingCartService.addProduct(GEORGE, productId);
        shoppingCartService.updateQuantity(GEORGE, productId, 2);

        // act
        ShoppingCart actual = openCart(GEORGE);

        // assert
        assertEquals("The Beatles - Abbey Road Vinyl", actual.get(productId).getProduct().getName(), "Because the join brings in the whole product.");
        assertEquals(new BigDecimal("59.98"), actual.getTotal(), "Because 2 copies of Abbey Road at 29.99 are 59.98.");
    }

    @Test
    public void getByUserId_shouldNotShow_idsThatShoppersDontNeed()
    {
        // arrange
        shoppingCartService.addProduct(GEORGE, abbeyRoad.getProductId());

        // act
        String json = new ObjectMapper().writeValueAsString(openCart(GEORGE));

        // assert
        assertTrue(json.contains("The Beatles - Abbey Road Vinyl"), "Because the shopper should see the product.");
        assertFalse(json.contains("userId"), "Because shoppers don't need to see the user id.");
        assertFalse(json.contains("cartItemId"), "Because shoppers don't need to see the database row's id.");
    }

    //! Saves everything and then forgets it, so the cart is read fresh from the database like a new request.
    //! Without this, the test would get the saved cart item back from memory, before the join fills in its product.
    private ShoppingCart openCart(int userId)
    {
        entityManager.flush();
        entityManager.clear();
        return shoppingCartService.getByUserId(userId);
    }
}
