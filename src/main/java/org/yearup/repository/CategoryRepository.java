package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Category;

//? This looks empty, but it inherits common methods like findAll(), save() and deleteById() from its
//? parent, JpaRepository. Category is the type of object it works with, and Integer is the type of its
//? primary key. Hibernate writes the SQL, so I don't have to write the common queries myself.
@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer>
{
}
