package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "fb_comment")
@Data
public class FbComment implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "uid")
    private String uid;

    @Column(name = "display_name", columnDefinition = "text")
    private String displayName;

    @Column(name = "avatar_info", columnDefinition = "text")
    private String avatarInfo;

    @Column(name = "uidlink", columnDefinition = "longtext")
    private String uidLink;

    @Column(name = "fb_group_id")
    private String fbGroupId;

    @Column(name = "post_id")
    private String postId;

    @Column(name = "original_comment_content", columnDefinition="TEXT")
    private String originalCommentContent;

    @Column(name = "comment_content", columnDefinition="TEXT")
    private String commentContent;

    @Column(columnDefinition = "text")
    private String action;

    @Column(columnDefinition = "longtext")
    private String note;

    private String type;

    @Column(name = "created_at")
    private Date createdDate;

    @Column(name = "comment_id")
    private String commentId;

    @Column(name = "reply_comment_id")
    private String replyCommentId;

    @Column(name = "comment_date")
    private Date commentDate;

    @Column(name = "status")
    private Integer status;

    @Column(columnDefinition = "text")
    private String description;

    private String version;

    @Column(name = "fb_candidate_id")
    private Long fbCandidateId;

    public FbComment() {
    }

    public FbComment(String uid, String fbGroupId, String postId, String originalCommentContent, String commentContent, Date createdDate, String commentId, String replyCommentId, Date commentDate) {
        this.uid = uid;
        this.fbGroupId = fbGroupId;
        this.postId = postId;
        this.originalCommentContent = originalCommentContent;
        this.commentContent = commentContent;
        this.createdDate = createdDate;
        this.commentId = commentId;
        this.replyCommentId = replyCommentId;
        this.commentDate = commentDate;
    }
}
