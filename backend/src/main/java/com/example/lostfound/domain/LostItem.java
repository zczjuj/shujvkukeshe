package com.example.lostfound.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "lost_items")
public class LostItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer itemId;

    @Column(nullable = false, length = 100)
    private String name;

    @Lob
    private String description;

    private LocalDateTime lostTime;

    @Column(length = 255)
    private String address;

    @Column(length = 255)
    private String imageUrl;

    @Column(length = 10)
    private String status; // 待认领/已认领/已过期

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id", nullable = false)
    private User publisher;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = "待认领";
    }
}


