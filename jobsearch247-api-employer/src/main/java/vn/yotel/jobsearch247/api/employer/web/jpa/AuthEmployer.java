package vn.yotel.jobsearch247.api.employer.web.jpa;


import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import javax.persistence.*;
import java.util.*;

@Getter
@Setter
@Entity
@Table(name = "auth_employer")
@NamedQuery(name = "AuthEmployer.findAll", query = "SELECT u FROM AuthEmployer u")
public class AuthEmployer implements UserDetails {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_date")
    private Date createdDate;

    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "full_name")
    private String fullName;

    private String gender;

    @Column(name = "is_verified")
    private byte isVerified;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "middle_name")
    private String middleName;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "modified_date")
    private Date modifiedDate;

    private String password;

    private String salt;

    private byte status;

    @Column(name = "user_name")
    private String userName;

    @ManyToMany
    @JoinTable(
            name = "auth_employer_role",
            joinColumns = {@JoinColumn(name = "user_id", referencedColumnName = "id")},
            inverseJoinColumns = {@JoinColumn(name = "role_id", referencedColumnName = "id")})
    private List<EmployerRole> authEmployerRoles = new ArrayList<EmployerRole>();

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<EmployerRole> roles = this.getAuthEmployerRoles();
        if (roles == null) {
            return Collections.emptyList();
        }
        List<GrantedAuthority> grantedAuths = new ArrayList<GrantedAuthority>();
        for (EmployerRole role : roles) {
            grantedAuths.add(new SimpleGrantedAuthority(role.getName()));
        }
        return grantedAuths;
    }

    @Override
    public String getUsername() {
        return this.userName;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}