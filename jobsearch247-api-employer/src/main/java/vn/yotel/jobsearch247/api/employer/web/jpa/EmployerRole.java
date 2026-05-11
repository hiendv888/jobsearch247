package vn.yotel.jobsearch247.api.employer.web.jpa;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = "employer_role")
public class EmployerRole implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    private Long id;
    @Column(
            name = "name"
    )
    private String name;
    @Column(
            name = "display_name"
    )
    private String displayName;
    @Column(
            name = "description"
    )
    private String description;
    @Column(
            name = "status"
    )
    private int status;

    public enum Status {
        ACTIVE(1), INACTIVE(0);
        private Integer value;

        Status(Integer value) {
            this.value = value;
        }

        public Integer value() {
            return this.value;
        }
    }
}
