package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.ServicePackageTransaction;
import vn.yotel.jobsearch247.core.repository.ServicePackageTransactionRepo;
import vn.yotel.jobsearch247.core.service.ServicePackageTransactionService;

import javax.annotation.Resource;
import java.util.Date;

@Service(value = "ServicePackageTransactionService")
@Transactional
public class ServicePackageTransactionServiceImpl extends GenericBoImpl<ServicePackageTransaction, Long> implements ServicePackageTransactionService {
    @Resource
    private ServicePackageTransactionRepo servicePackageTransactionRepo;

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return super.toString();
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
    }

    @Override
    public <E extends JpaRepository<ServicePackageTransaction, Long>> E getDAO() {
        return (E) servicePackageTransactionRepo;
    }

    @Override
    public Page<Object[]> getPage(Date fromDate, Date toDate, String phoneNumber, String code, String locationName,  Pageable pageable) {
        return servicePackageTransactionRepo.getPage(fromDate, toDate, phoneNumber, code, locationName, pageable);
    }
}
