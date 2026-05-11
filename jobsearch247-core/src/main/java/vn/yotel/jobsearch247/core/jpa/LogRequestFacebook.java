package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "log_request_facebook")
@Data
public class LogRequestFacebook implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "time_request")
    private Date timeRequest;

    @Column(name = "fb_uid_account_scan")
    private String fbUidAccountScan;

    @Column(name = "node_id")
    private String nodeId;

    @Column(name = "action_")
    private Integer action;

    @Column(name = "cache_request_size")
    private Integer cacheRequestSize;

    @Column(name = "config_limit_request")
    private Integer configLimitRequest;

    @Column(name = "rate_used_cache")
    private Integer rateUsedCache;

    @Column(name = "distance_seconds_config", columnDefinition = "float")
    private Long distanceSecondsCfg;

    @Column(name = "distance_seconds_real", columnDefinition = "float")
    private Long distanceSecondReal;

    @Column(columnDefinition = "text")
    private String link;

    @Column(name = "description_", columnDefinition = "text")
    private String description;

    public interface Action {
        Integer LOGIN = 1;
        Integer GO_TO_LINK_SCAN_POST = 2;
        Integer GO_TO_LINK_SCAN_COMMENT = 3;
        Integer FOR_DETECT_CHECKPOINT = 4;
    }
}
