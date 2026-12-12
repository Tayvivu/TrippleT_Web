package com.triplet.shop.repository;

import com.triplet.shop.entity.Product;
import com.triplet.shop.entity.ProductStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = "category")
    List<Product> findByStatus(ProductStatus status);

    @EntityGraph(attributePaths = "category")
    Optional<Product> findBySlug(String slug);

    @EntityGraph(attributePaths = "category")
    Optional<Product> findWithCategoryById(Long id);

    @EntityGraph(attributePaths = "category")
    @Query("select p from Product p order by p.id desc")
    List<Product> findAllWithCategory();

    @EntityGraph(attributePaths = "category")
    @Query("""
            select p from Product p left join p.category c
            where (:keyword = '' or lower(p.name) like lower(concat('%', :keyword, '%'))
                   or lower(p.slug) like lower(concat('%', :keyword, '%')))
              and (:categoryId is null or c.id = :categoryId)
              and (:status is null or p.status = :status)
            order by p.id desc
            """)
    List<Product> searchAdmin(@Param("keyword") String keyword,
                              @Param("categoryId") Long categoryId,
                              @Param("status") ProductStatus status);

    @EntityGraph(attributePaths = "category")
    List<Product> findTop4ByStatusAndCategoryIdAndIdNotOrderByIdDesc(
            ProductStatus status, Long categoryId, Long id);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select p from Product p left join p.category c
            where p.status = com.triplet.shop.entity.ProductStatus.ACTIVE
              and (:keyword = '' or lower(p.name) like lower(concat('%', :keyword, '%'))
                   or lower(coalesce(p.description, '')) like lower(concat('%', :keyword, '%')))
              and (:categorySlug = '' or c.slug = :categorySlug)
              and (:minPrice is null or p.guestPrice >= :minPrice)
              and (:maxPrice is null or p.guestPrice <= :maxPrice)
            """)
    List<Product> searchActive(@Param("keyword") String keyword,
                               @Param("categorySlug") String categorySlug,
                               @Param("minPrice") BigDecimal minPrice,
                               @Param("maxPrice") BigDecimal maxPrice,
                               Sort sort);

    boolean existsByCategoryId(Long categoryId);
    boolean existsBySlug(String slug);

    /** Use in checkout to avoid overselling. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
