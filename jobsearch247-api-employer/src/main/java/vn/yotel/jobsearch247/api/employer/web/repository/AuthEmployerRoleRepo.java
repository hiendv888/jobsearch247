package vn.yotel.jobsearch247.api.employer.web.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployerRole;

public interface AuthEmployerRoleRepo extends JpaRepository<AuthEmployerRole, Long> {
}
