package vn.yotel.jobsearch247.api.employer.web.jpa;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = "auth_employer_role")
@IdClass(AuthEmployerRole.AuthEmployerRolePK.class)
public class AuthEmployerRole implements Serializable {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @Id
    @Column(name = "role_id")
    private Long roleId;

    public static class AuthEmployerRolePK implements Serializable {
        protected Integer userId;
        protected Integer roleId;

        public AuthEmployerRolePK() {
        }

        public AuthEmployerRolePK(Integer userId, Integer roleId) {
            this.userId = userId;
            this.roleId = roleId;
        }

        @Override
        public int hashCode() {
            return super.hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            return super.equals(obj);
        }
    }
}
