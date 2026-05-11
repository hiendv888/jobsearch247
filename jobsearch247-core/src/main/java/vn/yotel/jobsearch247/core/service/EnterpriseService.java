package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.Enterprise;

import java.util.List;

public interface EnterpriseService extends GenericBo<Enterprise, Long> {
    Enterprise findOneByLink(String link);

    Enterprise getOneForScanMsisdnMuaban();

    List<Enterprise> getAllForScanMsisdnMuaban();

    Enterprise getOneForScanMsisdnChoTot();

    List<Enterprise> getAllForScanMsisdnChoTot();

    List<Enterprise> getAllMuabanNoMsisidn();
}
