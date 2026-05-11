package vn.yotel.jobsearch247.backscan.scheduled;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.jpa.FbComment;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.service.FbCommentService;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.util.DateTimeUtils;
import vn.yotel.jobsearch247.core.util.TelegramNotifierUtils;

import javax.annotation.Resource;
import java.util.Date;

@Component
@Slf4j
public class ConvertTimeScheduled {
    @Resource FbGroupPostService fbGroupPostService;
    @Resource FbCommentService fbCommentService;

    Long lastIdFbGroupPost = null;
    Long lastIdFbComment = null;
    boolean converting = false;

//    @Scheduled(cron = "0/30 * * * * ?")
    public void runEach10s() {
        log.debug("runEach10s");
        if (!converting) {
            converting = true;
            convertTimeOfPost();
            convertTimeOfComment();
            converting = false;
        }
    }

    public synchronized void convertTimeOfPost() {
        try {
            FbGroupPost fbGroupPost = null;
            do {
                fbGroupPost = fbGroupPostService.getOneForConvertDate(lastIdFbGroupPost);
                if (fbGroupPost != null) {
                    log.info("fbGroupPost: id: {}", fbGroupPost.getId());
                    lastIdFbGroupPost = fbGroupPost.getId();
                    Date date = DateTimeUtils.getDateFromTitle(fbGroupPost.getPageUrl(), fbGroupPost.getCreatedDate());
                    if (date != null) {
                        fbGroupPost.setFbPostCreatedDate(date);
                        fbGroupPostService.update(fbGroupPost);
                    } else {
                        TelegramNotifierUtils.Bot01.sendMessageText("not convert time, fbGroupPost: id: "+ fbGroupPost.getId()+ ", title: "+ fbGroupPost.getPageUrl());
                    }
                } else {
                    log.debug("fbGroupPost == null");
                }
            } while (fbGroupPost != null);
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    public synchronized void convertTimeOfComment() {
        try {
            FbComment fbComment = null;
            do {
                fbComment = fbCommentService.getOneForConvertDate(lastIdFbComment);
                if (fbComment != null) {
                    log.info("fbComment: id: {}", fbComment.getId());
                    lastIdFbComment = fbComment.getId();
                    Date date = DateTimeUtils.getDateFromTitle(fbComment.getDescription(), fbComment.getCreatedDate());
                    if (date != null) {
                        fbComment.setCommentDate(date);

                        FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(Long.valueOf(fbComment.getPostId()));
                        Date fbCreatePostAt = fbGroupPost.getFbPostCreatedDate();
                        if (fbCreatePostAt == null) {
                            convertDateForOnePost(fbGroupPost);
                            fbCreatePostAt = fbGroupPost.getFbPostCreatedDate();
                        }
                        if (fbCreatePostAt != null) {
                            Long millis = fbComment.getCommentDate().getTime() - fbCreatePostAt.getTime();
                            Integer distanceMinute = (int) (millis / 60000);
                            fbComment.setVersion(distanceMinute + "");
                        }

                        fbCommentService.update(fbComment);
                    } else {
                        TelegramNotifierUtils.Bot01.sendMessageText("not convert time, fbComment: id: "+ fbComment.getId()+ ", title: "+ fbComment.getDescription());
                    }
                } else {
                    log.debug("fbComment == null");
                }
            } while (fbComment != null);
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    public String convertDateForOnePost(FbGroupPost fbGroupPost) {
        try {
            Date date = null;
            if (fbGroupPost != null) {
                log.debug("fbGroupPost.id {}", fbGroupPost.getId());
                date = DateTimeUtils.getDateFromTitle(fbGroupPost.getPageUrl(), fbGroupPost.getCreatedDate());
                if (date == null) {
                    return "fbGroupPost: id:" + fbGroupPost.getId() + ", title: " + fbGroupPost.getPageUrl();
                } else {
                    fbGroupPost.setFbPostCreatedDate(date);
                    fbGroupPostService.update(fbGroupPost);
                }
            }
        } catch (Throwable t) {
        }

        return "ok";
    }
}
