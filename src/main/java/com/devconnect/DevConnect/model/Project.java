package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name = "projects")
public class Project {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long projectId;

    public Long getProjectId() {
        return projectId;
    }


    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }


    @Column(
        name = "title",
        nullable = false)
    private String title;

    public String getTitle() {
        return title;
    }


    public void setTitle(String title) {
        this.title = title;
    }


    @Column(
        name = "description",
        nullable = false
    )
    private String description;

    public String getDescription() {
        return description;
    }


    public void setDescription(String description) {
        this.description = description;
    }


    @Enumerated(EnumType.STRING)
    @Column(
        name = "status",
        nullable = false
    )
    private ProjectStatus status;
    
    public ProjectStatus getStatus() {
        return status;
    }


    public void setStatus(ProjectStatus status) {
        this.status = status;
    }


    // many to one with owners is defined
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "owner_id",
        nullable = false)
    private Developer owner;

    public Developer getOwner() {
        return owner;
    }


    public void setOwner(Developer owner) {
        this.owner = owner;
    }

    @ManyToOne(mappedBy = "project",fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<ProjectMember> members = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }


    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }


    public Project() {} // No-Arg Constructor req by Spring JPA

    
}
