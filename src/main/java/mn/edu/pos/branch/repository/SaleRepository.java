package mn.edu.pos.branch.repository;

import mn.edu.pos.branch.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface SaleRepository extends JpaRepository<Sale, UUID> {

    @Query("SELECT s FROM Sale s WHERE s.branch.id = :branchId AND s.synced = false")
    List<Sale> findUnsyncedByBranchId(@Param("branchId") Integer branchId);

}