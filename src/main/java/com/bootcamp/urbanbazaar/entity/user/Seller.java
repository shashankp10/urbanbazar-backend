package com.bootcamp.urbanbazaar.entity.user;

import com.bootcamp.urbanbazaar.entity.product.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Set;


@Entity
@Getter
@Setter
public class Seller extends User{

    @Column(nullable = false, unique = true)
    private String gst;

    @Column(nullable = false)
    private String companyContact;

    @Column(nullable = false, unique = true)
    private String companyName;

    @OneToMany(mappedBy = "seller")
    private Set<Product> products;

}
