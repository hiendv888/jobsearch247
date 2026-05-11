package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "customer_candidate_job_saved")
@Entity
@Data
public class CustomerCandidateJobSaved implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_user_id")
    private Long customerUserId;

    @Column(name = "candidate_job_id")
    private Long candidateJobId;

    @Column(name = "created_time")
    private Date createdTime;

    @PrePersist
    private void prePersist() {
        this.createdTime = new Date();
    }
}
