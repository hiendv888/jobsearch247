package vn.yotel.jobsearch247.api.employer.web.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;

import java.util.List;

@Repository("authEmployerRepo")
public interface AuthEmployerRepo extends JpaRepository<AuthEmployer, Long> {

    AuthEmployer findByUserName(String username);

    @Query(value = "SELECT u FROM AuthEmployer u WHERE (:username IS NULL OR u.userName LIKE CONCAT('%', :username, '%'))", nativeQuery = false)
    Page<AuthEmployer> findUsers(@Param(value = "username") String username, Pageable page);

    @Query(value = "SELECT u FROM AuthEmployer u WHERE (:username IS NULL OR u.userName LIKE CONCAT('%', :username, '%'))"
            + " AND (:status IS NULL or u.status = :status)", nativeQuery = false)
    List<AuthEmployer> findAllUsers(@Param(value = "username") String username, @Param("status") Byte status);

    @Query(value = "SELECT u.id, u.userName, u.fullName, u.email, u.status, u.createdDate "
            + " FROM AuthEmployer u WHERE (:userName IS NULL OR :userName = '' OR u.userName LIKE CONCAT('%', :userName, '%'))"
            + " AND (:email IS NULL OR :email = '' OR u.email = :email)", nativeQuery = false)
    Page<Object[]> listUsers(@Param(value = "userName") String userName, @Param(value = "email") String email, Pageable pageable);

    AuthEmployer findByEmail(String email);

}
