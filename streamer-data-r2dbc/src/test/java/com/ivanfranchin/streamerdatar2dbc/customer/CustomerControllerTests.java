package com.ivanfranchin.streamerdatar2dbc.customer;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;

@WebFluxTest(CustomerController.class)
class CustomerControllerTests {

  private static final String API_CUSTOMERS_LOAD_URL = "/api/customers/load";
  private static final String API_CUSTOMERS_STREAM_URL = "/api/customers/stream";

  @Autowired private WebTestClient webTestClient;

  @MockitoBean private CustomerRepository customerRepository;
  @MockitoBean private CustomerEmitter customerStream;
  @MockitoBean private RandomCustomerGenerator randomCustomerGenerator;

  @Test
  void testLoadCustomers() {
    Customer customer = getDefaultCustomer();
    Flux<Customer> customers = Flux.just(customer);
    given(randomCustomerGenerator.generate(1)).willReturn(customers);
    given(customerRepository.saveAll(customers)).willReturn(Flux.just(customer));

    webTestClient
        .patch()
        .uri(API_CUSTOMERS_LOAD_URL + "?amount=1")
        .exchange()
        .expectStatus()
        .isOk();

    then(randomCustomerGenerator).should().generate(1);
    then(customerRepository).should().saveAll(customers);
  }

  @Test
  void testStreamCustomers() {
    Customer customer = getDefaultCustomer();
    given(customerRepository.findAll()).willReturn(Flux.just(customer));

    webTestClient.patch().uri(API_CUSTOMERS_STREAM_URL).exchange().expectStatus().isOk();

    then(customerRepository).should().findAll();
    then(customerStream).should().send(customer);
  }

  private Customer getDefaultCustomer() {
    Customer customer = new Customer();
    customer.setId(1L);
    customer.setFirstName("Ivan");
    customer.setLastName("Franchin");
    return customer;
  }
}
