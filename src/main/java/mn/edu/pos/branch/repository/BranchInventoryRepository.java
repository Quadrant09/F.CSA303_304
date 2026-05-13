package mn.edu.pos.branch.repository;
import jakarta.persistence.LockModeType;
import mn.edu.pos.branch.entity.BranchInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface BranchInventoryRepository extends JpaRepository<BranchInventory, Integer> {
    /**
     * Concurrency: SELECT FOR UPDATE prevents race condition when multiple POS
     * terminals sell the same product simultaneously.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM BranchInventory i WHERE i.branch.id = :branchId AND i.product.id = :productId")
    Optional<BranchInventory> findByBranchAndProductForUpdate(
        @Param("branchId") Integer branchId,
        @Param("productId") Integer productId);
}