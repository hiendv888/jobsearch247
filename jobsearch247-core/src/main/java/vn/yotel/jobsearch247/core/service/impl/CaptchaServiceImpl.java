package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.Captcha;
import vn.yotel.jobsearch247.core.repository.CaptchaRepo;
import vn.yotel.jobsearch247.core.service.CaptchaService;

import javax.annotation.Resource;

@Service(value = "captchaService")
public class CaptchaServiceImpl extends GenericBoImpl<Captcha, Long> implements CaptchaService {
    @Resource
    private CaptchaRepo captchaRepo;

    @Override
    public CaptchaRepo getDAO() {
        return captchaRepo;
    }
}