package com.Gdev.pos_lite.branch;

import com.Gdev.pos_lite.branch.dto.BranchRequest;
import com.Gdev.pos_lite.branch.dto.BranchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;

    @Override
    public List<BranchResponse> findAll(String tenantId) {
        return branchRepository.findByTenantIdAndActiveTrueOrderByIdAsc(tenantId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public BranchResponse findById(Long id, String tenantId) {
        return branchRepository.findByIdAndTenantId(id, tenantId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found"));
    }

    @Override
    @Transactional
    public BranchResponse create(BranchRequest request, String tenantId) {
        Branch branch = Branch.builder()
                .name(request.name())
                .address(request.address())
                .phone(request.phone())
                .active(true)
                .tenantId(tenantId)
                .build();
        
        Branch savedBranch = branchRepository.save(branch);
        return mapToResponse(savedBranch);
    }

    @Override
    @Transactional
    public BranchResponse update(Long id, BranchRequest request, String tenantId) {
        Branch branch = branchRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found"));
        
        branch.setName(request.name());
        branch.setAddress(request.address());
        branch.setPhone(request.phone());
        
        Branch updatedBranch = branchRepository.save(branch);
        return mapToResponse(updatedBranch);
    }

    @Override
    @Transactional
    public BranchResponse toggleActive(Long id, String tenantId) {
        Branch branch = branchRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found"));
        
        branch.setActive(!branch.isActive());
        Branch updatedBranch = branchRepository.save(branch);
        return mapToResponse(updatedBranch);
    }

    private BranchResponse mapToResponse(Branch branch) {
        return new BranchResponse(
                branch.getId(),
                branch.getName(),
                branch.getAddress(),
                branch.getPhone(),
                branch.isActive()
        );
    }
}
