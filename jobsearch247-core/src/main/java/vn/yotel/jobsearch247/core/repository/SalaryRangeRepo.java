package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.yotel.jobsearch247.core.jpa.SalaryRange;

import java.util.List;

public interface SalaryRangeRepo extends JpaRepository<SalaryRange, Integer> {
}
