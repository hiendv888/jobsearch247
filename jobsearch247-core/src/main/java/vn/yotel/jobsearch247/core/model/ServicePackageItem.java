package vn.yotel.jobsearch247.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.codehaus.jackson.annotate.JsonIgnore;
import org.codehaus.jackson.annotate.JsonProperty;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServicePackageItem {
    private String code;
    private Integer duration;
    private Integer price;

    @JsonProperty(value="isPriceTotal")
    private boolean isPriceTotal;

    @JsonIgnore
    private String unit;

    @JsonIgnore
    private Integer totalPrice;

    @JsonIgnore
    private Long servicePackageId;

    @JsonIgnore
    private Integer locationId;

    @JsonIgnore
    private String locationName;

    @JsonIgnore
    private Integer saleBasic;
}

