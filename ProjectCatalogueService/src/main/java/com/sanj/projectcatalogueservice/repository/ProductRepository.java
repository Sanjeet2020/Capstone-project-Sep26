package com.sanj.projectcatalogueservice.repository;

import com.sanj.projectcatalogueservice.model.Product;
import com.sanj.projectcatalogueservice.model.enums.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByIdAndState(UUID id, State state);

    @EntityGraph(attributePaths = {"category"})
    Page<Product> findByPriceBetweenAndState(BigDecimal minPrice,
                                             BigDecimal maxPrice,
                                             State state,
                                             Pageable pageable);

    @Query("SELECT p from Product p LEFT JOIN FETCH p.category c")
    List<Product> findAllProducts();


    List<Product> findAllByState(State state);

    Page<Product> findAllByState(State state, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    @Query("select p from Product p where p.state = :state "
            + "and (:word is null or p.name like :word or p.description like :word) "
            + "and (:maxPrice is null or p.price <= :maxPrice)")
    Page<Product> search(State state, String word, BigDecimal maxPrice, Pageable pageable);
}
