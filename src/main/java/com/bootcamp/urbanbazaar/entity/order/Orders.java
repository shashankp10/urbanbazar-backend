package com.bootcamp.urbanbazaar.entity.order;

import com.bootcamp.urbanbazaar.entity.user.Customer;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @PositiveOrZero(message = "paid amount be negative")
    @NotNull(message = "paid amount cannot be null")
    private BigDecimal amountPaid;

    @NotBlank(message = "order date cannot be blank")
    private LocalDateTime orderCreationDate;

    @NotBlank(message = "order payment method cannot be blank")
    private String paymentMethod;

    @NotBlank(message = "order city cannot be blank")
    private String customerAddressCity;

    @NotBlank(message = "order state cannot be blank")
    private String customerAddressState;

    @NotBlank(message = "order country cannot be blank")
    private String customerAddressCountry;

    @NotBlank(message = "order address line cannot be blank")
    private String customerAddressAddressLine;

    @NotBlank(message = "order zipcode cannot be blank")
    private String customerAddressZipcode;

    @NotBlank(message = "order label cannot be blank")
    private String customerAddressLabel;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;


}

