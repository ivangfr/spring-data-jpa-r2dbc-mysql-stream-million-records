package com.ivanfranchin.streamerdatar2dbc.customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.Message;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(CustomerEmitter.class)
class CustomerEmitterTests {

  private static final String CUSTOMERS_OUT_BINDING = "customers-out-0";

  @Autowired private CustomerEmitter customerStream;

  @MockitoBean private StreamBridge streamBridge;

  @Test
  void testSend() {
    Customer customer = getDefaultCustomer();
    given(streamBridge.send(eq(CUSTOMERS_OUT_BINDING), any(Message.class))).willReturn(true);

    customerStream.send(customer);

    ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
    then(streamBridge).should().send(eq(CUSTOMERS_OUT_BINDING), messageCaptor.capture());

    Message<Customer> message = messageCaptor.getValue();
    assertThat(message.getPayload()).isEqualTo(customer);
    assertThat(message.getHeaders().get("partitionKey")).isEqualTo(customer.getId());
  }

  private Customer getDefaultCustomer() {
    Customer customer = new Customer();
    customer.setId(1L);
    customer.setFirstName("Ivan");
    customer.setLastName("Franchin");
    return customer;
  }
}
