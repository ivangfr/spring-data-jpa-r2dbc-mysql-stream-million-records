package com.ivanfranchin.streamerdatajpa.customer;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.transaction.PlatformTransactionManager;

@WebMvcTest(CustomerController.class)
@AutoConfigureRestTestClient
class CustomerControllerTests {

  private static final String API_CUSTOMERS_LOAD_URL = "/api/customers/load";
  private static final String API_CUSTOMERS_STREAM_NAIVE_URL = "/api/customers/stream-naive";
  private static final String API_CUSTOMERS_STREAM_URL = "/api/customers/stream";

  @Autowired private RestTestClient restTestClient;

  @MockitoBean private CustomerRepository customerRepository;
  @MockitoBean private CustomerEmitter customerStream;
  @MockitoBean private RandomCustomerGenerator randomCustomerGenerator;
  @MockitoBean private EntityManager entityManager;
  @MockitoBean private PlatformTransactionManager transactionManager;

  @Test
  void testLoadCustomers() {
    Customer customer = getDefaultCustomer();
    given(randomCustomerGenerator.generate(1)).willReturn(List.of(customer));

    restTestClient
        .patch()
        .uri(API_CUSTOMERS_LOAD_URL + "?amount=1")
        .exchange()
        .expectStatus()
        .isOk();

    then(randomCustomerGenerator).should().generate(1);
    then(customerRepository).should().saveAll(List.of(customer));
  }

  @Test
  void testStreamNaiveCustomers() {
    Customer customer = getDefaultCustomer();
    given(customerRepository.findAll()).willReturn(List.of(customer));

    restTestClient.patch().uri(API_CUSTOMERS_STREAM_NAIVE_URL).exchange().expectStatus().isOk();

    then(customerRepository).should().findAll();
    then(customerStream).should().send(customer);
  }

  @Test
  void testStreamCustomers() {
    Customer customer = getDefaultCustomer();
    given(customerRepository.streamAll()).willReturn(Stream.of(customer));

    restTestClient.patch().uri(API_CUSTOMERS_STREAM_URL).exchange().expectStatus().isOk();

    then(customerRepository).should().streamAll();
    then(customerStream).should().send(customer);
    then(entityManager).should().detach(customer);
  }

  private Customer getDefaultCustomer() {
    Customer customer = new Customer();
    customer.setId(1L);
    customer.setFirstName("Ivan");
    customer.setLastName("Franchin");
    return customer;
  }
}
