package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.yotel.jobsearch247.core.jpa.PaymentTransaction;

public interface PaymentTransactionRepo extends JpaRepository<PaymentTransaction, Long> {
}
