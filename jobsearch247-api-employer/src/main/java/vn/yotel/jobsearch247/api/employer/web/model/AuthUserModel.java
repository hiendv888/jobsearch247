package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class AuthUserModel implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 1L;
    private Long id;
    private Date createdDate;
    private String firstName;
    private String middleName;
    private String lastName;
    private String fullName;
    private String gender;
    private byte status;
    private byte isVerified;
    private String userName;
    private String password;
    private String verifyPassword;
    private String email;
    private List<Long> roles;

    public AuthUserModel(Long id, String userName, String fullName, String email, byte status, Date createdDate) {
        super();
        this.id = id;
        this.createdDate = createdDate;
        this.fullName = fullName;
        this.status = status;
        this.userName = userName;
        this.email = email;
    }

    public AuthUserModel() {
        super();
    }

}
