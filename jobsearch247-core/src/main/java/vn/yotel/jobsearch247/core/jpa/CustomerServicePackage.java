package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;

@Entity
@Table(name = "customer_service_package")
@Data
public class CustomerServicePackage implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_user_id")
    private Long customerUserId;

    @Column(name = "service_package_id")
    private Long servicePackageId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "first_register")
    private Date firstRegister;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "last_register")
    private Date lastRegister;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "expired_time")
    private Date expiredTime;

    @Column(name = "status")
    private Integer status;

    @PrePersist
    public void prePersist() {
        this.status = Status.ACTIVE.value();
    }

    public enum Status {
        ACTIVE(1), INACTIVE(0), BLOCK(-1);
        private Integer value;

        private Status(Integer value) {
            this.value = value;
        }

        public Integer value() {
            return this.value;
        }
    }
}