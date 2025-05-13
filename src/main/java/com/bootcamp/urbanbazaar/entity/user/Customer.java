package com.bootcamp.urbanbazaar.entity.user;

import com.bootcamp.urbanbazaar.entity.order.Cart;
import com.bootcamp.urbanbazaar.entity.order.Orders;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Entity
@Setter
@Getter
public class Customer extends User{

    @Column(nullable = false)
    private String contact;

    @OneToMany(mappedBy = "customer")
    private Set<Orders> orders;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    private Set<Cart> carts;

}
