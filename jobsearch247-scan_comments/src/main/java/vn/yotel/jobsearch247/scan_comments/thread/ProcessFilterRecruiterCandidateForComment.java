package vn.yotel.jobsearch247.scan_comments.thread;

import java.util.List;
import java.util.Queue;

import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.exception.AppException;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.CandidateJob;
import vn.yotel.jobsearch247.core.jpa.FbComment;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.service.FbCandidateService;
import vn.yotel.jobsearch247.core.service.FbCommentService;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.service.FbRecruiterService;
import vn.yotel.jobsearch247.core.service.FilterService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;
import vn.yotel.thread.ManageableThread;

@Slf4j
public class ProcessFilterRecruiterCandidateForComment extends ManageableThread {

    /** Queue */
        Queue<Long /* id of FbComment */> offerFilterRecruiterCandidateForCmtQueue;

    /** Service */
        FbRecruiterService fbRecruiterService;
        FbCandidateService fbCandidateService;
        FbCommentService fbCommentService;
        FilterService filterService;
        FbGroupPostService fbGroupPostService;

    HazelcastInstance hazelcastClient = null;

    @Scheduled(cron = "0/2 * * * * ?")
    void reloadParamsEach60s() {
        log.info("ProcessFilterRecruiterCandidateForComment, reloadParamsEach60s()");
//        maxLengthContentFilterRC = Math.toIntExact(sysParamService.getAsLong("_MAX_LENGTH_CONTENT_CMT_FILTER_CANDIDATE_", 75l));
    }


    @SuppressWarnings("unchecked")
    @Override
    protected void loadParameters() throws AppException {
        super.loadParameters();

        fbRecruiterService = (FbRecruiterService) AppContext.getBean("fbRecruiterService");
        fbCandidateService = (FbCandidateService) AppContext.getBean("fbCandidateService");
        fbCommentService = (FbCommentService) AppContext.getBean("fbCommentService");
        filterService = (FilterService) AppContext.getBean("filterService");
        fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");

        loadParametersHazelcast();
    }

    boolean loadParametersHazelcast() {
        if (hazelcastClient == null) {
            hazelcastClient = HazelcastUtil.hazelcastClient();
        }
        if (hazelcastClient != null && hazelcastClient.getLifecycleService().isRunning()) {
            offerFilterRecruiterCandidateForCmtQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX+"offerFilterRecruiterCandidateForCmtQueue");
            offerFilterRecruiterCandidateForCmtQueue.size();
            return true;
        } else if (!hazelcastClient.getLifecycleService().isRunning()){
            if (!hazelcastClient.getLifecycleService().isRunning()) {
                log.error("hazelcastClient.getLifecycleService().isRunning() = false");
            }
        }
        return false;
    }

    void reloadParameterHazelcast() {
        if (hazelcastClient != null) {
            hazelcastClient = null;
        }
        hazelcastClient = HazelcastUtil.hazelcastClient();
        loadParametersHazelcast();
    }

    @SneakyThrows
    @Override
    protected boolean processSession() {
        while (!requireStop) {
            try {
                if (offerFilterRecruiterCandidateForCmtQueue.size() > 0) {
                    filterRecruiterAndCandidateForComment();
                } else {
                    Thread.sleep(1000);
                }
            } catch (HazelcastClientNotActiveException | HazelcastException e) {
                reloadParameterHazelcast();
                if (offerFilterRecruiterCandidateForCmtQueue.size() > 0) {
                    filterRecruiterAndCandidateForComment();
                } else {
                    Thread.sleep(1000);
                }
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }
        return true;
    }

    private void filterRecruiterAndCandidateForComment() {
        try {
            log.info("run ProcessFilterRecruiterCandidateForComment -> filterRecruiterAndCandidate()");
            Long id = offerFilterRecruiterCandidateForCmtQueue.poll();
            if (id != null) {
                FbComment fbComment = fbCommentService.findOne(id);
                if (fbComment != null) {
                    String content = fbComment.getCommentContent();
                    String fbAuthorId = fbComment.getUid();
                    String fbAuthorName = fbComment.getDisplayName();
                    FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(Long.valueOf(fbComment.getPostId()));

                    if(fbGroupPost.getStatus() != null && fbGroupPost.getStatus() == 1) {

                    	filterService.filterRecruiterAndCandidate(fbAuthorId, fbAuthorName, content, fbGroupPost.getJobId(), fbGroupPost.getLocationId(),
                                                                    CandidateJob.FoundFrom.FOUND_FROM_COMMENT, fbComment.getId());
                    } else {
//                    	filterService.filterRecruiterAndCandidate(fbAuthorId, fbAuthorName, content);
                    }
                } else {
                    log.error("ERROR id " + id + " from Db is null");
                }
            } else {
            }
        } catch (Throwable t) {
            log.error("{}", t);

        }
    }

}
