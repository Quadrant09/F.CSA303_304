package mn.edu.pos.branch.repository;
import mn.edu.pos.branch.entity.Barcode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface BarcodeRepository extends JpaRepository<Barcode, Integer> {
    Optional<Barcode> findByCode(String code);
}