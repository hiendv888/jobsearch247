package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.FbTopic;

@Repository(value = "fbTopicRepo")
public interface FbTopicRepo extends JpaRepository<FbTopic, Long> {
}
