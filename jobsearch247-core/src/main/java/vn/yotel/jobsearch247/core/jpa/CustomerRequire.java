package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "customer_require")
@Data
public class CustomerRequire implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_user_id")
    private Long customerUserId;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "require_code")
    private String requireCode;

    @Column(name = "require_type")
    private String requireType;

    @Column(name = "require_data")
    private String requireData;

    @Column(name = "result_code")
    private Integer resultCode;

    @Column(name = "result_info")
    private String resultInfo;

    @Column(name = "handler_user")
    private String handlerUser;

    @Column(name = "ip")
    private String ip;

    @Column(name = "status")
    private Integer status;

    @Column(name = "creator_type")
    private Integer creatorType;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_time")
    private Date createdTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "finished_time")
    private Date finishedTime;

    public enum RequireType {
        REGISTER("REGISTER"), SUPPORT("SUPPORT");
        private String value;

        RequireType(String value) {
            this.value = value;
        }

        public String value() {
            return this.value;
        }
    }

    public enum Status {
        PENDING(0), PROCESSING(1), FINISHED(2), PAY_WAITING(3);
        private Integer value;

        Status(Integer value) {
            this.value = value;
        }

        public Integer value() {
            return this.value;
        }
    }

    public enum ResultCode {
        SUCCESS(1), ERROR_SYSTEM(-1), ERROR_CUSTOMER(0);
        private Integer value;

        ResultCode(Integer value) {
            this.value = value;
        }

        public Integer value() {
            return this.value;
        }
    }

    public enum CreatorType {
        CUSTOMER(0), SYSTEM_ADMIN(1);
        private Integer value;

        CreatorType(Integer value) {
            this.value = value;
        }

        public Integer value() {
            return this.value;
        }
    }

    @PrePersist
    private void prePersist() {
        this.createdTime = new Date();
        this.status = Status.PENDING.value();
    }
}
