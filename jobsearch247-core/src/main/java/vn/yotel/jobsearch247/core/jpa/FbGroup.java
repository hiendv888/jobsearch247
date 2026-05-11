package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Entity
@Table (name = "fb_group")
@Data
public class FbGroup implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "fb_group_id")
    private String fbGroupId;

    @Column (name = "fb_group_name")
    private String fbGroupName;

    @Column (name = "created_date")
    private Date createdDate;

    @Column (name = "fb_about_info")
    private Integer amountPostDaily;

    @Column (name = "fb_account_id")
    private Long fbAccountId;

    @Column (name = "list_fb_account_id_scan", columnDefinition = "text")
    private String listFbAccountIdScan;

    @Column (name = "fb_account_username")
    private String fbAccountUsername;

    @Column (name = "job_type")
    private String jobType;

    @Column (name = "area")
    private String area;

    @Column (name = "_type")
    private Integer type;

    @Column (name = "_status")
    private Integer status;

    @Column (name = "state_san_posts")
    private Integer stateScanPosts;

    @Column (name = "state_scan_comments")
    private Integer stateScanComments;

    @Column (name = "last_time_scan_posts")
    private Date lastTimeScanPosts;

    @Transient
    public boolean isRunningScanPosts = false;

    @Transient
    public boolean isRunningScanComments = false;

    @Transient
    public String urlGroup;

    public void addFbAccountScanIdScan(String fbAccountScanId) {
        List<String> list = this.getListFbAccountIdScan();
        list.add(fbAccountScanId);

        String strList = "";
        boolean isFirst = true;
        for (String eachFbAccountId : list) {
            if (!isFirst) {
                strList += ",";
            } else {
                isFirst = false;
            }

            strList += eachFbAccountId;
        }

        this.listFbAccountIdScan = strList;
    }

    public void removeFbAccountScanIdScan(String fbAccountScanId) {
        List<String> list = this.getListFbAccountIdScan();
        list.remove(fbAccountScanId);

        String strList = "";
        boolean isFirst = true;
        for (String eachFbAccountId : list) {
            if (!isFirst) {
                strList += ",";
            } else {
                isFirst = false;
            }

            strList += eachFbAccountId;
        }

        this.listFbAccountIdScan = strList;
    }

    public List<String> getListFbAccountIdScan () {
        List<String> listAccountId = new ArrayList<>();
        try {
            String strList = this.listFbAccountIdScan;
            String[] strListSplit = strList.split(",");
            listAccountId = Arrays.asList(strListSplit);
        } catch (Throwable t){}
        return listAccountId;
    }

    public String getStrListFbAccountIdScan () {
        return listFbAccountIdScan;
    }

    public enum Type {
        PRIVATE_GROUP(0), PUBLIC_GROUP(1);

        private final int value;
        Type(int value) {
            this.value = value;
        }
        public int value() {
            return this.value;
        }
    }
}
