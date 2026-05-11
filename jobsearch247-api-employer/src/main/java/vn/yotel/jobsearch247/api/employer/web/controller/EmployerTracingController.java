package vn.yotel.jobsearch247.api.employer.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.yotel.jobsearch247.api.employer.web.common.util.IpUtil;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.conextFacade.AuthenticationFacade;
import vn.yotel.jobsearch247.api.employer.web.model.ResponseData;
import vn.yotel.jobsearch247.core.jpa.EmployerTracing;
import vn.yotel.jobsearch247.core.service.EmployerTracingService;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/employer-tracing")
@Slf4j
public class EmployerTracingController {
    @Autowired
    private AuthenticationFacade authenticationFacade;

    @Autowired
    private HttpServletRequest httpServletRequest;

    @Autowired
    private EmployerTracingService employerTracingService;

    @RequestMapping(value = "/call-number", method = RequestMethod.POST)
    public ResponseEntity<ResponseData> callNumber(@RequestParam("phoneNumber") String phoneNumber) {
        try {
            if (authenticationFacade.getName().isPresent()) {
                String userName = authenticationFacade.getName().get();
                EmployerTracing employerTracing = new EmployerTracing();
                employerTracing.setAction(EmployerTracing.TracingType.CALL_NUMBER.name());
                employerTracing.setUserName(userName);
                employerTracing.setData(phoneNumber);
                employerTracing.setIp(IpUtil.getIp(httpServletRequest));
                employerTracingService.create(employerTracing);
                return RestResponseBuilder.buildSuccess(null);
            }
            return RestResponseBuilder.buildValidError("Authentication required!");
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }
}
