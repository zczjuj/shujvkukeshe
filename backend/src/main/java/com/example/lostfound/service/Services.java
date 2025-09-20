package com.example.lostfound.service;

import com.example.lostfound.domain.*;
import com.example.lostfound.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@Service
public class Services {
    private final UserRepository userRepository;
    private final LostItemRepository lostItemRepository;
    private final ClaimRepository claimRepository;
    private final PointRecordRepository pointRecordRepository;

    public Services(UserRepository userRepository,
                    LostItemRepository lostItemRepository,
                    ClaimRepository claimRepository,
                    PointRecordRepository pointRecordRepository) {
        this.userRepository = userRepository;
        this.lostItemRepository = lostItemRepository;
        this.claimRepository = claimRepository;
        this.pointRecordRepository = pointRecordRepository;
    }

    public Page<LostItem> searchLostItems(String q, int page, int size) {
        return lostItemRepository.search(q, PageRequest.of(page, size));
    }

    @Transactional
    public LostItem publishLostItem(LostItem item) {
        return lostItemRepository.save(item);
    }

    @Transactional
    public Claim createClaim(Claim claim) {
        return claimRepository.save(claim);
    }

    public List<Claim> getMyClaims(Integer userId) {
        return claimRepository.findByClaimer_UserId(userId);
    }

    public Page<Claim> listPendingClaims(int page, int size) {
        return claimRepository.findByStatusOrderByCreatedAtDesc("待审核", PageRequest.of(page, size));
    }
}


