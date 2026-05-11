package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "salary_range")
@Data
public class SalaryRange implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "from")
    private Integer from;

    @Column(name = "to")
    private Integer to;

    public SalaryRange(Integer from, Integer to) {
        this.from = from;
        this.to = to;
    }

    public SalaryRange() {
    }
}
