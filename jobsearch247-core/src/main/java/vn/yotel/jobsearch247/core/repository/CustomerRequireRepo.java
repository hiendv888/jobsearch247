package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.CustomerRequire;

import java.util.Date;
import java.util.List;

@Repository(value = "customerRequireRepo")
public interface CustomerRequireRepo extends JpaRepository<CustomerRequire, Long> {
    CustomerRequire findByRequireCode(String requireCode);

    @Query(value = "select cu from CustomerRequire cu where " +
            "(:requireType is null or cu.requireType = :requireType ) and " +
            "(:requireCode is null or cu.requireCode = :requireCode ) and " +
            "(:ip is null or cu.ip = :ip ) and  " +
            "(:phoneNumber is null or cu.phoneNumber = :phoneNumber ) and " +
            "(:status is null or cu.status = :status ) and " +
            "(cu.createdTime between :fromDate and :toDate)")
    Page<CustomerRequire> getPage(
            Pageable pageable,
            @Param("requireType") String requireType,
            @Param("requireCode") String requireCode,
            @Param("phoneNumber") String phoneNumber,
            @Param("ip") String ip,
            @Param("status") Integer status,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate);

    @Query(value = "select cu from CustomerRequire cu where cu.phoneNumber = :phoneNumber and cu.status in (:listStatus)")
    List<CustomerRequire> findByPhoneNumberAndStatus(@Param("phoneNumber") String phoneNumber, @Param("listStatus") List<Integer> status);
}