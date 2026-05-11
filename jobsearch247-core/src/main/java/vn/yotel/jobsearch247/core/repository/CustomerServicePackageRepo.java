package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.CustomerServicePackage;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

@Repository(value = "customerServicePackageRepo")
public interface CustomerServicePackageRepo extends JpaRepository<CustomerServicePackage, Long> {

    @Query(value = "select s from CustomerServicePackage  s where " +
            "(:userId is null or s.customerUserId = :userId) and " +
            "(:servicePackageId is null or s.servicePackageId = :servicePackageId) and " +
            "(:status is null or s.status = :status)")
    List<CustomerServicePackage> findBy(@Param("userId") Long userId,
                                        @Param("servicePackageId") Long servicePackageId, @Param("status") Integer status);

    @Query(value = "update CustomerServicePackage c set c.status = :status where c.id in (:listId)")
    List<CustomerServicePackage> updateStatus(@Param("listId") List<Long> listId, @Param("status") Integer status);

    CustomerServicePackage findByCustomerUserIdAndServicePackageId(Long userId, Long servicePackageId);

    @Query(value = "select " +
            "s.id, s.location_id, s.location_name, c.last_register, c.expired_time, c.status " +
            "from customer_service_package c " +
            "left join service_package s " +
            "on c.service_package_id = s.id " +
            "where c.customer_user_id = :userId and " +
            "(:status is null or c.status = :status) " +
            "order by c.last_register desc", nativeQuery = true)
    List<Object[]> getListByCustomerUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);

    @Query(value = "select " +
            "s.id, s.location_id, s.location_name, c.last_register, c.expired_time, c.status " +
            "from customer_service_package c " +
            "left join service_package s " +
            "on c.service_package_id = s.id " +
            "where c.customer_user_id = :userId and " +
            "(:status is null or c.status = :status) " +
            "order by s.location_name asc", nativeQuery = true)
    List<Object[]> getListByUserIdAndStatusOrderByLocationName(@Param("userId") Long userId, @Param("status") Integer status);


    @Query(
            value = "select csp.id, csp.customer_user_id, c.full_name, c.phone_number, sp.location_name, csp.last_register, csp.expired_time " +
                    " from customer_service_package csp" +
                    " join customer_info c on c.user_id = csp.customer_user_id" +
                    " join service_package sp on sp.id = csp.service_package_id" +
                    " where ( csp.last_register between  :fromDate and :toDate )  " +
                    " and ( :phoneNumber is null or  c.phone_number = :phoneNumber )" +
                    " and ( :locationId is null or sp.location_id = :locationId )" +
                    " order by csp.last_register DESC " +
                    "  \n-- #pageable\n ",
            countQuery = " select count(*) from customer_service_package csp " +
                    " join customer_info c on c.user_id = csp.customer_user_id" +
                    " join service_package sp on sp.id = csp.service_package_id" +
                    " where ( csp.last_register between :fromDate and :toDate ) " +
                    " and ( :phoneNumber is null or c.phone_number = :phoneNumber )" +
                    " and ( :locationId is null or sp.location_id = :locationId )",
            nativeQuery = true)
    Page<Object[]> findPage(@Param("fromDate") Timestamp fromDate, @Param("toDate") Timestamp toDate,
                            @Param("phoneNumber") String phoneNumber, @Param("locationId") Integer locationId, Pageable pageable);

    @Query(
            value = "select csp.id, csp.customer_user_id, c.full_name, c.phone_number, sp.location_name, csp.last_register, csp.expired_time " +
                    " from customer_service_package csp" +
                    " join customer_info c on c.user_id = csp.customer_user_id" +
                    " join service_package sp on sp.id = csp.service_package_id" +
                    " where " +
                    " ( :userId is null or csp.customer_user_id = :userId )" +
                    " order by csp.last_register DESC " +
                    "  \n-- #pageable\n ",
            countQuery = " select count(*) from customer_service_package csp " +
                    " join customer_info c on c.user_id = csp.customer_user_id" +
                    " join service_package sp on sp.id = csp.service_package_id" +
                    " where  " +
                    "( :userId is null or csp.customer_user_id = :userId )",
            nativeQuery = true)
    Page<Object[]> findByUserId(@Param("userId") Long userId, Pageable pageable);

//    @Query(
//            value = "select csp.id, csp.customerUserId, c.fullName, c.phoneNumber, sp.locationName, csp.lastRegister, csp.expiredTime " +
//                    " from  CustomerServicePackage csp" +
//                    " join CustomerInfo c on c.userId = csp.customerUserId" +
//                    " join ServicePackage sp on sp.id = csp.servicePackageId" +
//                    " where ( csp.lastRegister between :fromDate and :toDate ) or ( :fromDate is null and :toDate is null ) " +
//                    " and ( :phoneNumber is null or  c.phoneNumber = :phoneNumber )" +
//                    " and ( :locationId is null or sp.locationId = :locationId )" +
//                    " order by csp.lastRegister DESC ",
//            countQuery = " select count(csp.id) from CustomerServicePackage csp " +
//                    " join CustomerInfo c on c.userId = csp.customerUserId" +
//                    " join ServicePackage sp on sp.id = csp.servicePackageId" +
//                    " where ( csp.lastRegister between  :fromDate and :toDate ) or ( :fromDate is null and :toDate is null ) " +
//                    " and ( :phoneNumber is null or  c.phoneNumber = :phoneNumber )" +
//                    " and ( :locationId is null or sp.locationId = :locationId )",
//            nativeQuery = false)
//    Page<Object[]> findPageHQL(@Param("fromDate") Date fromDate, @Param("toDate") Date toDate,
//                            @Param("phoneNumber") String phoneNumber, @Param("locationId") Integer locationId, Pageable pageable);

}