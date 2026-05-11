package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.CustomerInfo;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

@Repository(value = "customerInfoRepo")
public interface CustomerInfoRepo extends JpaRepository<CustomerInfo, Long> {
    public CustomerInfo findByUserId(Long userId);
    public CustomerInfo findByEmail(String email);


    @Query(value = "SELECT c.id, c.user_id, c.full_name, c.phone_number, c.email, c.address, a.created_date, a.status " +
            "FROM customer_info c " +
            "JOIN auth_employer a ON a.user_name = c.phone_number " +
            "where ( c.phone_number = :phoneNumber or :phoneNumber is null ) " +
            "ORDER BY a.created_date DESC " +
            "\n-- #pageable\n",
            countQuery = "select count(*) " +
                    " from customer_info c" +
                    " JOIN auth_employer a ON a.user_name = c.phone_number " +
                    " where ( c.phone_number = :phoneNumber or :phoneNumber  is null ) ",
            nativeQuery = true)
    Page<Object[]> findAccountCustomer(@Param("phoneNumber") String phoneNumber, Pageable pageable);
}
