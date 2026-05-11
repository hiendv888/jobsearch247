package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "partner_fb_group_post")
@Data
public class PartnerFbGroupPost implements Serializable {
    public static final String ID_FIELD = "id";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admin_id")
    private Long adminId;

    @Column(name = "partner_id")
    private Long partnerId;

    @Column(name = "fb_group_post_id")
    private Long fbGroupPostId;

    @Column(name = "status")
    private Integer status;

    @Column(name = "created_date")
    private Date createdTime;

    @Column(name = "candidate_job_id")
    private Long candidateJobId;

    @Column(name = "type")
    private Integer type;

    public enum type {
        FROM_FB_GROUP_POST(1), FROM_CANDIDATE_JOB(2);

        private final Integer value;

        type(int value) {
            this.value = value;
        }

        public Integer getValue() {
            return this.value;
        }
    }

    public PartnerFbGroupPost(Long adminId, Long partnerId, Long fbGroupPostId, Integer status, Date createdTime) {
        this.adminId = adminId;
        this.partnerId = partnerId;
        this.fbGroupPostId = fbGroupPostId;
        this.status = status;
        this.createdTime = createdTime;
    }

    public PartnerFbGroupPost() {

    }
}
