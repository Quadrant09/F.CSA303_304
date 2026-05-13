package mn.edu.pos.branch.repository;
import mn.edu.pos.branch.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BranchRepository extends JpaRepository<Branch, Integer> {}
