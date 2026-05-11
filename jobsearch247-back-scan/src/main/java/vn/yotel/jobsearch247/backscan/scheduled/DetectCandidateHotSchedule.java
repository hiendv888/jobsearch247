package vn.yotel.jobsearch247.backscan.scheduled;

import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.jpa.CandidateJob;
import vn.yotel.jobsearch247.core.jpa.FbCandidate;
import vn.yotel.jobsearch247.core.service.CandidateJobService;
import vn.yotel.jobsearch247.core.service.FbCandidateService;
import vn.yotel.jobsearch247.core.service.FbCommentService;

import javax.annotation.Resource;
import java.util.*;

@Component
@Slf4j
public class DetectCandidateHotSchedule {

    @Resource CandidateJobService candidateJobService;
    @Resource FbCandidateService fbCandidateService;
    @Resource FbCommentService fbCommentService;

//    @Scheduled(cron = "1 0 * * * ?")
    void runEachHour() {
        log.info("runEachHour()");
        detectHotCandidate();
    }

    void detectHotCandidate() {
        List<CandidateJob> list = candidateJobService.getAllForDetectHotCandidate();
        Map<Long /* id of fb_candidate */, Integer /* is hot */> mapId_isHot = new HashMap<>();
        DateTime fromTime = (new DateTime()).minusWeeks(1);
        List<CandidateJob> listForUpdate = new ArrayList<>();
        for (CandidateJob cj : list) {
//            log.debug("candidate job,id: {}", cj.getId());
            Integer isHost = mapId_isHot.get(cj.getFbCandidateId());
            if (isHost == null) {
                FbCandidate fbCandidate = fbCandidateService.findOne(cj.getFbCandidateId());
                String uid = fbCandidate.getFbUId();

                Integer amountPost = fbCommentService.getAmountPostByUidAndFromTimeCmt(uid, fromTime.toDate());
                if (amountPost >= 3) {
                    isHost = 1;
                } else {
                    isHost = 0;
                }
                mapId_isHot.put(cj.getFbCandidateId(), isHost);
            }

            if (cj.getHotCandidate() == null || cj.getHotCandidate() != isHost) {
                cj.setHotCandidate(isHost);
                listForUpdate.add(cj);
            }
        }

        if (listForUpdate.size() > 0) {
            log.debug("update candidate hot : listForUpdate.size() = {}", listForUpdate.size());
        }
        candidateJobService.getDAO().save(listForUpdate);
    }
}
