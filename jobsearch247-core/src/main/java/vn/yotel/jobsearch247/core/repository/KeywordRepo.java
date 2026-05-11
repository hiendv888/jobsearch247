package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.Keyword;

import java.util.List;

@Repository(value = "keywordRepo")
public interface KeywordRepo extends JpaRepository<Keyword, Long> {
    List<Keyword> getAllByGroupAndStatus(Integer group, Integer status);
}
