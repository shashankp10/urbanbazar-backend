package com.bootcamp.urbanbazaar.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CustomerResponse {

  private Long id;
  private String fullName;
  private String email;
  private Boolean isActive;
}
