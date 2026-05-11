package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Data
@Entity
@Table(name = "scan_post_history")
public class ScanPostHistory implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fb_group_id")
    private String fbGroupId;

    @Column(name = "fb_group_name")
    private String fbGroupName;

    @Column(name = "fb_account_id_scan")
    private String fbAccountIdScan;

    @Column(name = "started_scan_date")
    private Date startedScanDate;

    @Column(name = "finished_scan_date")
    private Date finishedScanDate;

    @Column(name = "amount_page_scanned")
    private Integer amountPageScanned;

    @Column(name = "amount_post_found")
    private Integer amountPostFound;

    @Column(name = "amount_post_suggest_duplicate")
    private Integer amountPostSuggestDuplicate;

    @Column(name = "amount_new_post")
    private Integer amountNewPost;

    @Column(name = "_status")
    private Integer status;

    public ScanPostHistory() {
    }
    public ScanPostHistory(String fbGroupId, String fbGroupName, String fbAccountIdScan, Date startedScanDate, Date finishedScanDate, Integer amountPageScanned,
                           Integer amountPostFound, Integer amountPostSuggestDuplicate, Integer amountNewPost, Integer status) {
        this.fbGroupId = fbGroupId;
        this.fbGroupName = fbGroupName;
        this.fbAccountIdScan = fbAccountIdScan;
        this.startedScanDate = startedScanDate;
        this.finishedScanDate = finishedScanDate;
        this.amountPageScanned = amountPageScanned;
        this.amountPostFound = amountPostFound;
        this.amountPostSuggestDuplicate = amountPostSuggestDuplicate;
        this.amountNewPost = amountNewPost;
        this.status = status;
    }
}
