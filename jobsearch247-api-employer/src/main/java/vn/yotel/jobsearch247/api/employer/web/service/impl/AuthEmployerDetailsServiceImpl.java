package vn.yotel.jobsearch247.api.employer.web.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.yotel.jobsearch247.api.employer.config.CacheConfig;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;
import vn.yotel.jobsearch247.api.employer.web.repository.AuthEmployerRepo;

import javax.annotation.Resource;
import java.util.Collection;

/**
 *
 */

@Service("authEmployerDetailsService")
public class AuthEmployerDetailsServiceImpl implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(AuthEmployerDetailsServiceImpl.class);

    @Resource
    private AuthEmployerRepo authEmployerRepo;


    @Override
    @Transactional(readOnly = true)
    @Cacheable(CacheConfig.EMPLOYER_USERS)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AuthEmployer user = authEmployerRepo.findByUserName(username);
        if (user == null) {
            throw new UsernameNotFoundException("Oops!");
        }
        @SuppressWarnings("unchecked")
        Collection<SimpleGrantedAuthority> authorities = (Collection<SimpleGrantedAuthority>) user.getAuthorities();
        logger.debug("authorities[{}]", authorities);
        return user;
    }

}
