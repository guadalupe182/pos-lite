package com.Gdev.pos_lite.branch;
import com.Gdev.pos_lite.branch.dto.BranchRequest;
import com.Gdev.pos_lite.branch.dto.BranchResponse;
import java.util.List;
public interface BranchService {
    List<BranchResponse> findAll(String tenantId);
    BranchResponse findById(Long id, String tenantId);
    BranchResponse create(BranchRequest request, String tenantId);
    BranchResponse update(Long id, BranchRequest request, String tenantId);
    BranchResponse toggleActive(Long id, String tenantId);
}
