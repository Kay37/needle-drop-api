package org.yearup.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService {
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId) {
        ShoppingCart shoppingCart = new ShoppingCart();
        List<CartItem> itemsInCart = shoppingCartRepository.findByUserId(userId);
        itemsInCart.forEach(cartItem -> {
            ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
            shoppingCartItem.setProduct(cartItem.getProduct());
            shoppingCartItem.setQuantity(cartItem.getQuantity());
            shoppingCart.add(shoppingCartItem);
        });
        return shoppingCart;
    }

    public void addProduct(int userId, int productId) {
        if (shoppingCartRepository.findByUserIdAndProductId(userId, productId) == null) {
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
            cartItem.setQuantity(1);
            shoppingCartRepository.save(cartItem);
        } else {
            CartItem addedProduct = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
            addedProduct.setQuantity(addedProduct.getQuantity() + 1);
            shoppingCartRepository.save(addedProduct);
        }
    }

    @Transactional
    public void clearCart(int userId) {
        shoppingCartRepository.deleteByUserId(userId);
    }

    public void updateQuantity(int userId, int productId, int quantity) {
        CartItem cartItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (cartItem != null) {
            cartItem.setQuantity(quantity);
            shoppingCartRepository.save(cartItem);
        }

    }

}
