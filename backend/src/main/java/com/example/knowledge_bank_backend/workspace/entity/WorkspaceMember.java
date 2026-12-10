package com.example.knowledge_bank_backend.workspace.entity;

import com.example.knowledge_bank_backend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "workspace_members", uniqueConstraints = {
        @UniqueConstraint(name = "uk_workspace_member", columnNames = { "workspace_id", "user_id" })
})
public class WorkspaceMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "membership_id")
    private Long membershipId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id", nullable = false)
    private Workspace workspace;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "member_role", nullable = false, length = 30)
    private String memberRole;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    protected WorkspaceMember() {
    }

    public WorkspaceMember(
            Workspace workspace,
            User user,
            String memberRole) {
        this.workspace = workspace;
        this.user = user;
        this.memberRole = memberRole;
    }

    @PrePersist
    protected void onCreate() {
        joinedAt = LocalDateTime.now(java.time.ZoneOffset.UTC);
    }

    public Long getMembershipId() {
        return membershipId;
    }

    public Workspace getWorkspace() {
        return workspace;
    }

    public User getUser() {
        return user;
    }

    public String getMemberRole() {
        return memberRole;
    }
}