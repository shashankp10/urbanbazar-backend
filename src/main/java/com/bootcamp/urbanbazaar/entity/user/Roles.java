package com.bootcamp.urbanbazaar.entity.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Roles {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private String authority;

    @OneToMany(mappedBy = "role")
    private Set<User> users;

    @OneToOne(mappedBy = "role")
    private Admin admin;

    public Roles(String authority) {
        this.authority = authority;
    }
}
