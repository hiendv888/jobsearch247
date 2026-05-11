package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "candidate_job")
@Data
public class CandidateJob implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_time")
    private Date createdTime;

    @Column(name = "fb_candidate_id")
    private Long fbCandidateId;

    @Column(name = "job_id")
    private Long jobId;

    @Column(name = "salary_range_id")
    private Integer salaryRangeId;

    @Column(name = "salary_from")
    private Integer salaryFrom;

    @Column(name = "salary_to")
    private Integer salaryTo;

    @Column(name = "location_id")
    private Integer locationId;

    @Column(name = "post_id")
    private String postId;        // Lưu post id của fb nếu ứng viên tìm đc từ bài post

    @Column(name = "comment_id")
    private String commentId;     // Lưu comment id của fb nếu ứng viên tìm đc từ comment

    @Column(name = "found_from")
    private Integer foundFrom;      // Ứng viên đc tìm thấy từ bài post hay comment

    @Column(name = "fb_link")
    private String fbLink;

    @Column(name = "status_view")
    private Integer statusView;


    @Column(name = "hot_candidate")
    private Integer hotCandidate;

    public CandidateJob() {
    }

    public interface FoundFrom {
        Integer FOUND_FROM_POST = 1;
        Integer FOUND_FROM_COMMENT = 2;
    }

    public enum statusView {
        INACTIVE(0),ACTIVE(1);

        private final Integer value;

        statusView(Integer value) { this.value = value;}

        public Integer getValue() {return this.value;}
    }
}
