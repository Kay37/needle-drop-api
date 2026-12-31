package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.CartItem;

import java.util.List;

@Repository
public interface ShoppingCartRepository extends JpaRepository<CartItem, Integer>
{
    List<CartItem> findByUserId(int userId);

    //? This is a derived query method, which means Spring builds the query from the method's name, so there's
    //? no SQL here. "find" gets rows, "By" starts the conditions, and UserId and ProductId have to match the
    //? field names in CartItem.
    CartItem findByUserIdAndProductId(int userId, int productId);

    void deleteByUserId(int userId);
}
