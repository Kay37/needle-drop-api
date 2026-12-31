package org.yearup.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.models.Product;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Import({OrderService.class, ShoppingCartService.class, ProfileService.class})
@Sql(scripts = "classpath:test-insert-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class OrderServiceTest
{
    private static final int GEORGE = 1;

    @Autowired
    private OrderService orderService;

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderLineItemRepository orderLineItemRepository;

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
    public void checkout_shouldKeep_theRightQuantities()
    {
        // arrange
        fillCartWithTwoAbbeyRoadsAndOneRumours();

        // act
        Order order = orderService.checkout(GEORGE);
        startFresh();

        // assert
        assertEquals(2, orderLineItemRepository.findAll().size(), "Because each different product gets its own row.");
        assertEquals(2, findLineItem(order, abbeyRoad).getQuantity(), "Because George bought 2 copies of Abbey Road.");
        assertEquals(1, findLineItem(order, rumours).getQuantity(), "Because George bought 1 copy of Rumours.");
    }

    @Test
    public void checkout_shouldLeave_anEmptyCart()
    {
        // arrange
        fillCartWithTwoAbbeyRoadsAndOneRumours();

        // act
        orderService.checkout(GEORGE);
        startFresh();

        // assert
        assertTrue(shoppingCartService.getByUserId(GEORGE).getItems().isEmpty(), "Because everything in the cart was bought.");
    }

    @Test
    public void checkout_emptyCart_shouldGive_badRequest_andSaveNothing()
    {
        // arrange: George's cart starts out empty

        // act
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> orderService.checkout(GEORGE));

        // assert
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode(), "Because there is nothing to buy.");
        assertEquals(0, orderRepository.count(), "Because no order should be saved for an empty cart.");
        assertEquals(0, orderLineItemRepository.count(), "Because there were no items to save.");
    }

    @Test
    public void checkout_shouldKeep_theOldPrice_whenTheProductPriceChanges()
    {
        // arrange
        fillCartWithTwoAbbeyRoadsAndOneRumours();
        Order order = orderService.checkout(GEORGE);
        startFresh();

        // act
        Product onSale = productRepository.findById(abbeyRoad.getProductId()).orElseThrow();
        onSale.setPrice(new BigDecimal("24.99"));
        productRepository.save(onSale);
        startFresh();

        // assert
        Product actual = productRepository.findById(abbeyRoad.getProductId()).orElseThrow();
        assertEquals(new BigDecimal("24.99"), actual.getPrice(), "Because the store lowered the price.");
        assertEquals(new BigDecimal("29.99"), findLineItem(order, abbeyRoad).getSalesPrice(), "Because an order is a receipt, so it keeps the price George paid.");
    }

    private void fillCartWithTwoAbbeyRoadsAndOneRumours()
    {
        shoppingCartService.addProduct(GEORGE, abbeyRoad.getProductId());
        shoppingCartService.updateQuantity(GEORGE, abbeyRoad.getProductId(), 2);
        shoppingCartService.addProduct(GEORGE, rumours.getProductId());
        startFresh();
    }

    // Saves everything and then forgets it, so the next read comes from the database like a new request.
    private void startFresh()
    {
        entityManager.flush();
        entityManager.clear();
    }

    // Finds the row for one product in one order.
    private OrderLineItem findLineItem(Order order, Product product)
    {
        return orderLineItemRepository.findAll().stream()
                .filter(item -> item.getOrderId() == order.getOrderId() && item.getProductId() == product.getProductId())
                .findFirst()
                .orElseThrow();
    }
}
