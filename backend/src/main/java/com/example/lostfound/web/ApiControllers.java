package com.example.lostfound.web;

import com.example.lostfound.domain.*;
import com.example.lostfound.repository.UserRepository;
import com.example.lostfound.service.Services;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Validated
public class ApiControllers {
    private final Services services;
    private final UserRepository userRepository;

    public ApiControllers(Services services, UserRepository userRepository) {
        this.services = services;
        this.userRepository = userRepository;
    }

    @GetMapping("/items")
    public Page<LostItem> listItems(@RequestParam(value = "q", required = false) String q,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return services.searchLostItems(q, page, size);
    }

    @PostMapping("/items")
    public LostItem createItem(@RequestBody LostItem item, @RequestParam("publisherId") Integer publisherId) {
        User publisher = userRepository.findById(publisherId).orElseThrow();
        item.setPublisher(publisher);
        return services.publishLostItem(item);
    }

    @PostMapping("/claims")
    public Claim createClaim(@RequestBody Claim claim, @RequestParam("userId") Integer userId, @RequestParam("itemId") Integer itemId) {
        User user = userRepository.findById(userId).orElseThrow();
        LostItem item = new LostItem();
        item.setItemId(itemId);
        claim.setClaimer(user);
        claim.setItem(item);
        return services.createClaim(claim);
    }

    @GetMapping("/claims/my")
    public List<Claim> myClaims(@RequestParam("userId") Integer userId) {
        return services.getMyClaims(userId);
    }

    @GetMapping("/rank/top20")
    public List<Map<String, Object>> top20() {
        // Simple fallback to query users ordered by points (instead of DB view) for now
        return userRepository.findAll().stream()
                .sorted((a,b) -> Integer.compare(b.getPoints(), a.getPoints()))
                .limit(20)
                .map(u -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("user_id", u.getUserId());
                    m.put("username", u.getUsername());
                    m.put("points", u.getPoints());
                    return m;
                })
                .toList();
    }
}


