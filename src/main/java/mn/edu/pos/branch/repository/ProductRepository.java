package mn.edu.pos.branch.repository;

import mn.edu.pos.branch.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.time.LocalDateTime;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Query("SELECT p FROM Product p JOIN p.barcodes b WHERE b.code = :code AND p.active = true")
    Optional<Product> findActiveByBarcode(@Param("code") String code);

    @Query("""
        SELECT p FROM Product p JOIN p.category c
        WHERE p.active = true
          AND (:query IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%',:query,'%')))
          AND (:categoryId IS NULL OR c.id = :categoryId)
        """)
    Page<Product> searchByNameAndCategory(
        @Param("query") String query,
        @Param("categoryId") Integer categoryId,
        Pageable pageable);

    Page<Product> findByUpdatedAtAfterAndActiveTrue(LocalDateTime since, Pageable pageable);
}