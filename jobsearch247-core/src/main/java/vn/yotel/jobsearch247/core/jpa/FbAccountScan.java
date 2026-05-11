package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "fb_account_scan")
@Data
public class FbAccountScan implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fb_account_id")
    private Long fbAccountId;

    @Column(name = "fb_account_name")
    private String fbAccountName;

    @Column(name = "fb_user_name")
    private String fbUserName;

    @Column(name = "fb_password")
    private String fbPassword;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "updated_at")
    private Date updatedAt;

    @Column(name = "last_active")
    private Date lastActive;

    @Column(name = "last_checkpoint")
    private Date lastCheckpoint;

    @Column(name = "_type")
    private Integer type;

    @Column(name = "_status")
    private Integer status;

    @Column(name = "group_")
    private String group;

    @Column(name = "node_id")
    private String nodeId;

    private String key2FA;

    @Column(columnDefinition = "text")
    private String cookies;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "time_feed_next")
    private Date timeFeedNext;

    @Column(name = "browser_profile_name")
    private String browserProfileName;

    @Transient
    private String currentRequest;

    @Transient
    private String otherInfo;



    public static enum Status {
        ACTIVE(1), INACTIVE(0), CHECKPOINT(2), BAN(3);

        private final Integer value;

        private Status(Integer value) {
            this.value = value;
        }

        public Integer value() {
            return this.value;
        }
    }

    public interface Type {
        Integer SCAN_POSTS_AND_CMT = 1;
        Integer SCAN_INFO = 2;
    }
}
