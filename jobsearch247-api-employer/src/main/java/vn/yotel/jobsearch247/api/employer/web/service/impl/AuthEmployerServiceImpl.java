/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package vn.yotel.jobsearch247.api.employer.web.service.impl;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.api.employer.config.CacheConfig;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;
import vn.yotel.jobsearch247.api.employer.web.jpa.EmployerRole;
import vn.yotel.jobsearch247.api.employer.web.model.AuthUserModel;
import vn.yotel.jobsearch247.api.employer.web.repository.AuthEmployerRepo;
import vn.yotel.jobsearch247.api.employer.web.service.AuthEmployerService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 */
@Service(value = "authEmployerService")
@Transactional
public class AuthEmployerServiceImpl extends GenericBoImpl<AuthEmployer, Long> implements AuthEmployerService {

    @Resource
    private AuthEmployerRepo authEmployerRepo;

    public AuthEmployerServiceImpl() {
    }

    @SuppressWarnings("unchecked")
    @Override
    public AuthEmployerRepo getDAO() {
        return this.authEmployerRepo;
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYER_USERS)
    public AuthEmployer findByUsername(String username) {
        AuthEmployer user = this.authEmployerRepo.findByUserName(username);
        return user;
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYER_USERS)
    public AuthEmployer findByEmail(String email) {
        AuthEmployer user = this.authEmployerRepo.findByEmail(email);
        return user;
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYER_USERS)
    public Page<AuthEmployer> findUsers(String username, Pageable page) {
        return this.authEmployerRepo.findUsers(username, page);
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYER_USERS)
    public List<AuthEmployer> findAllUsers(String username, Byte status) {
        return this.authEmployerRepo.findAllUsers(username, status);
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYER_USERS)
    public Page<AuthUserModel> listUsers(String userName, String email, Pageable pageable) {
        Page<Object[]> pageObjects = authEmployerRepo.listUsers(userName, email, pageable);
        List<AuthUserModel> listResponse = new ArrayList<>();
        for (Object[] eachObj : pageObjects) {
            Long id = (Long) eachObj[0];
            String user_name = (String) eachObj[1];
            String fullName = (String) eachObj[2];
            String e_mail = (String) eachObj[3];
            Byte status = (Byte) eachObj[4];
            Date createdDate = (Date) eachObj[5];
            AuthUserModel eachAuthEmployer = new AuthUserModel(id, user_name, fullName, e_mail, status, createdDate);
            listResponse.add(eachAuthEmployer);
        }
        PageImpl<AuthUserModel> pageResponse = new PageImpl<>(listResponse, pageable, pageObjects.getTotalElements());
        return pageResponse;
    }

    //Add cachable
    @Override
    @Cacheable(value = CacheConfig.EMPLOYER_USERS)
    public AuthEmployer findOne(Long id) {
        return this.getDAO().findOne(id);
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYER_USERS)
    public List<AuthEmployer> findAll() {
        return this.getDAO().findAll();
    }

    @Override
    @CacheEvict(value = CacheConfig.EMPLOYER_USERS, allEntries = true)
    public void create(AuthEmployer record) {
        this.getDAO().save(record);
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYER_USERS)
    public AuthEmployer read(Long id) {
        return this.getDAO().getOne(id);
    }

    @Override
    @CacheEvict(value = CacheConfig.EMPLOYER_USERS, allEntries = true)
    public void update(AuthEmployer record) {
        this.getDAO().save(record);
    }

    @Override
    @CacheEvict(value = CacheConfig.EMPLOYER_USERS, allEntries = true)
    public void delete(AuthEmployer record) {
        this.getDAO().delete(record);
    }

    @Override
    @CacheEvict(value = CacheConfig.EMPLOYER_USERS, allEntries = true)
    public void deleteById(Long entityId) {
        this.getDAO().delete(entityId);
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYER_USERS)
    public List<Long> findRolesByUserId(Long userId) {
        AuthEmployer user = authEmployerRepo.findOne(userId);
        List<EmployerRole> userRoles = user.getAuthEmployerRoles();
        List<Long> userRoleids = new ArrayList<>();
        for (EmployerRole userRole : userRoles) {
            userRoleids.add(userRole.getId());
        }
        return userRoleids;
    }
}
