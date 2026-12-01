package com.apiwatch.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "API_TAGS",
        uniqueConstraints = @UniqueConstraint(
                name = "UK_USER_TAG",
                columnNames = {"USER_ID", "TAG_NAME"}
        )
)
public class ApiTag {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "api_tag_seq")
    @SequenceGenerator(
            name = "api_tag_seq",
            sequenceName = "SEQ_API_TAGS",
            allocationSize = 1
    )
    @Column(name = "TAG_ID")
    private Long tagId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @Column(name = "TAG_NAME", nullable = false, length = 100)
    private String tagName;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getTagId() { return tagId; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getTagName() { return tagName; }
    public void setTagName(String tagName) { this.tagName = tagName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
