package com.bootcamp.urbanbazaar.entity.user;

import com.bootcamp.urbanbazaar.entity.audit.AuditEntity;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Set;

@Entity
@Getter
@Setter
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)     // with new requirement changed the Inheritance type from JOINED to TABLE_PER_CLASS, after considering the trade-off between response-time and storage
public abstract class User extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String firstName;

    private String middleName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private Boolean isDeleted = false;
    @Column(nullable = false)
    private Boolean isActive = false;
    @Column(nullable = false)
    private Boolean isExpired = false;
    @Column(nullable = false)
    private Boolean isLocked = false;
    @Column(nullable = false)
    private Integer invalidAttemptCount = 0;
    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime passwordUpdateDate;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "role_id")
    private Roles role;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference   // To avoid infinite recursion in case of bi-directional mapping
    private Set<Address> addresses;

}
