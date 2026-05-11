package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.ScanPostHistory;

import java.util.Date;

public interface ScanPostHistoryService extends GenericBo<ScanPostHistory, Long> {
    ScanPostHistory getLastHistoryByFbAccountIdAndDate(String fbAccountId, Date date);
}
