package mn.edu.pos.branch.service;
import mn.edu.pos.branch.dto.request.CreateSaleRequest;
import mn.edu.pos.branch.dto.request.SyncRequest;
import mn.edu.pos.branch.dto.response.CreateSaleResponse;
import mn.edu.pos.branch.dto.response.SyncResponse;
import mn.edu.pos.branch.exception.ResourceNotFoundException;
import mn.edu.pos.branch.repository.BranchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Service
public class SyncService {
    private static final Logger log = LoggerFactory.getLogger(SyncService.class);
    private final SaleService saleService;
    private final BranchRepository branchRepository;
    private final ExecutorService threadPool = Executors.newFixedThreadPool(25);

    public SyncService(SaleService saleService, BranchRepository branchRepository) {
        this.saleService = saleService;
        this.branchRepository = branchRepository;
    }

    public SyncResponse sync(SyncRequest req) {
        branchRepository.findById(req.getBranchId())
            .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + req.getBranchId()));

        List<Future<CreateSaleResponse>> futures = new ArrayList<>();
        for (CreateSaleRequest saleReq : req.getSales()) {
            futures.add(threadPool.submit(() -> saleService.createSale(saleReq)));
        }

        int saved = 0, skipped = 0;
        for (Future<CreateSaleResponse> future : futures) {
            try {
                CreateSaleResponse resp = future.get(10, TimeUnit.SECONDS);
                if ("stored".equals(resp.getStatus())) saved++;
                else skipped++;
            } catch (Exception ex) {
                log.error("Failed to process sale during sync", ex);
                skipped++;
            }
        }
        return new SyncResponse(req.getBranchId(), saved, skipped, "ok");
    }
}