package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "job")
@Data
public class Job implements Serializable {
    public static final String ID_FIELD = "id";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_time")
    private Date createdTime;

    @Column ( name = "infor")
    private String infor;

    @Column ( name = "status")
    private Integer status;

    @Column ( name = "related_tags", columnDefinition = "TEXT")
    private String related_tags;

    @Column(nullable=true, name = "parent_id")
    private Long parentId;

    public Job(String name, Date createdTime) {
        this.name = name;
        this.createdTime = createdTime;
    }


    public Job() {
    }
}
