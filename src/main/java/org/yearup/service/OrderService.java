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
            orderRepository.save(order);
            shoppingCart.getItems().values().forEach(item -> {
                OrderLineItem orderLineItem = new OrderLineItem();
                orderLineItem.setOrderId(order.getOrderId());
                orderLineItem.setProductId(item.getProductId());
                orderLineItem.setQuantity(item.getQuantity());
                orderLineItem.setSalesPrice(item.getProduct().getPrice());
                orderLineItem.setDiscount(BigDecimal.ZERO);
                orderLineItemRepository.save(orderLineItem);
            });
            shoppingCartService.clearCart(userId);
            return order;
        }

    }
}
