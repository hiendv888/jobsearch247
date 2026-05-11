package vn.yotel.jobsearch247.scan_posts.thread;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.exception.AppException;
import vn.yotel.jobsearch247.core.jpa.CandidateJob;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.service.FbCandidateService;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.service.FilterService;
import vn.yotel.jobsearch247.core.service.FbRecruiterService;
import vn.yotel.thread.ManageableThread;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Slf4j
public class ProcessFilterRecruiterAndCandidate extends ManageableThread {

    /** Queue */
        Queue<Long /* fbPostId */> offerFilterRecruiterAndCandidateQueue = new ConcurrentLinkedQueue();;

    /** Service */
        FbRecruiterService fbRecruiterService;
        FbCandidateService fbCandidateService;
        FbGroupPostService fbGroupPostService;
        FilterService filterService;


    @SuppressWarnings("unchecked")
    @Override
    protected void loadParameters() throws AppException {
        super.loadParameters();

//        offerFilterRecruiterAndCandidateQueue = (Queue<String>) AppContext.getBean("offerFilterRecruiterAndCandidateQueue");

        fbRecruiterService = (FbRecruiterService) AppContext.getBean("fbRecruiterService");
        fbCandidateService = (FbCandidateService) AppContext.getBean("fbCandidateService");
        fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");
        filterService = (FilterService) AppContext.getBean("filterService");

    }

    @Override
    protected boolean processSession() {
        while (!requireStop) {
            try {
                List<FbGroupPost> ableFilterList = fbGroupPostService.getAbleFilterList();
                log.info("ableFilterList size = {}", ableFilterList.size());
                if (ableFilterList.size() > 0) {
                    for (FbGroupPost fbGroupPost : ableFilterList) {
                        log.debug("fbPostId each fbGroupPost: {}", fbGroupPost.getFbPostId());
                        try {
                            offerFilterRecruiterAndCandidateQueue.offer(fbGroupPost.getFbPostId());
                        } catch (Throwable t) {
                            log.error("{}", t.getStackTrace());
                        }
                    }

                    while (offerFilterRecruiterAndCandidateQueue.size() > 0) {
                        filterRecruiterAndCandidate();
                    }
                } else {
                    Thread.sleep(30000);
                }
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }
        return true;
    }

    private void filterRecruiterAndCandidate() {
        try {
            log.info("call ProcessFilterRecruiterAndCandidate (post) -> filterRecruiterAndCandidate()");

            Long fbPostId = offerFilterRecruiterAndCandidateQueue.poll();
            if (fbPostId != null) {
                FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(fbPostId);

                if (fbGroupPost != null) {
                    fbGroupPost.setStatusFilterRecruiterCandidate(1);
                    fbGroupPostService.update(fbGroupPost);

                    String content = fbGroupPost.getPostContent();
                    String fbAuthorId = fbGroupPost.getPostAuthorId();
                    String fbAuthorName = fbGroupPost.getPostAuthor();
                    Long jobId = fbGroupPost.getJobId();
                    Integer locationId = fbGroupPost.getLocationId();

                    filterService.filterRecruiterAndCandidate(fbAuthorId, fbAuthorName, content, jobId, locationId,
                                                                CandidateJob.FoundFrom.FOUND_FROM_POST, fbPostId);
                } else {
                    log.error("ERROR fbGroupPost " + fbPostId + " from Db is null");
                }
            } else {
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }
}
