package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.CharacterSpecial;

import java.util.List;

@Repository(value = "characterSpecialRepo")
public interface CharacterSpecialRepo extends JpaRepository<CharacterSpecial, Long> {
    List<CharacterSpecial> findAllByStatus(Integer status);

    List<CharacterSpecial> getAllByTypeAndStatus(String type, Integer status);

    @Query(value = "select * from character_special c where c.str_special = :strSpecial limit 1", nativeQuery = true)
    CharacterSpecial getFirstByStrSpecial(@Param("strSpecial") String strSpecial);
}
