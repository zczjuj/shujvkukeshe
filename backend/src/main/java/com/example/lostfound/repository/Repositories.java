package com.example.lostfound.repository;

import com.example.lostfound.domain.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}

@Repository
interface LostItemRepository extends JpaRepository<LostItem, Integer> {
    @Query("select li from LostItem li where (:q is null or li.name like concat('%',:q,'%') or li.description like concat('%',:q,'%')) order by li.createdAt desc")
    Page<LostItem> search(String q, Pageable pageable);
}

@Repository
interface ClaimRepository extends JpaRepository<Claim, Integer> {
    List<Claim> findByClaimer_UserId(Integer userId);
    Page<Claim> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
}

@Repository
interface PointRecordRepository extends JpaRepository<PointRecord, Long> {
}


