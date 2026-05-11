package vn.yotel.jobsearch247.core.repository;

import com.google.common.base.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.model.ui.PostUiRepresentation;

import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DaoUtils {
    static Logger logger = LoggerFactory.getLogger(DaoUtils.class);

    public static FbGroupPost doMapPostUiRepresentationTexDataToDto(PostUiRepresentation uiEntity, Long fbAccountScanId){
//        logger.info("                      ---------------------------------------------------------------------------");
//        logger.info("                      Start doMapPostUiRepresentationTexDataToDto(...)");
        FbGroupPost dto = new FbGroupPost();
//        logger.info("                           dto.setPostAuthor(uiEntity.fetchPostAuthor())");
        dto.setPostAuthor(uiEntity.fetchPostAuthor());
//        logger.info("                           dto.setPostTimeStampWithMls(uiEntity.fetchPostTimestamp()");
        dto.setPostTimeStampWithMls(uiEntity.fetchPostTimestamp());
        try {
            logger.info("                           dto.getPostTimeStamp(): " + dto.getPostTimeStamp());
            dto.setFbPostCreatedDate(new Date(dto.getPostTimeStamp()));
        } catch (Exception e) {}
//        logger.info("                           dto.setPostAuthorUrl(uiEntity.fetchPostAuthorProfileLink())");
        dto.setPostAuthorUrl(uiEntity.fetchPostAuthorProfileLink());
//        logger.info("                           dto.setPostLink(uiEntity.fetchPostLink())");
        dto.setPostLink(uiEntity.fetchPostLink());
//        logger.info("                           dto.setCreatedDate(new Date())");
        dto.setCreatedDate(new Date());

        dto.setFbGroupId(null);
        dto.setFbPostId(null);

//        logger.info("                           Matcher");
        Pattern pattern = Pattern.compile("https://www.facebook.com/groups/(.{1,})/permalink/([0-9]{1,})/");
        Matcher matcher = pattern.matcher(dto.getPostLink());
        if (matcher.find()) {
            dto.setFbGroupId(matcher.group(1));
            dto.setFbPostId(Long.valueOf(matcher.group(2)));
        }

                logger.info("                           dto.setPostText(...) for fbPostId = " + dto.getFbPostId());
        dto.setPostContent(uiEntity.fetchPostMessageWithNoDuplicationAndFilter());
        dto.setFbAccountScanId(fbAccountScanId);
        return dto;
    }

    public FbGroupPost genGroupIdAnPostId(FbGroupPost fbGroupPost) {
        if (Strings.isNullOrEmpty(fbGroupPost.getPostLink())) return fbGroupPost;

        Pattern pattern = Pattern.compile("https://www.facebook.com/groups/(.{1,})/permalink/([0-9]{1,})/");
        Matcher matcher = pattern.matcher(fbGroupPost.getPostLink());
        if (matcher.find()) {
            fbGroupPost.setFbGroupId(matcher.group(1));
            fbGroupPost.setFbPostId(Long.valueOf(matcher.group(2)));
        }
        return fbGroupPost;
    }

    private static void setPostType(FbGroupPost dto) {
        String text = dto.getPostContent();
//        if(contains(text, "грн")) {
//            dto.setPostType("offer");
//        } else {
//            if (contains(text, "відгук") || contains(text, "спасибі") ||
//                    contains(text,"дяку") &&
//                            (!contains(text,"всім дяку") && !contains(text,"дякую всім")
//                                    && !contains(text,"дякую люди"))) {
//                dto.setPostType("review");
//            } else {
//                dto.setPostType("request");
//            }
//        }
    }

    private static boolean contains(String src, String segment) {
        if(src.toLowerCase().contains(segment.toLowerCase())) {
            return true;
        } else {
            return false;
        }

    }
}
