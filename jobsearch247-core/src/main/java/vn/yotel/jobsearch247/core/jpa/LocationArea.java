package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "location_area")
@Data
public class LocationArea implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "parent_id")
    private Integer parentId;

    @Column(name = "administrative_level")
    private Integer administrativeLevel;

    @Column(name = "potential_level")
    private Integer potentialLevel;

    @Column(name = "location_tags", columnDefinition = "TEXT")
    private String locationTags;


    public LocationArea(String name, Integer parentId) {
        this.name = name;
        this.parentId = parentId;
    }

    public LocationArea() {
    }

    public enum AdministrativeLevel {
        PROVINCE(0), DISTRICT(1);

        private final Integer value;

        AdministrativeLevel(Integer value) {
            this.value = value;
        }

        public Integer value() {
            return this.value;
        }
    }

    public enum PotentialLevel {
        FIRST(-1, true), SECOND(0, true), THIRD(1, true), FOURTH(2, false);
        private final Integer id;

        private final Boolean isShowAble;

        PotentialLevel(Integer id, Boolean isShowAble) {
            this.id = id;
            this.isShowAble = isShowAble;
        }

        public Integer id() {
            return this.id;
        }

        public Boolean isShowAble() {
            return this.isShowAble;
        }
    }
}
