package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

//! The controller handles HTTP requests from Insomnia or the browser. It points each request to the correct
//! method, then hands it to the service, which applies the business logic and passes it on to the repository.

//? The RestController annotation tells Spring that this Class will be a Rest API Controller.
@RestController

//? @RequestMapping says "categories" is a real endpoint, and this controller handles its requests.
@RequestMapping("categories")

//? The store's page and the API run at two different addresses. @CrossOrigin tells the browser that
//? pages from another address may read this API's answers. Without it, shoppers would see the page's
//? text and styling, but no categories from the database.
@CrossOrigin

public class CategoriesController
{
    private CategoryService categoryService;
    private ProductService productService;

    //? I never write "new CategoryService()". @Service (within CategoryService) tells Spring to create one when the app
    //? starts and Spring passes it in through this constructor. That's dependency injection. Every request
    //? shares the same one, so I don't have to create it or clean it up myself.
    public CategoriesController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    //? The mapping matches the type of request. GET retrieves the list of categories.
    //? POST adds a new one, PUT updates one and DELETE removes one.
    @GetMapping

    //? permitAll() lets anybody see the categories, even if they aren't registered. First-time visitors
    //? need to see what we have to offer before they register to buy something.
    @PreAuthorize("permitAll()")
    public List<Category> getAll()
    {
        return categoryService.getAllCategories();
    }

    //? {id} is a placeholder in the URL. For /categories/2, @PathVariable takes the 2 and passes it
    //? into the method, so it knows which category to search for.
    @GetMapping("{id}")
    @PreAuthorize("permitAll()")
    public Category getById(@PathVariable int id)
    {
        Category category = categoryService.getById(id);
        //! A null would show nothing, so they couldn't figure out what happened. A not found 404 tells them it tried
        //! but couldn't find a match, so maybe the category doesn't exist or there's a typo in the id.
        if (category == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return category;
    }

    //! This uses productService because it returns products, and productService handles the product logic.
    //! Everything has its own home.
    @GetMapping("{categoryId}/products")
    @PreAuthorize("permitAll()")
    public List<Product> getProductsById(@PathVariable int categoryId)
    {
        return productService.listByCategoryId(categoryId);
    }

    //! Only admins can add, change or delete categories, because they can be trusted and know what they're doing.
    //! If anyone could, any bored Joe Bloe could delete everything off the site and leave the business not working.
    @PostMapping
    //? Not logged in gets a 401 (we don't know who you are). Logged in but not an admin gets a 403
    //? (we know who you are, but you're not allowed).
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    //? @RequestBody tells Spring to look for JSON in the request's body and turn it into a Category object
    //? matching the names in the JSON to the fields in the class. It sends back a 201 Created instead of a
    //? plain 200, so the admin knows the category was actually created.
    //?
    //* There's a tool that comes with Spring Boot called Jackson. Jackson is the translator between Java and the
    //* outside world. Java is object oriented, so it works with objects, but browsers and Insomnia use JSON, so
    //* there needs to be something that bridges the gap and translates one to the other. It works in both directions.
    //* Jackson works on almost every request. A new category comes in as JSON, and Jackson builds a Category object.
    //* When you send a category back, Jackson turns it into JSON again.
    public ResponseEntity<Category> addCategory(@RequestBody Category category)
    {
        Category saved = categoryService.create(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    //? The id in the URL says which category to update. The category in the body holds the new values.
    //? If the admin leaves something out, like the description, the service keeps the old value.
    public Category updateCategory(@PathVariable int id, @RequestBody Category category)
    {
        if (categoryService.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return categoryService.update(id, category);
    }


    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id)
    {
        //! Check that the category actually exists first. Without this, they'd get a 204, think it worked
        //! and move on with the work actually incomplete.
        if (categoryService.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
