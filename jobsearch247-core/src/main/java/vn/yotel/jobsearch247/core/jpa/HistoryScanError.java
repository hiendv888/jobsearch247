package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "history_scan_error")
@Data
public class HistoryScanError implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "link_page", columnDefinition = "text")
    private String linkPage;

    private Integer type;

    @Column(name = "_description", columnDefinition = "text")
    private String description;

    @Column(name = "_status")
    private Integer status;

    public interface Type {
        Integer SCAN_POST_ERROR = 1;
        Integer SCAN_COMMENT_LV1_ERROR = 2;
        Integer SCAN_COMMENT_REPLY = 3;
    }
}
