# Needle Drop

Needle Drop is an online record shop where customers can browse records, CDs, and music accessories. It's styled after a hole-in-the-wall, brick and mortar record store. The name sounds like a mic drop, and it's also a term that people who listen to records actually use.

You can fill in your profile with your own information, add products to your cart, and check out. Each new order is saved in the backend database.

Anybody who used MySpace could have done a better CSS job than I did, but it's decent for my first time.

This repo is the API (the backend). The website is in its own repo: [needle-drop-storefront](https://github.com/Kay37/needle-drop-storefront).

## Pictures

**The store**

![The Needle Drop home page with a brick header, a striped awning and records with gold price stickers](screenshots/store-home-page.png)

**The cart**

![The cart page with four albums in it](screenshots/store-cart-page.png)

**Checkout**

![The green message that says the order was placed](screenshots/store-checkout-success.png)

**The profile page**

![The profile page with a test customer's details](screenshots/store-profile-page.png)

**Testing the API in Insomnia**

Placing an order returns 201 and the new order:

![Insomnia showing a 201 response with the new order](screenshots/insomnia-5.5-checkout-201.png)

Checking out with an empty cart returns 400:

![Insomnia showing a 400 response for an empty cart](screenshots/insomnia-5.7-empty-cart-400.png)

**Unit tests passing**

![All 4 ProductServiceTest tests passing in IntelliJ](screenshots/tests-product-service-passing.png)

## Diagram

How a request travels through the controllers, services, repositories and database. I drew this before I wrote the code.

![Needle Drop request map](diagrams/needle-drop-request-map.png)

## Setup

You need Java 17 and MySQL. The website also needs the API running, so start the API first.

1. **Make the database.** Run `database/create_database_recordshop.sql` in MySQL. Careful: it deletes any database already named `recordshop` and starts over.
2. **Set three environment variables.** The API won't start without them.

   | Variable | What it is |
   |---|---|
   | `DB_USERNAME` | Your MySQL username |
   | `DB_PASSWORD` | Your MySQL password |
   | `JWT_SECRET` | A long random key. Make one with `openssl rand -base64 64 \| tr -d '\n'` |

   These stay out of the code because this repo is public. `JWT_SECRET` works like the stamp on a concert wristband (the login token): the API uses it to spot a forged one. If someone found the real stamp here, they could make their own admin wristband, and the API would let them in to change every product and category.

3. **Start the API.** Run `ECommerceApplication` in IntelliJ, or `sh ./mvnw spring-boot:run` in a terminal.
4. **Check that it works.** Open <http://localhost:8080/categories>. You should see three categories.
5. **Open the store.** Clone [needle-drop-storefront](https://github.com/Kay37/needle-drop-storefront) and open its `index.html` in a browser from IntelliJ.

## Interesting code: checkout

This is what runs when a customer clicks Checkout. It turns their cart into an order.

```java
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
```

Say you check out with 4 records in your cart:

1. The controller checks that somebody is logged in. If not, they can't check out.
2. It gets the username from the `Principal`, then the user from that name, then the user's id, and calls `checkout()`.
3. If the cart is empty, checkout isn't permitted and the API returns 400.
4. The profile service gets the user's address, city, state and zip for the order.
5. One row is saved in `orders`, then 4 rows in `order_line_items`.
6. The cart is cleared, so next time they don't have their old cart.

**Why the order is saved first:** MySQL picks the order id. Until the order is saved, the id doesn't exist yet, and every line item needs it.

**Why it's `@Transactional`:** if something fails halfway, all of it is undone. You never end up with half an order, and the cart keeps its records.

## Future ideas

In order of priority:

1. **More safety checks and bug finding.** Don't let people do things that would hurt the database or aren't actually possible, like ordering more copies than the store has. This would add checks to the services before anything is saved.
2. **Clearer success and error messages.** Right now some responses are only a status code. Each one should also explain what happened, both in the API and in the store.
3. **A cart total.** Customers should see what they'll pay before they check out. The API already adds it up, so this is a change to the cart page.
4. **Order history.** Customers could look back at what they bought. It needs a new `GET /orders` endpoint and a new page in the store.
5. **Live stock.** Show how many copies are left, and lower the number when someone checks out. This changes `checkout()` and the product cards.

## How I used AI

Working with AI was as beneficial as I made it. Anybody can make AI do the whole project for them and then go watch TV, but I made it a tool that taught me and sped up my learning. It was for learning and improving myself, not for doing the work for me.

**What I did myself**

- Planned the project and drew the request diagram
- Wrote all of the feature code: categories, cart, profile, and checkout
- Found and fixed both bugs
- Styled the store to look like a brick and mortar record shop
- Came up with the cases for the unit tests, ran them, and put the bugs back to prove the tests catch them
- Ran all the git commands, and created and merged every pull request
- Explained how my code works in my own words, which is what this README is made from

**What AI did**

- Gave me hints, asked me questions, and showed me example lines for the website's HTML and CSS
- Wrote the unit tests from my cases (my instructor approved this)
- Helped with the project board, and put this README together from my words, plus the setup steps
