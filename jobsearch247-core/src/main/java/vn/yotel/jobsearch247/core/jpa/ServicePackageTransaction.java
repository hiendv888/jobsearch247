package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "service_package_transaction")
@Data
public class ServicePackageTransaction implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "require_code")
    private String requireCode;

    // delete
    @Column(name = "service_package_id")
    private Long servicePackageId;

    @Column(name = "service_package_code")
    private String servicePackageCode;

    @Column(name = "duration_hours")
    private Integer durationHours;

    // delete
    @Column(name = "service_package_cost")
    private Integer servicePackageCost;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "location_name")
    private String locationName;

    @Column(name = "type")
    private String type;

    @Column(name = "user_created")
    private String userCreated;

    @Column(name = "created_time")
    private Date createdTime;

    public enum Type {
        REAL("REAL", null), TRY("TRY", 0), PAY_WAITING("PAY_WAITING", 0);
        private String value;
        private Integer cost;

        Type(String value, Integer cost) {
            this.value = value;
            this.cost = cost;
        }

        public String value() {
            return this.value;
        }

        public Integer cost() {
            return this.cost;
        }
    }

    @PrePersist
    public void prePersist() {
        this.createdTime = new Date();
    }
}
