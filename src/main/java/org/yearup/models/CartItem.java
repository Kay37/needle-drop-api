package org.yearup.models;

import jakarta.persistence.*;

@Entity
@Table(name = "shopping_cart")
public class CartItem
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_item_id")
    private int cartItemId;

    @Column(name = "user_id")
    private int userId;

    @Column(name = "product_id")
    private int productId;

    @Column(name = "quantity")
    private int quantity = 1;

    //? WHAT: This joins the shopping_cart table to the products table. The cart table only stores a product id
    //? so the join is how the cart gets the record's name, price and picture.
    //? HOW: @ManyToOne means many cart items can point to one product, because lots of shoppers can want the
    //? same record. @JoinColumn names the column in this table, shopping_cart, that holds the product id.
    //? The other table is never named here. Hibernate sees that the field's type is Product, opens the Product
    //? class, and finds @Table(name = "products") and its @Id, product_id. Then it matches the two ids.
    //? WHY insertable and updatable are false: productId and product both use the product_id column. productId
    //? saves the number, and product only uses that number to look up the record, so product never saves to it.
    @ManyToOne
    @JoinColumn(name = "product_id",
            insertable = false,
            updatable = false)
    private Product product;

    public int getCartItemId()
    {
        return cartItemId;
    }

    public void setCartItemId(int cartItemId)
    {
        this.cartItemId = cartItemId;
    }

    public int getUserId()
    {
        return userId;
    }

    public void setUserId(int userId)
    {
        this.userId = userId;
    }

    public int getProductId()
    {
        return productId;
    }

    public void setProductId(int productId)
    {
        this.productId = productId;
    }

    public int getQuantity()
    {
        return quantity;
    }

    public void setQuantity(int quantity)
    {
        this.quantity = quantity;
    }

    public Product getProduct()
    {
        return product;
    }
}
