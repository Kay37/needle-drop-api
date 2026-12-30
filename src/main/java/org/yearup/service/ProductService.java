package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService
{
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository)
    {
        this.productRepository = productRepository;
    }

    //? Each filter only runs if the shopper picked it. A null means they didn't, so every product passes.
    //? There used to be one more filter here that only kept featured products, so shoppers saw 23 of the 63.
    //? I removed it, and ProductServiceTest makes sure that bug doesn't sneak back in.
    public List<Product> search(Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice, String subCategory)
    {
        List<Product> products = categoryId != null
                ? productRepository.findByCategoryId(categoryId)
                : productRepository.findAll();

        return products.stream()
                       .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                       .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                       .filter(p -> subCategory == null || subCategory.equalsIgnoreCase(p.getSubCategory()))
                       .toList();
    }

    public List<Product> listByCategoryId(int categoryId)
    {
        return productRepository.findByCategoryId(categoryId);
    }

    public Product getById(int productId)
    {
        return productRepository.findById(productId).orElse(null);
    }

    public Product create(Product product)
    {
        product.setProductId(0);
        return productRepository.save(product);
    }

    //! Overwrites the product's old values with the new information the admin sends.
    //! Every field needs its own line here. If a line is missing, that field is left alone and stays how it was.
    public Product update(int productId, Product product)
    {
        //? The setStock line was missing. An admin could change the stock and get a 200 back, but the old
        //? number stayed. It was easy to miss, because everything else saved and the status said it worked.
        Product existing = productRepository.findById(productId).orElseThrow();
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setCategoryId(product.getCategoryId());
        existing.setDescription(product.getDescription());
        existing.setSubCategory(product.getSubCategory());
        //? This expects the whole product. If stock is left out of the JSON, it saves as 0, because an int
        //? can't be null. That's different from Categories, where null checks keep the old value.
        existing.setStock(product.getStock());
        existing.setFeatured(product.isFeatured());
        existing.setImageUrl(product.getImageUrl());
        return productRepository.save(existing);
    }

    public void delete(int productId)
    {
        productRepository.deleteById(productId);
    }
}
