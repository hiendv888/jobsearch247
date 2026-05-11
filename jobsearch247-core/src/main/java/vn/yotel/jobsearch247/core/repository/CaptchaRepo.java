package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.Captcha;

@Repository(value = "captchaRepo")
public interface CaptchaRepo extends JpaRepository<Captcha, Long> {

}
