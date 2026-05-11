package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.LogRequestFacebook;

@Repository(value = "logRequestFacebookRepo")
public interface LogRequestFacebookRepo extends JpaRepository<LogRequestFacebook, Long> {
}
