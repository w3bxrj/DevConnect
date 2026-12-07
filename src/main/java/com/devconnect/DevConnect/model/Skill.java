package com.devconnect.DevConnect.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;


@Entity 
@Table(name = "skills")
public class Skill {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(name = "name",
            nullable = false,
            unique = true)
    private String name;
    

    @Column(name = "category",
            nullable = false)
    private String category;

    @ManyToMany(mappedBy = "skills")
    @JsonIgnore
    private List<Developer> developers = new ArrayList<>();
    
    public Skill(){}

    public Skill(String name, String category){
        this.name = name;
        this.category = category;
    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
