package vn.yotel.jobsearch247.backscan.scheduled;

import com.google.common.base.Strings;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.JsonNode;
import com.mashape.unirest.http.Unirest;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.jpa.CandidateJob;
import vn.yotel.jobsearch247.core.jpa.FbCandidate;
import vn.yotel.jobsearch247.core.jpa.FbComment;
import vn.yotel.jobsearch247.core.service.CandidateJobService;
import vn.yotel.jobsearch247.core.service.FbCandidateService;
import vn.yotel.jobsearch247.core.service.FbCommentService;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class SetPostIdCandidateJobScheduled {
    @Resource CandidateJobService candidateJobService;
    @Resource FbCommentService fbCommentService;
    @Resource FbCandidateService fbCandidateService;
    Date last = new Date();

    boolean running = false;

    @PostConstruct
    void init() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                Long lastId = null;
                FbCandidate fbCandidate = null;
                do {
                    fbCandidate = fbCandidateService.getOneBeforeId(lastId);
                    if (fbCandidate != null) {
                        lastId = fbCandidate.getId();
                        try {
                            if (!Strings.isNullOrEmpty(fbCandidate.getFbUId())) {
                                String msisdn = getMsisdnByFbUid(fbCandidate.getFbUId());
                                fbCandidate.setPhoneNumber(msisdn);
                                fbCandidateService.update(fbCandidate);
                            }
                        } catch (Throwable t) {
                            log.error("{}", t);
                        }
                    } else {
                        if (lastId > 2) {
                            fbCandidate = new FbCandidate();
                            lastId = lastId - 2;
                        }
                    }
                } while (fbCandidate != null);
            }
        });
//        thread.start();
    }
    public String getMsisdnByFbUid(String fbUid) {
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/x-www-form-urlencoded");
            headers.put("accept", "*/*");
            headers.put("Accept-Encoding", "gzip, deflate, br");
            headers.put("Connection", "keep-alive");
            headers.put("Authorization", "bearer 323f90fa-6626-4f0d-ae8b-2a5da128934c");

            Map<String, Object> fields = new HashMap<>();
            fields.put("fbid", fbUid);

            HttpResponse<JsonNode> jsonResponse
                    = Unirest.post("http://123.30.50.68:8082/v1/customers/msisdn")
                    .headers(headers).fields(fields)
                    .asJson();

            String strJson = jsonResponse.getBody().toString();
            JSONObject jsonObject = new JSONObject(strJson);
            Integer status = (Integer) jsonObject.get("status");
            if (status == 200) {
                String content = jsonObject.get("content").toString();
                if (!Strings.isNullOrEmpty(content)) {
                    JSONObject jsonContent = new JSONObject(content);
                    return jsonContent.get("msisdn").toString();
//                    String resultCode = jsonContent.get("resultCode").toString();
//                    if (!Strings.isNullOrEmpty(resultCode) && resultCode.equals("1")) {
//                    }
                }
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return null;
    }

//    @Scheduled(cron = "0/30 * * * * ?")
    public void runEach10s() {
        log.debug("runEach10s");
        if (!running) {
            running = true;
            setPostIdCandidateJob();
            running = false;
        }
    }

    void setPostIdCandidateJob() {
        CandidateJob candidateJob = candidateJobService.getLastBeforeTimeForSetPostId(last);
        while (candidateJob!= null) {
            last = candidateJob.getCreatedTime();
            String commentId = candidateJob.getCommentId();
            String postId = null;
            FbComment fbComment = fbCommentService.findOneCmtLv1ByCommentId(commentId);
            if (fbComment == null) {
                fbComment = fbCommentService.findByReplyCommentId(commentId);
            }
            if (fbComment != null) {
                postId = fbComment.getPostId();
            } else {
                log.debug("-----------------");
                log.debug("fbComment == null");
            }

            if (!Strings.isNullOrEmpty(postId)) {
                candidateJob.setPostId(postId);
                candidateJobService.update(candidateJob);
            } else {
                log.debug("postId isNullOrEmpty: {}", postId);
                log.debug("-----------------");
            }
            candidateJob = candidateJobService.getLastBeforeTimeForSetPostId(last);
        }
    }

}
