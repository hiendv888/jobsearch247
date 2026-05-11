package vn.yotel.jobsearch247.core.jpa;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "employer_tracing")
public class EmployerTracing implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "action")
    private String action;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "data")
    private String data;

    @Column(name = "ip")
    private String ip;

    @Column(name = "created_time")
    private Date createdTime;

    @PrePersist
    private void prePersist() {
        createdTime = new Date();
    }

    public enum TracingType {
        CALL_NUMBER
    }
}
