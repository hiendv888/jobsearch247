package vn.yotel.jobsearch247.core.jpa;


import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Data
@Table(name = "fb_topic")
public class FbTopic implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fb_topic_id")
    private String fbTopicId;

    @Column(name = "topic_name")
    private String fbTopicName;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_date")
    private Date updatedDate;

    @Column(name = "fb_group_id")
    private String fbGroupId;

    @Column(name = "job_type")
    private String jobType;

    private String area;

    @Column(name = "salary_rank")
    private String salaryRank;

    @Column(name = "_status")
    private Integer status;
}
