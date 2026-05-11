package vn.yotel.jobsearch247.core.jpa;

import jnr.ffi.annotations.In;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "keyword")
@Entity
@Data
public class Keyword implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String keyword;

    @Column(name = "group_")
    private Integer group;

    @Column(name = "compare_type")
    private Integer compareType;

    @Column(name = "filter_type")
    private Integer filterType;

    private Integer status;

    private Integer priority;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    @Column(name = "amount_detect")
    private Long amountDetect;

    @Column(name = "average_detection")
    private Integer averageDetection;

    public interface Group {
        Integer CANDIDATE = 1;
        Integer RECRUIT = 2;
        Integer BLACKLIST = 3;
    }

    public interface CompareType {
        Integer EQUALS = 1;
        Integer CONTAINS = 2;
        Integer REGEX = 3;
    }

    public interface FilterType {
        Integer ACCEPT = 1;
        Integer REJECT = -1;
    }
}
