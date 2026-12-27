package com.ivanfranchin.streamerdatajpa.customer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class RandomCustomerGeneratorTests {

  @Test
  void testGenerateWhenAmountIsZero() {
    List<Customer> customers = new RandomCustomerGenerator().generate(0);
    assertThat(customers).isEmpty();
  }

  @Test
  void testGenerateWhenAmountIsTen() {
    List<Customer> customers = new RandomCustomerGenerator().generate(10);
    assertThat(customers).hasSize(10);
    assertThat(customers)
        .allSatisfy(customer -> {
          assertThat(customer.getId()).isNull();
          assertThat(customer.getFirstName()).isNotBlank();
          assertThat(customer.getLastName()).isNotBlank();
        });
  }
}
