package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.ServicePackageDuration;

import java.util.List;

@Repository("servicePackageDurationRepo")
public interface ServicePackageDurationRepo extends JpaRepository<ServicePackageDuration, Long> {
    List<ServicePackageDuration> findByTypeAndStatus(String type, Integer status);
}
