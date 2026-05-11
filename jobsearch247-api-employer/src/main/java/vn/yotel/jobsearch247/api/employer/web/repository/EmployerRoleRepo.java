package vn.yotel.jobsearch247.api.employer.web.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.api.employer.web.jpa.EmployerRole;

import java.util.List;

@Repository(value = "employerRoleRepo")
public interface EmployerRoleRepo extends JpaRepository<EmployerRole, Long> {

    @Query(value = "select er.name from auth_employer_role ar join employer_role er where ar.user_id=:user_id and er.status = :status", nativeQuery = true)
    List<String> getRolesByUserIdAndStatus(@Param(value = "user_id") Long userId, @Param(value = "status") Integer status);
}
