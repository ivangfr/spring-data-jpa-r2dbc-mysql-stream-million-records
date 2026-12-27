package com.ivanfranchin.streamerdatajpa.customer;

import static org.hibernate.jpa.HibernateHints.HINT_CACHEABLE;
import static org.hibernate.jpa.HibernateHints.HINT_FETCH_SIZE;
import static org.hibernate.jpa.HibernateHints.HINT_READ_ONLY;

import jakarta.persistence.QueryHint;
import java.util.stream.Stream;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

  @QueryHints(
      value = {
        @QueryHint(name = HINT_FETCH_SIZE, value = "" + Integer.MIN_VALUE),
        @QueryHint(name = HINT_CACHEABLE, value = "false"),
        @QueryHint(name = HINT_READ_ONLY, value = "true")
      })
  @Query(value = "SELECT c FROM Customer c")
  Stream<Customer> streamAll();
}
