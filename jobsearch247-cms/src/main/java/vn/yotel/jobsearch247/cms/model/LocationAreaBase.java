package vn.yotel.jobsearch247.cms.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class LocationAreaBase implements Serializable {

    private Integer id;

    private String name;

    private String parent;

    private String tags;
}
