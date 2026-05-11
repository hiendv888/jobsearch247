package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.yotel.jobsearch247.core.jpa.ServicePackageTransaction;

import java.util.Date;

public interface ServicePackageTransactionRepo extends JpaRepository<ServicePackageTransaction, Long > {

    @Query(
            value = "select " +
                    "  spt.id, spt.phone_number, spt.service_package_code, spt.service_package_cost, spt.location_name, spt.created_time " +
                    " from service_package_transaction spt" +
                    " where ( spt.created_time between :fromDate and :toDate )" +
                    "  and ( :phoneNumber is null or spt.phone_number = :phoneNumber ) " +
                    "  and ( :code is null or spt.service_package_code = :code )" +
                    "  and ( :locationName is null or spt.location_name = :locationName) " +
                    " order by spt.created_time desc \n-- #pageable\n",
            countQuery = " select count(*) from service_package_transaction spt " +
                    " where ( spt.created_time between :fromDate and :toDate ) " +
                    "  and ( :phoneNumber is null or spt.phone_number = :phoneNumber ) " +
                    "  and ( :code is null or spt.service_package_code = :code )" +
                    "  and ( :locationName is null or spt.location_name = :locationName )" ,
            nativeQuery = true)
    Page<Object[]> getPage(@Param("fromDate") Date fromDate,@Param("toDate") Date toDate,
                           @Param("phoneNumber") String phoneNumber, @Param("code") String code, @Param("locationName") String locationName,
                           Pageable pageable);

}
