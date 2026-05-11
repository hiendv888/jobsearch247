package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "character_special")
@Data
public class CharacterSpecial implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "str_special")
    private String strSpecial;

    @Column(name = "str_standard")
    private String strStandard;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    private Integer status;

    private Integer priority;

    private String type;

    @Column(name = "found_from")
    private String foundFrom;

    @Column(name = "id_content")
    private Long idContent;

    public interface Type {
        String WORD = "1";
        String FIGURE = "2";
    }

    public interface FoundFrom {
        String POST = "POST";
        String CMT_LV1 = "CMT_LV1";
        String CMT_REPLY = "CMT_REPLY";
    }
}
