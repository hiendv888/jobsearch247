package vn.yotel.jobsearch247.backscan.config;

import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.stereotype.Component;
import vn.yotel.admin.service.SysParamService;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

@Component
public class InitValueBeanFromDb {
    @Resource SysParamService sysParamService;

    ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void initValueBean() {

    }
}
