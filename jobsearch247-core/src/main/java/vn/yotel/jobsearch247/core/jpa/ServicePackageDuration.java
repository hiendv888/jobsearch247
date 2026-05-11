package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "service_package_duration")
@Data
public class ServicePackageDuration implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "number")
    private Integer number;

    @Column(name = "hours")
    private Integer hours;

    @Column(name = "type")
    private String type;

    @Column(name = "status")
    private Integer status;

    public enum Status {
        INACTIVE(0), ACTIVE(1);
        private Integer status;

        Status(Integer status) {
            this.status = status;
        }

        public Integer status() {
            return this.status;
        }
    }
}
