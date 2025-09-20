package com.example.lostfound.web;

import com.example.lostfound.domain.Claim;
import com.example.lostfound.repository.ClaimRepository;
import jakarta.transaction.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/claims")
public class ClaimReviewController {
    private final ClaimRepository claimRepository;

    public ClaimReviewController(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    @PostMapping("/{id}/approve")
    @Transactional
    public Claim approve(@PathVariable Integer id, @RequestParam(required = false) String reply) {
        Claim c = claimRepository.findById(id).orElseThrow();
        c.setStatus("已通过");
        c.setReply(reply);
        return c;
    }

    @PostMapping("/{id}/reject")
    @Transactional
    public Claim reject(@PathVariable Integer id, @RequestParam(required = false) String reply) {
        Claim c = claimRepository.findById(id).orElseThrow();
        c.setStatus("已拒绝");
        c.setReply(reply);
        return c;
    }

    @GetMapping("/pending")
    public org.springframework.data.domain.Page<Claim> pending(@RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "10") int size) {
        return claimRepository.findByStatusOrderByCreatedAtDesc("待审核", org.springframework.data.domain.PageRequest.of(page, size));
    }
}


