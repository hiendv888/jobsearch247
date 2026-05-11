package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.HistoryScanError;

@Repository(value = "historyScanErrorRepo")
public interface HistoryScanErrorRepo extends JpaRepository<HistoryScanError, Long> {
}
