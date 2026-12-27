package com.ivanfranchin.streamerdatar2dbc.customer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;

class RandomCustomerGeneratorTests {

  @Test
  void testGenerateWhenAmountIsZero() {
    Flux<Customer> customers = new RandomCustomerGenerator().generate(0);
    assertThat(customers.collectList().block()).isEmpty();
  }

  @Test
  void testGenerateWhenAmountIsTen() {
    List<Customer> customers = new RandomCustomerGenerator().generate(10).collectList().block();
    assertThat(customers).hasSize(10);
    assertThat(customers)
        .allSatisfy(customer -> {
          assertThat(customer.getId()).isNull();
          assertThat(customer.getFirstName()).isNotBlank();
          assertThat(customer.getLastName()).isNotBlank();
        });
  }
}
