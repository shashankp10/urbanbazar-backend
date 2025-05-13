package com.bootcamp.urbanbazaar.entity.user;

import com.bootcamp.urbanbazaar.entity.audit.AuditEntity;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.UUID;

@Entity
@Getter
@Setter
@SQLDelete(sql = "UPDATE address SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Address extends AuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String addressLine;
    @Column(nullable = false)
    private String city;
    @Column(nullable = false)
    private String state;
    @Column(nullable = false)
    private String country;
    @Column(nullable = false)
    private String zipcode;
    @Column(nullable = false)
    private Boolean isDefault;
    @Column(nullable = false)
    private String label;
    @Column(nullable = false)
    @JsonIgnore
    private Boolean isDeleted = false;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    private User user;

}
