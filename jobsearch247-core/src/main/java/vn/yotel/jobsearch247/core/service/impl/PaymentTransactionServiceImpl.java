package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.PaymentTransaction;
import vn.yotel.jobsearch247.core.repository.PaymentTransactionRepo;
import vn.yotel.jobsearch247.core.service.PaymentTransactionService;

import javax.annotation.Resource;

@Service(value = "paymentTransactionService")
public class PaymentTransactionServiceImpl extends GenericBoImpl<PaymentTransaction, Long> implements PaymentTransactionService {

    @Resource
    private PaymentTransactionRepo paymentTransactionRepo;

    @Override
    public <E extends JpaRepository<PaymentTransaction, Long>> E getDAO() {
        return (E) paymentTransactionRepo;
    }
}
