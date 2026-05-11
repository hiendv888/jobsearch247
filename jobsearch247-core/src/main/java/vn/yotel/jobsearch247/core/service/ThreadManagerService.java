package vn.yotel.jobsearch247.core.service;

public interface ThreadManagerService {
    boolean enableThreadScanPostByAccount(String fbAccountId);

    boolean disableThreadScanPostByAccount(String fbAccountId);

    boolean checkEnableThreadScanComment();

    void pubsubHzEnableThreadScanPostByAccount(String fbAccountId);

    void pubsubHzDisableThreadScanPostByAccount(String fbAccountId);
}
