package vn.yotel.jobsearch247.cms.model.data_form;

import lombok.Data;

@Data
public class ConfigScanModel {
    private String group;
    private Integer limit_request_one_hour;
    private Integer min_seconds_between_requests;
    private Integer millis_interval_sleeps_to_next_request;
}
