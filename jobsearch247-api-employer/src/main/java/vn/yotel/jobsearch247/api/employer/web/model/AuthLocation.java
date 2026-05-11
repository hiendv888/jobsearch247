package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Data;
import vn.yotel.jobsearch247.core.model.BaseChoice;

import java.util.ArrayList;
import java.util.List;

@Data
public class AuthLocation {
    private TypeMulti typeMulti;
    private List<BaseChoice> locationChoiceList = new ArrayList<>();

    public enum TypeMulti {
        ALL(1), NOT_ALL(0);
        private Integer value;

        TypeMulti(Integer value) {
            this.value = value;
        }

        public Integer value() {
            return this.value;
        }
    }
}
