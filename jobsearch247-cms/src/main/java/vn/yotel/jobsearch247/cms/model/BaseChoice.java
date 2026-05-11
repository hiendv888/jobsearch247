package vn.yotel.jobsearch247.cms.model;

import lombok.Data;
import org.springframework.util.CollectionUtils;
import java.util.ArrayList;
import java.util.List;

@Data
public class BaseChoice {
    private String label;
    private String value;

    public static List<BaseChoice> buildList(List<Object[]> source) {
        List<BaseChoice> baseChoices = new ArrayList<>();
        if (CollectionUtils.isEmpty(source)) {
            return baseChoices;
        }

        for (Object[] objects : source) {
            BaseChoice baseChoice = new BaseChoice();
            baseChoice.setValue(String.valueOf(objects[0]));
            baseChoice.setLabel(String.valueOf(objects[1]));
            baseChoices.add(baseChoice);
        }
        return baseChoices;
    }

    public static List<BaseChoice> buildList(List source, BaseChoiceMapper mapper) {
        List<BaseChoice> baseChoices = new ArrayList<>();
        if (CollectionUtils.isEmpty(source)) {
            return baseChoices;
        }

        for (Object object : source) {
            BaseChoice baseChoice = new BaseChoice();
            mapper.map(object, baseChoice);
            baseChoices.add(baseChoice);
        }
        return baseChoices;
    }

    public interface BaseChoiceMapper {
        public void map(Object source, BaseChoice baseChoice);
    }
}
