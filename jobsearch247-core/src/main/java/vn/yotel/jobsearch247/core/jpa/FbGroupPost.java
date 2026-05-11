package vn.yotel.jobsearch247.core.jpa;


import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.*;

@Entity
@Table(name = "fb_group_post")
@Data
public class FbGroupPost implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "fb_group_id")
    private String fbGroupId;

    @Column(name = "fb_post_id")
    private Long fbPostId;

    @Column(name = "fb_post_created_date")
    private Date fbPostCreatedDate;

    @Column(name = "post_author_id")
    private String postAuthorId;

    @Column(name = "post_author")
    private String postAuthor;

    @Column(name = "post_author_url", columnDefinition="TEXT")
    private String postAuthorUrl;

    @Transient
    private Long postLastUpdate;

    @Transient
    private Long postTimeStamp;

    @Column(name = "original_post_content", columnDefinition="TEXT")
    private String originalPostContent;

    @Column(name = "post_content", columnDefinition="TEXT")
    private String postContent;

    @Column(name = "content_check", columnDefinition="TEXT")
    private String contentCheck;

    @Column(name = "post_type")
    private Integer postType;

    @Column(name = "post_link", columnDefinition="TEXT")
    private String postLink;

    @Column(name = "fb_account_scan_id")
    private Long fbAccountScanId;

    @Column(name = "page_url", columnDefinition="TEXT")
    private String pageUrl;
    
    @Column(nullable=true, name = "status")
    private Integer status;

    @Column(name = "job_tags", columnDefinition="TEXT")
    private String jobTags;

    @Column(name = "location_tags", columnDefinition="TEXT")
    private String locationTags;
    
    @Column(name = "org_tags", columnDefinition="TEXT")
    private String orgTags;

    @Column(name = "salary_tags", columnDefinition="TEXT")
    private String salaryTags;

    @Column(nullable=true, name = "job_id")
    private Long jobId;

    @Column(nullable=true, name = "location_id")
    private Integer locationId;

    @Column(name = "status_filter_recruiter_candidate")
    private Integer statusFilterRecruiterCandidate;

    @Column(name = "_status_scan_cmt")
    private Integer statusScanCmt;

    @Column(name = "post_content_segment", columnDefinition="TEXT")
    private String postContentSegment;

    @Column (name = "last_time_scan_cmt")
    private Date lastTimeScanCmt;

    @Column(name = "status_system_check_partner")
    private Integer statusSystemCheckPartner;

    @Column(name = "status_division_partner")
    private Integer statusDivisionPartner;

    @Column(name = "status_data_process_of_partner")
    private Integer statusDataProcessOfPartner;

    @Column(name = "amount_cmt")
    private String amountCmt;

    @Transient
    private boolean exist;

    public interface StatusScanCmt {
        Integer NOT_ALLOW = 0;
        Integer ALLOW = 1;
    }

    public interface StatusFilterRecruiterCandidate {
//        Integer
    }

    public static final String ID_FIELD = "id";
    public static final String POST_AUTHOR_FIELD = "postAuthor";
    public static final String POST_AUTHOR_URL_FIELD = "postAuthorUrl";
    public static final String POST_LAST_UPDATE_FIELD = "postLastUpdate";
    public static final String POST_TIME_STAMP_FIELD = "postTimeStamp";
    public static final String POST_TEXT_FIELD = "postText";
    public static final String POST_TYPE_FIELD = "postType";
    public static final String POST_LINK_FIELD = "postLink";
    public static final String IMAGES_FIELD = "images";

    public static final Integer PENDING = 0;			//cho xu ly nlp
    public static final Integer PROCESSED = 1;			//da xu ly thanh cong
    public static final Integer PROCESS_FAIL = 2;		//xu ly exception
    public static final Integer PROCESS_UNKNOWN = 3;	//da xu ly nhung khong mapping duoc voi job, location tagging

    public enum status {
        PENDING(0), PROCESSED(1), PROCESS_FAIL(2), PROCESS_UNKNOWN(3);

        private final Integer value;

        status(int value) {
            this.value = value;
        }

        public Integer getValue() {
            return this.value;
        }
    }

    public enum statusSystemCheckPartner {
        FAIL(0), CORRECT(1), FAIL_LOCATION(2), FAIL_JOB(3);

        private final Integer value;

        statusSystemCheckPartner(Integer value) { this.value = value;}

        public Integer getValue() {return this.value;}
    }

    public enum statusDivisionPartner {
        NOT_DIVISION(0), DIVISION(1);

        private final Integer value;

        statusDivisionPartner(Integer value) { this.value = value;}

        public Integer getValue() {return this.value;}
    }

    public enum statusDataProcessOfPartner {
        CAN_NOT_HANDLE(0), CAN_HANDLE(1), PARTNER_NOT_CHECK(2);
        /*  can_not_handle: không thể xử lý,
            can_handle: có thể xử lý và cộng tác viên đã xử lý rồi
            admin_check_wrong: khi ctv làm xong, admin check xem ctv có làm sai hay không.
         */
        private final Integer value;

        statusDataProcessOfPartner(Integer value) { this.value = value;}

        public Integer getValue() {return this.value;}
    }

    @Override
    public String toString() {
        return  "PostEntity:\n" +
                "              ID = '" + id + "\n" +
                "     POST AUTHOR = '" + postAuthor + "'\n" +
                " POST AUTHOR URL = '" + postAuthorUrl + "'\n" +
//                "  POST TIMESTAMP = '" + postLastUpdate + "'\n" +
//                "POST_LAST_UPDATE = '" + postLastUpdate + "'\n"+
                "       POST TEXT = '" + postContent + "'\n";
//                "       POST TYPE = '" + postType + "'\n";
    }

    public FbGroupPost() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FbGroupPost)) return false;
        FbGroupPost that = (FbGroupPost) o;
        return
                Objects.equals(postAuthor, that.postAuthor) &&
                Objects.equals(postAuthorUrl, that.postAuthorUrl) &&
//                Objects.equals(postLastUpdate, that.postLastUpdate) &&
//                Objects.equals(postTimeStamp, that.postTimeStamp) &&
                Objects.equals(postContent, that.postContent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(postAuthor, postAuthorUrl, postContent);
    }

    public Map textFieldsToHasMap(){
        return new HashMap(){{
            put(POST_AUTHOR_FIELD, postAuthor);
            put(POST_AUTHOR_URL_FIELD, postAuthorUrl);
//            put(POST_LAST_UPDATE_FIELD, postLastUpdate);
//            put(POST_TIME_STAMP_FIELD, postTimeStamp);
            put(POST_TEXT_FIELD, postContent);
//            put(POST_TYPE_FIELD, postType);
            put(POST_LINK_FIELD, postLink);
        }};
    }

    public void setPostTimeStampWithMls(String postTimeStamp) {
//        this.postTimeStamp = Long.valueOf(postTimeStamp + "000");
    }
}
