package com.creatorly.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "user_interests", indexes = {
    @Index(name = "idx_ui_user_id", columnList = "user_id")
})
public class UserInterest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "interest_name", nullable = false, length = 100)
    private String interestName;

    public UserInterest() {}
    public UserInterest(User user, String interestName) {
        this.user = user;
        this.interestName = interestName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getInterestName() { return interestName; }
    public void setInterestName(String interestName) { this.interestName = interestName; }
}
