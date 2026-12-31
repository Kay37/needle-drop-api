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
    //? The starter planned to look up each product separately with ProductService. I used a join in CartItem
    //? instead, so every cart row already comes with its product, and I only need the repository here.
    private final ShoppingCartRepository shoppingCartRepository;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository) {
        this.shoppingCartRepository = shoppingCartRepository;
    }

    //? WHAT: This builds the shopping cart that the website shows for one user.
    //? HOW: It finds every cart row with their user id. For each row, it makes a new ShoppingCartItem, copies
    //? in the product and the quantity, and adds it to the cart. The cart stores each one by its product id.
    //? WHY: A CartItem is the database row, with ids that shoppers don't need to see. A ShoppingCartItem only
    //? has what the page shows, and it can work out the line total.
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

    //? First I check if this user already has this product in their cart. If they don't, I make a new cart item
    //? tied to their user id and the product id, with a quantity of 1. If they do, I add 1 to the quantity.
    //? That way the same record twice is one row with a quantity of 2, instead of two separate rows.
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

    //? @Transactional means the whole thing has to go through, or none of the changes take effect. If the
    //? whole cart can't be cleared, then none of the rows get deleted. Spring also requires it for
    //? deleteByUserId, and clearing the cart would fail without it.
    @Transactional
    public void clearCart(int userId) {
        shoppingCartRepository.deleteByUserId(userId);
    }

    //? This changes how many of a product are in the user's cart, not how many the store has in stock.
    //? If the product isn't in their cart, the repository gives back null, so the if skips it and nothing
    //? changes. Without the if, setting a quantity on null would crash with a NullPointerException.
    public void updateQuantity(int userId, int productId, int quantity) {
        CartItem cartItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (cartItem != null) {
            cartItem.setQuantity(quantity);
            shoppingCartRepository.save(cartItem);
        }

    }

}
