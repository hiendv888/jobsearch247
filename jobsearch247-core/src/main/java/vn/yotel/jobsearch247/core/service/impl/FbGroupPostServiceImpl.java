package vn.yotel.jobsearch247.core.service.impl;

import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.repository.FbGroupPostRepo;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

@Service(value = "fbGroupPostService")
public class FbGroupPostServiceImpl extends GenericBoImpl<FbGroupPost, Long> implements FbGroupPostService {
    Logger logger = LoggerFactory.getLogger(FbGroupPostServiceImpl.class);

    @Resource
    FbGroupPostRepo fbGroupPostRepo;

    @Resource
    SysParamService sysParamService;

    @Override
    public FbGroupPostRepo getDAO() {
        return fbGroupPostRepo;
    }

    @Override
    public FbGroupPost getOneForScanComment() {
        return fbGroupPostRepo.getOneForScanComment();
    }

    @Override
    public FbGroupPost findByFbPostId(Long fbPostId) {
        return fbGroupPostRepo.findByFbPostId(fbPostId);
    }




    @Override
    public List<FbGroupPost> getList1kByStatus() {
        return fbGroupPostRepo.get1kByStatus();
    }

    @Override
    public void createAll(List<FbGroupPost> list) {
        fbGroupPostRepo.save(list);
    }

    @Override
    public List<Object[]> summaryPostByDate(Date dateRpt) {
        DateTime dateTime = new DateTime(dateRpt);
        Date fromDateRpt = dateTime.withTimeAtStartOfDay().toDate();
        Date toDateRpt = dateTime.withTime(23, 59, 59, 999).toDate();
        return fbGroupPostRepo.summaryPostDaily(fromDateRpt, toDateRpt);
    }

    @Override
    public Integer summaryPostByDateAndFbGroupId(Date dateRpt, String fbGroupId) {
        DateTime dateTime = new DateTime(dateRpt);
        Date fromDateRpt = dateTime.withTimeAtStartOfDay().toDate();
        Date toDateRpt = dateTime.withTime(23, 59, 59, 999).toDate();
        return fbGroupPostRepo.summaryPostByDateRptAndFbGroupId(fromDateRpt, toDateRpt, fbGroupId);
    }

    @Override
    public List<Object[]> getFbGroupPostById(BigInteger id) {
        return fbGroupPostRepo.getFbGroupPostById(id);
    }

    @Override
    public Page<Object[]> getPageFbGroupPostByStatusAndDate(Date searchDate1, Date searchDate2, Long post_id, Long group_id, Long job_id, Integer location_id, Integer status, Pageable pageable) {
        return fbGroupPostRepo.getPageFbGroupPostByDateAndStatus(searchDate1, searchDate2, post_id, group_id, job_id, location_id, status, pageable);
    }

    @Override
    public List<FbGroupPost> getAllAbleScanComment() {
        Integer minuteInterval = sysParamService.getAsLong("_MINUTE_INTERVAL_BETWEEN_SCANS_CMT_", 5l).intValue();
        Date time = ((new DateTime()).minusMinutes(minuteInterval)).toDate();
        List<FbGroupPost> ableScanCmtList = fbGroupPostRepo.getAllAbleScanCmt(time);
        return ableScanCmtList;
    }

    @Override
    public FbGroupPost getById(BigInteger id) {
        return fbGroupPostRepo.getById(id);
    }

    @Override
    public FbGroupPost getByFbGroupId(String postId) {
        return fbGroupPostRepo.getByFbGroupId(postId);
    }

    @Override
    public List<FbGroupPost> getAbleFilterList() {
        return fbGroupPostRepo.getAbleFilterList();
    }

    @Override
    public List<BigInteger> getListFbGroupPostIdDivisionToPartner(Integer statusDivisionPartner) {
        return fbGroupPostRepo.getListFbGroupPostIdDivisionToPartner(statusDivisionPartner);
    }

    @Override
    public List<FbGroupPost> listContentError() {
        return fbGroupPostRepo.listContentError();
    }

    @Override
    public List<FbGroupPost> getAllByIdFrame(Long id1, Long id2) {
        return fbGroupPostRepo.getAllByIdFrame(id1, id2);
    }

    @Override
    public FbGroupPost getOneForTestConvertDate() {
        return fbGroupPostRepo.getOneForTestConvertDate();
    }

    @Override
    public FbGroupPost getOneForConvertDate(Long fromId) {
        return fbGroupPostRepo.getOneForConvertDate(fromId);
    }

    @Override
    public List<FbGroupPost> getListByPostTimeFrameAndLastScanCmtEnd(Date fromTime, Date toTime, Date lastTimeScanCmtEnd) {
        return fbGroupPostRepo.getListByPostTimeFrameAndLastScanCmtEnd(fromTime, toTime, lastTimeScanCmtEnd);
    }

    @Override
    public FbGroupPost getOneRecruitPost() {
        return fbGroupPostRepo.getOneRecruitPost();
    }

    @Override
    public FbGroupPost getOneRecruitPostByFbGroupId(String fbGroupId) {
        return fbGroupPostRepo.getOneRecruitPostByFbGroupId(fbGroupId);
    }

    @Override
    public long countNewPosts(Date startOfDay) {
        return fbGroupPostRepo.countNewPosts(startOfDay);
    }

    /*@Override
    public FbGroupPost getFbGroupPostByStatus1AndBestLastTimeScanCmt() {
        return fbGroupPostRepo.getFbGroupPostByStatus1AndBestLastTimeScanCmt();
    }

    @Override
    public Page<Object[]> getPageFbGroupPostByStatus(int status, Pageable pageable) {
        if (status == 1) {
            return fbGroupPostRepo.getPageFbGroupPostByStatusSuccess(pageable);
        } else {
            return fbGroupPostRepo.getPageFbGroupPostByStatus(pageable);
        }
    }

    @Override
    public List<FbGroupPost> getAllStatus1() {
        return fbGroupPostRepo.getAllStatus1();
    }

    @Override
    public List<FbGroupPost> getAllStatus1ByFbAccountScanId(Long fbAccountScanId) {
        return fbGroupPostRepo.getAllStatus1ByFbAccountScanId(fbAccountScanId);
    }

    @Override
    public Page<Object[]> getPageFbGroupPost(Pageable pageable) {
        return fbGroupPostRepo.getPageFbGroupPost(pageable);
    }

    @Override
    public List<FbGroupPost> getList1kAfterId(Long id) {
        return null;
    }*/
}
