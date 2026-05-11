package vn.yotel.jobsearch247.scan_posts.service;

public interface ScanPostManagerService {
    void offerScanPostForFbGroup(String fbGroupId);

    void scanAllGroupActive();

    void requestJoinGroupForAllGroup();
}
