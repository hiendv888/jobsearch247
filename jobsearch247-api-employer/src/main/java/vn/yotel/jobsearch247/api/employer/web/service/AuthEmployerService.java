/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package vn.yotel.jobsearch247.api.employer.web.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;
import vn.yotel.jobsearch247.api.employer.web.model.AuthUserModel;

import java.util.List;

/**
 *
 */
public interface AuthEmployerService extends GenericBo<AuthEmployer, Long> {

    AuthEmployer findByUsername(String username);

    Page<AuthEmployer> findUsers(String username, Pageable page);

    List<AuthEmployer> findAllUsers(String username, Byte status);

    Page<AuthUserModel> listUsers(String userName, String email, Pageable pageable);

    List<Long> findRolesByUserId(Long id);

    AuthEmployer findByEmail(String email);

}
