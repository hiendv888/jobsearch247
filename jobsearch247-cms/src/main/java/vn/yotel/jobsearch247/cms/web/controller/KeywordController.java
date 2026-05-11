package vn.yotel.jobsearch247.cms.web.controller;

import com.google.gson.Gson;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.ITopic;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.service.CommunicateModuleService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Controller
@Slf4j
@RequestMapping(value = "/keyword")
public class KeywordController {
    @Resource SysParamService sysParamService;
    @Resource CommunicateModuleService communicateModuleService;

    Gson gson = new Gson();
    ObjectMapper objectMapper = new ObjectMapper();

    @SneakyThrows
    @RequestMapping(value = "/keyword_recruit.html")
    public String showKeywordRecruit(Model model) {
        String strJsonListKeyword = sysParamService.getAsString(Constants.KeySysParam.LIST_KEYWORD_RECRUIT, "[]");
        List<String> listKeyword = objectMapper.readValue(strJsonListKeyword, List.class);
        model.addAttribute("listKeyword", listKeyword);
        return "/keyword/keyword_recruit";
    }

    @SneakyThrows
    @RequestMapping(value = "/list_keyword_recruit.json", method = {RequestMethod.POST, RequestMethod.GET}, produces = "application/json")
    @ResponseBody
    public List<String> getListKeywordRecruit() {
        String strJsonListKeyword = sysParamService.getAsString(Constants.KeySysParam.LIST_KEYWORD_RECRUIT, "[]");
        List<String> listKeyword = objectMapper.readValue(strJsonListKeyword, List.class);
        return listKeyword;
    }

    @RequestMapping(value = "/update_list_keyword_recruit.api", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public String updateListKeywordRecruit(@RequestParam("listKeywordRecruit") String strListKeyword) {
        List<String> listKeyword = new ArrayList<>();
        String[] arrKeyword = strListKeyword.split(",");
        for (String eachKeyword : arrKeyword) {
            eachKeyword = eachKeyword.trim();
            listKeyword.add(eachKeyword);
        }
        String jsonString = gson.toJson(listKeyword);
        sysParamService.createOrUpdate("_LIST_KEYWORD_RECRUIT_", jsonString);

        communicateModuleService.forceScanPostModuleReloadKeywordsRecruit();
        return "Success";
    }

    @SneakyThrows
    @RequestMapping(value = "/keyword_blacklist.html")
    public String showKeywordBlacklist(Model model) {
        String strJsonListKeyword = sysParamService.getAsString(Constants.KeySysParam.LIST_KEYWORD_BLACKLIST, "[]");
        List<String> listKeyword = objectMapper.readValue(strJsonListKeyword, List.class);
        model.addAttribute("listKeyword", listKeyword);
        return "/keyword/keyword_blacklist";
    }

    @SneakyThrows
    @RequestMapping(value = "/list_keyword_blacklist.json", method = {RequestMethod.POST, RequestMethod.GET}, produces = "application/json")
    @ResponseBody
    public List<String> getListKeywordBlacklist() {
        String strJsonListKeyword = sysParamService.getAsString(Constants.KeySysParam.LIST_KEYWORD_BLACKLIST, "[]");
        List<String> listKeyword = objectMapper.readValue(strJsonListKeyword, List.class);
        return listKeyword;
    }

    @RequestMapping(value = "/update_list_keyword_blacklist.api", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public String updateListKeywordBlacklist(@RequestParam("listKeywordBlacklist") String strListKeyword) {
        List<String> listKeyword = new ArrayList<>();
        String[] arrKeyword = strListKeyword.split(",");
        for (String eachKeyword : arrKeyword) {
            eachKeyword = eachKeyword.trim();
            listKeyword.add(eachKeyword);
        }
        String jsonString = gson.toJson(listKeyword);
        sysParamService.createOrUpdate("_LIST_KEYWORD_BLACKLIST_", jsonString);

//        communicateModuleService.forceScanPostModuleReloadKeywordsBlacklist();
        return "Success";
    }
}
