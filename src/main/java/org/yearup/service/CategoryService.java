package org.yearup.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

//! The service is the business logic. The controller hands it a job, it applies the business logic
//! and then it works with the repository to run the correct SQL queries.
@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories()
    {
        return categoryRepository.findAll();
    }

    //! Gives back the category, or null if it doesn't exist. The null has to be handled later, in the controller.
    public Category getById(int categoryId)
    {
        return categoryRepository.findById(categoryId).orElse(null);
    }

    public Category create(Category category)
    {
        //! Spring looks at the id to decide if it's updating a row or creating a new one.
        //! An id of 0 means a new row needs to be created.
        category.setCategoryId(0);
        return categoryRepository.save(category);
    }

    public Category update(int categoryId, Category category)
    {
        //! If the id doesn't exist, this throws an error. That could be a typo in the id
        //! or the category may have been deleted.
        Category existingCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id " + categoryId));

        //! The null checks handle incomplete JSON requests. If an admin leaves out a piece, like the name,
        //! the update still runs and the old value is kept.
        if (category.getName() != null) {
            existingCategory.setName(category.getName());
        }
        if (category.getDescription() != null) {
            existingCategory.setDescription(category.getDescription());
        }
        return categoryRepository.save(existingCategory);
    }

    public void delete(int categoryId)
    {
        categoryRepository.deleteById(categoryId);
    }
}
