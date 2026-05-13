package mn.edu.pos.branch.repository;
import mn.edu.pos.branch.entity.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PaymentTypeRepository extends JpaRepository<PaymentType, Integer> {}