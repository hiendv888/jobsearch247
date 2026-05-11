package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.Enterprise;

import java.util.List;

@Repository(value = "enterpriseRepo")
public interface EnterpriseRepo extends JpaRepository<Enterprise, Long> {
    Enterprise findOneByLink(String link);

    @Query(value = "select * from enterprise where id < 5826 and msisdn is null limit 1",nativeQuery = true)
    Enterprise getOneForScanMsisdnMuaban();

    @Query(value = "select * from enterprise where id < 5826 and status = 0",nativeQuery = true)
    List<Enterprise> getAllForScanMsisdnMuaban();

    @Query(value = "select * from enterprise where id > 5824 and msisdn is null limit 1",nativeQuery = true)
    Enterprise getOneForScanMsisdnChoTot();

    @Query(value = "select * from enterprise where id > 15218 and status = 0",nativeQuery = true)
    List<Enterprise> getAllForScanMsisdnChoTot();

    @Query(value = "SELECT e FROM Enterprise e WHERE e.id > 122242 and e.msisdn = ''")
    List<Enterprise> getAllMuabanNoMsisidn();
}
