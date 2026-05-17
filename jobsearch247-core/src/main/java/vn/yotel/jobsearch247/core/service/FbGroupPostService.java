package vn.yotel.jobsearch247.core.service;

import jnr.ffi.annotations.In;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

public interface FbGroupPostService extends GenericBo<FbGroupPost, Long> {
    FbGroupPost getOneForScanComment();

    FbGroupPost findByFbPostId(Long fbPostId);

    List<FbGroupPost> getList1kByStatus();

    void createAll(List<FbGroupPost> list);

    List<Object[]> summaryPostByDate(Date dateRpt);

    Integer summaryPostByDateAndFbGroupId(Date dateRpt, String fbGroupId);

    List<FbGroupPost> getAllAbleScanComment();

    FbGroupPost getById(BigInteger id);

    FbGroupPost getByFbGroupId(String postId);


    List<FbGroupPost> getAbleFilterList();

    List<Object[]> getFbGroupPostById(BigInteger id);

    Page<Object[]> getPageFbGroupPostByStatusAndDate(Date searchDate1, Date searchDate2, Long post_id, Long group_id, Long job_id, Integer location_id, Integer status, Pageable pageable);

    List<BigInteger> getListFbGroupPostIdDivisionToPartner(Integer statusDivisionPartner);

    List<FbGroupPost> listContentError();

    /*FbGroupPost getFbGroupPostByStatus1AndBestLastTimeScanCmt();
    List<FbGroupPost> getAllStatus1();
    List<FbGroupPost> getAllStatus1ByFbAccountScanId(Long fbAccountScanId);
    Page<Object[]> getPageFbGroupPost(Pageable pageable);
    Page<Object[]> getPageFbGroupPostByStatus(int status, Pageable pageable);
    List<FbGroupPost> getList1kAfterId(Long id);*/

    List<FbGroupPost> getAllByIdFrame(Long id1, Long id2);

    FbGroupPost getOneForTestConvertDate();

    FbGroupPost getOneForConvertDate(Long fromId);

    List<FbGroupPost> getListByPostTimeFrameAndLastScanCmtEnd(Date fromTime, Date toTime, Date lastTimeScanCmtEnd);

    FbGroupPost getOneRecruitPost();

    FbGroupPost getOneRecruitPostByFbGroupId(String fbGroupId);

    long countNewPosts(Date startOfDay);
}
