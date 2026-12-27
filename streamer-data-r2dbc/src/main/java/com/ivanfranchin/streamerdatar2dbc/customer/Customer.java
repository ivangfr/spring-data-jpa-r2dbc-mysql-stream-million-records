package com.ivanfranchin.streamerdatar2dbc.customer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;

@Getter
@Setter
@NoArgsConstructor
public class Customer {

  @Id private Long id;

  private String firstName;
  private String lastName;
}
