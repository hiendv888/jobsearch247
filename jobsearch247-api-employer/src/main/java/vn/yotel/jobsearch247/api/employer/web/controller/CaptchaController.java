package vn.yotel.jobsearch247.api.employer.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import vn.yotel.jobsearch247.api.employer.web.captcha.BasicFile;
import vn.yotel.jobsearch247.api.employer.web.captcha.CaptchaImageBuilder;
import vn.yotel.jobsearch247.api.employer.web.common.util.IpUtil;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.model.ResponseData;
import vn.yotel.jobsearch247.core.jpa.Captcha;
import vn.yotel.jobsearch247.core.service.CaptchaService;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/captcha")
public class CaptchaController {
    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private HttpServletRequest httpServletRequest;

    @Autowired
    CaptchaImageBuilder captchaImageBuilder;

    @Value("${upload.folder.path}")
    private String uploadFolderPath;

    @Value("${upload.folder.captcha.path}")
    private String uploadFolderCaptchaPath;

    @Value("${upload.web.source}")
    private String sourceWeb;

    @Value("${upload.web.captcha.source}")
    private String sourceCaptchaPath;

    private static final SimpleDateFormat df = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss");

    private static final String WEB_PATH_SEPARATOR = "/";

    private static final String IP_SEPARATOR = ":";

    private static final String FILE_NAME_SEPARATOR = "_";

    @RequestMapping(value = "/generate", method = RequestMethod.POST)
    public ResponseEntity<ResponseData> generate() {
        try {
            Map<String, String> responseMap = new HashMap<>();
            BasicFile basicFile = new BasicFile();
            String ip = IpUtil.getIp(httpServletRequest);
            StringBuffer fileNameUnique = new StringBuffer(df.format(new Date()));
            fileNameUnique.append(FILE_NAME_SEPARATOR).append(ip.replaceAll(IP_SEPARATOR, FILE_NAME_SEPARATOR));

            basicFile.setFileNameWithoutExtension(fileNameUnique.toString());
            basicFile.setFolderPath(uploadFolderPath + uploadFolderCaptchaPath);
            String captchaKey = captchaImageBuilder.build(basicFile);
            if (captchaKey == null) {
                return RestResponseBuilder.buildRuntimeError(null);
            }
            StringBuffer srcCaptchaImg = new StringBuffer(sourceWeb);
            String fileName = basicFile.getFileName();
            srcCaptchaImg.append(sourceCaptchaPath).append(WEB_PATH_SEPARATOR).append(fileName);
            Captcha captcha = new Captcha();
            captcha.setImageName(fileName);
            captcha.setValue(captchaKey);
            captcha.setIp(ip);
            captchaService.create(captcha);
            responseMap.put("captchaImgSrc", srcCaptchaImg.toString());
            responseMap.put("captchaImgName", fileName);
            responseMap.put("captchaId", captcha.getId().toString());
            return RestResponseBuilder.buildSuccess(responseMap);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }
}
