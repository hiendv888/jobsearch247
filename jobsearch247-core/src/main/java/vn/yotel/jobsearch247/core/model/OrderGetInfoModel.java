package vn.yotel.jobsearch247.core.model;

import lombok.Data;

@Data
public class OrderGetInfoModel {
    private Object object;
    private Integer type;

    public OrderGetInfoModel() {
    }

    public OrderGetInfoModel(Object object, Integer type) {
        this.object = object;
        this.type = type;
    }
}
