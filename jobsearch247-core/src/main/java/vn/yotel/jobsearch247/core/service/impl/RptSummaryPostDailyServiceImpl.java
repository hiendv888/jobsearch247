package vn.yotel.jobsearch247.core.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.jpa.RptSummaryPostDaily;
import vn.yotel.jobsearch247.core.repository.RptSummaryPostDailyRepo;
import vn.yotel.jobsearch247.core.service.FbGroupService;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.service.RptSummaryPostDailyService;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service(value = "rptSummaryPostDailyService")
@Slf4j
public class RptSummaryPostDailyServiceImpl extends GenericBoImpl<RptSummaryPostDaily, Long> implements RptSummaryPostDailyService {

    @Resource
    private RptSummaryPostDailyRepo rptSummaryPostDailyRepo;

    @Resource
    FbGroupPostService fbGroupPostService;

    @Resource
    FbGroupService fbGroupService;

    @Override
    public RptSummaryPostDailyRepo getDAO() {
        return rptSummaryPostDailyRepo;
    }

    @Override
    public void doSummaryPostYesterday() {
        log.info("doSummaryPostYesterday()");
        Date yesterday = (new DateTime()).minusDays(1).withTimeAtStartOfDay().toDate();

        List<RptSummaryPostDaily> listRpt = rptSummaryPostDailyRepo.getAllByDateRpt(yesterday);
        Map<String, RptSummaryPostDaily> mapRpt = new HashMap<>();
        for (RptSummaryPostDaily rpt : listRpt) {
            mapRpt.put(rpt.getFbGroupId(), rpt);
        }

        List<Object[]> dataRpt = fbGroupPostService.summaryPostByDate(yesterday);
        Map<String, Long> mapDataRpt = new HashMap<>();

        for (Object[] o : dataRpt) {

            try {
                String fbGroupId = (String) o[0];
                Long amountPost = (Long) o[1];
                mapDataRpt.put(fbGroupId, amountPost);
            } catch (Exception e) {
                log.error("{}", e);
            }
        }

        List<FbGroup> lisActiveGroups = fbGroupService.getAllActiveGroup();
        for (FbGroup fbGroup : lisActiveGroups) {
            try {
                RptSummaryPostDaily rpt = mapRpt.get(fbGroup.getFbGroupId());
                if (rpt == null) {
                    rpt = RptSummaryPostDaily.createInstanceDefault();
                    rpt.setDateRpt(yesterday);
                    rpt.setFbGroupId(fbGroup.getFbGroupId());
                    rpt.setFbGroupName(fbGroup.getFbGroupName());
                    mapRpt.put(rpt.getFbGroupId(), rpt);
                }
                if (fbGroup.getAmountPostDaily() != null) {
                    rpt.setAmountPostFbSuggest(fbGroup.getAmountPostDaily());
                }

                Long amountPost = mapDataRpt.get(fbGroup.getFbGroupId());
                if (amountPost != null) {
                    rpt.setAmountPost(amountPost.intValue());
                    if (rpt.getAmountPostFbSuggest() != null && rpt.getAmountPostFbSuggest() > 0) {
                        Integer rate = rpt.getAmountPost() * 100 / rpt.getAmountPostFbSuggest();
                        rpt.setRate(rate);
                    }
                }
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }

        rptSummaryPostDailyRepo.save(mapRpt.values());
    }

    @Override
    public void doSummaryPostsToday() {
        Date today = (new DateTime()).withTimeAtStartOfDay().toDate();
        List<FbGroup> activeGroups = fbGroupService.getAllActiveGroup();
        Map<String, RptSummaryPostDaily> mapRpt = new HashMap<>();

        for (FbGroup fbGroup : activeGroups) {
            RptSummaryPostDaily rpt = rptSummaryPostDailyRepo.findOneByDateRptAndFbGroupId(today, fbGroup.getFbGroupId());
            if (rpt == null) {
                rpt = RptSummaryPostDaily.createInstanceDefault();
                rpt.setFbGroupId(fbGroup.getFbGroupId());
                rpt.setFbGroupName(fbGroup.getFbGroupName());
                if (fbGroup.getAmountPostDaily() != null) {
                    rpt.setAmountPostFbSuggest(fbGroup.getAmountPostDaily());
                }
            }
            mapRpt.put(rpt.getFbGroupId(), rpt);
        }

        List<Object[]> dataRpt = fbGroupPostService.summaryPostByDate(today);
        for (Object[] o : dataRpt) {
            try {
                String fbGroupId = (String) o[0];
                Long amountPost = (Long) o[1];
                RptSummaryPostDaily rpt = mapRpt.get(fbGroupId);
                rpt.setAmountPost(amountPost.intValue());

                if (rpt.getAmountPostFbSuggest() != 0) {
                    Integer rate = (rpt.getAmountPost() * 100) / rpt.getAmountPostFbSuggest();
                    rpt.setRate(rate);
                }
            } catch (Exception e) {
                log.error("{}", e);
            }
        }

        rptSummaryPostDailyRepo.save(mapRpt.values());
    }

    @Override
    public void doSummaryPostsTodayForGroup(String fbGroupId) {
        try {
            Date today = (new DateTime()).withTimeAtStartOfDay().toDate();
            FbGroup fbGroup = fbGroupService.findOneByFbGroupId(fbGroupId);
            RptSummaryPostDaily rpt = rptSummaryPostDailyRepo.findOneByDateRptAndFbGroupId(today, fbGroup.getFbGroupId());
            if (rpt == null) {
                rpt = RptSummaryPostDaily.createInstanceDefault();
                rpt.setFbGroupId(fbGroup.getFbGroupId());
                rpt.setFbGroupName(fbGroup.getFbGroupName());
                if (fbGroup.getAmountPostDaily() != null) {
                    rpt.setAmountPostFbSuggest(fbGroup.getAmountPostDaily());
                }
            }

            Integer amountPost = fbGroupPostService.summaryPostByDateAndFbGroupId(today, fbGroupId);
            if (amountPost != null) {
                rpt.setAmountPost(amountPost);

                if (rpt.getAmountPostFbSuggest() != null && rpt.getAmountPostFbSuggest() > 0) {
                    Integer rate = rpt.getAmountPost() * 100 / rpt.getAmountPostFbSuggest();
                    rpt.setRate(rate);
                }
            }

            rptSummaryPostDailyRepo.save(rpt);
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    @Override
    public void reSummaryPostYesterday() {
        log.info("reSummaryPostYesterday()");
        Date yesterday = (new DateTime()).minusDays(1).withTimeAtStartOfDay().toDate();
        List<Object[]> dataRpt = fbGroupPostService.summaryPostByDate(yesterday);

        List<RptSummaryPostDaily> listRptDb = rptSummaryPostDailyRepo.getAllByDateRpt(yesterday);

        for (Object[] o : dataRpt) {
            String fbGroupId = (String) o[0];
            Long amountPost = (Long) o[1];

            for (RptSummaryPostDaily rpt : listRptDb) {
                if (rpt.getFbGroupId().equals(fbGroupId)) {
                    rpt.setAmountPost(amountPost.intValue());
                    Integer rate = (rpt.getAmountPost() * 100) / rpt.getAmountPostFbSuggest();
                    rpt.setRate(rate);
                    update(rpt);
                    break;
                }
            }
        }
    }

    @Override
    public Page<RptSummaryPostDaily> getPageByDateRpt(Date fromDateRpt, Date toDateRpt, Pageable pageable) {
        return rptSummaryPostDailyRepo.getPageByDateRpt(fromDateRpt, toDateRpt , pageable);
    }
}
