package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.EmployerTracing;

@Repository(value = "employerTracingRepo")
public interface EmployerTracingRepo extends JpaRepository<EmployerTracing, Long> {

}
