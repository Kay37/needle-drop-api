package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.models.Profile;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class OrderService {

    private ShoppingCartService shoppingCartService;
    private ProfileService profileService;
    private OrderRepository orderRepository;
    private OrderLineItemRepository orderLineItemRepository;

    public OrderService(ShoppingCartService shoppingCartService, ProfileService profileService, OrderRepository orderRepository, OrderLineItemRepository orderLineItemRepository) {
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
    }

    //? WHAT: This turns the logged in person's cart into a saved order, then empties the cart.
    //? HOW: I get their cart by their user id. If it's empty, they get a 400 Bad Request and no order is made.
    //? Otherwise I make an order with the current time and the address from their profile, and save it.
    //? The cart is a map of product id to cart item, so .values() gives me just the items. Each one becomes
    //? its own order line item row. Then I clear the cart and give the order back.
    //? Shipping is zero for now because the store doesn't calculate shipping yet.
    //? WHY: It's @Transactional, so either all of it happens or none of it does. If something fails
    //? halfway through, it's all undone, so no half-finished orders are left in the database.
    @Transactional
    public Order checkout(int userId) {
        ShoppingCart shoppingCart = shoppingCartService.getByUserId(userId);
        if (shoppingCart.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        } else {
            Profile profile = profileService.getProfileByUserId(userId);
            Order order = new Order();
            order.setUserId(userId);
            order.setDate(LocalDateTime.now());
            order.setAddress(profile.getAddress());
            order.setCity(profile.getCity());
            order.setState(profile.getState());
            order.setZip(profile.getZip());
            order.setShippingAmount(BigDecimal.ZERO);
            //? I save the order before the loop because the database creates the order id when it's saved.
            //? Each line item needs that id to know which order it belongs to. Before the save, the id is just 0.
            orderRepository.save(order);
            shoppingCart.getItems().values().forEach(item -> {
                OrderLineItem orderLineItem = new OrderLineItem();
                orderLineItem.setOrderId(order.getOrderId());
                orderLineItem.setProductId(item.getProductId());
                orderLineItem.setQuantity(item.getQuantity());
                //? I copy the price instead of looking it up from the product later, because an order is a receipt.
                //? If a record sells for $25 on Monday and drops to $20 on Friday, Monday's order still has to say $25.
                //? The address is copied from the profile for the same reason: the customer could move later.
                orderLineItem.setSalesPrice(item.getProduct().getPrice());
                orderLineItem.setDiscount(BigDecimal.ZERO);
                orderLineItemRepository.save(orderLineItem);
            });
            shoppingCartService.clearCart(userId);
            return order;
        }

    }
}
