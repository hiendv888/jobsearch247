package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;

import java.util.List;

public interface ServicePackageRepo extends JpaRepository<ServicePackage, Long> {
    List<ServicePackage> findByStatus(Integer status);

    ServicePackage findByLocationId(Integer locationId);
}
