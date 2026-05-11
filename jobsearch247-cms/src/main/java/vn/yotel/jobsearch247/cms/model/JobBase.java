package vn.yotel.jobsearch247.cms.model;

import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Date;

@Data
public class JobBase implements Serializable {
    private Long id;

    private String name;

    private Timestamp createdTime;

    private String infor;

    private Integer status;

    private String related_tags;

    private Long parentId;

    private String parentName;
}
