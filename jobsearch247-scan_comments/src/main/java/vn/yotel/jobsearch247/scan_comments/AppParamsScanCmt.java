package vn.yotel.jobsearch247.scan_comments;

import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.json.JSONObject;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.CharacterSpecial;
import vn.yotel.jobsearch247.core.service.CharacterSpecialService;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;

@Slf4j
@Component(value = "appParamsScanCmt")
public class AppParamsScanCmt {

    public List<CharacterSpecial> characterSpecialList = new ArrayList<>();
    public List<String> charactersInvalid = new ArrayList<>();
    public List<String> figureCharacters = new ArrayList<>();
    public List<String> charsPendingList = new ArrayList<>();
    public List<String> listKeywordBlacklist = new ArrayList<>();
    public List<String> listKeywordRecruit = new ArrayList<>();
    public Map<String /* fbAccountId */, Object> mapAcc_GroupCfgScan = new HashMap<>();
    public Map<String /* group cfg */, Object> mapGroup_ConfigScan = new HashMap<>();
    @Resource public String nodeId;

    @Resource private CharacterSpecialService characterSpecialService;
    @Resource private SysParamService sysParamService;
    private ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    private void initParam() {
        loadAppParamsScanCmt();
    }

    @Scheduled (cron = "0/60 * * * * ?")
    private void runEach60s() {
        loadAppParamsScanCmt();
    }

//    @Scheduled (cron = "0 * * * * ?")
    private void runHeadMinutes() {
    }

    private void loadAppParamsScanCmt() {
        loadCharacterSpecialList();
        loadCharInvalid();
        loadFigureCharacters();
        loadCharPendingList();
        loadListKeywordBlacklist();
        loadListKeywordRecruit();
        loadMapGroup_ConfigScan();
        log.debug(mapGroup_ConfigScan.toString());
    }

    private void loadCharacterSpecialList() {
        List<CharacterSpecial> listActive = characterSpecialService.getAllTypeWordActive();
        // Sắp xếp ưu tiên
        Collections.sort(listActive, (s1, s2) -> {
            return s2.getPriority() - s1.getPriority();
        });
        characterSpecialList = listActive;
    }
    private void loadCharInvalid() {
        String cStandardListUpperCase = "QWẾỀỂỄỆÊÉÈẺẼẸERTÝỲỶỸỴYỨỪỬỮỰƯÚÙỦŨỤUÍÌỈĨỊIỐỒỔỖỘÔỚỜỞỠỢƠÓÒỎÕỌOPẤẦẨẪẬÂẮẰẲẴẶĂÁÀẢÃẠASDĐFGHJKLZXCVBNM";
        String cStandardListLowerCase = cStandardListUpperCase.toLowerCase();
        String str = cStandardListLowerCase+cStandardListUpperCase+" :()-{}[],;0123456789.?!@#$%^&*=+_~<>\\/\n";
        List<String> list = new ArrayList<>();
        for (int i=0; i<str.length(); i++) {
            list.add(str.charAt(i)+"");
        }
        String strCharactersInvalid = sysParamService.getAsString("_CHARACTERS_INVALID_", "");
        String[] arrBySplit = strCharactersInvalid.split("\\s");
        list.addAll(Arrays.asList(arrBySplit));
        charactersInvalid = list;
    }

    private void loadFigureCharacters() {
        List<String> list = new ArrayList<>();
        String strFigureCharacters = sysParamService.getAsString("_FIGURE_CHARACTERS_", "");
        String[] arrBySplit = strFigureCharacters.split("\\s");
        list.addAll(Arrays.asList(arrBySplit));

        List<CharacterSpecial> listFigureCharacterActive = characterSpecialService.getAllTypeFigureActive();
        for (CharacterSpecial cs : listFigureCharacterActive) {
            list.add(cs.getStrSpecial());
        }
        figureCharacters = list;
    }

    private void loadCharPendingList() {
        List<CharacterSpecial> allPending = characterSpecialService.getAllPending();
        List<String> strSpecialPendingList = new ArrayList<>();
        for (CharacterSpecial cs : allPending) {
            strSpecialPendingList.add(cs.getStrSpecial());
        }
        charsPendingList = strSpecialPendingList;
//        log.debug("charsPendingList {}", charsPendingList);
    }

    private void loadListKeywordBlacklist() {
        try {
            String strJsonListKeyword = sysParamService.getAsString(Constants.KeySysParam.LIST_KEYWORD_BLACKLIST, "[]");
            List<String> listKeyword = objectMapper.readValue(strJsonListKeyword, List.class);
            listKeywordBlacklist = listKeyword;
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    void loadListKeywordRecruit() {
        try {
            String strJsonListKeyword = sysParamService.getAsString(Constants.KeySysParam.LIST_KEYWORD_RECRUIT, "[]");
            List<String> listKeyword = objectMapper.readValue(strJsonListKeyword, List.class);
            listKeywordRecruit = listKeyword;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void loadMapGroup_ConfigScan(){
        loadMapGroup_ConfigScanOneGroup("6");
        loadMapGroup_ConfigScanOneGroup("5");
        loadMapGroup_ConfigScanOneGroup("4");
        loadMapGroup_ConfigScanOneGroup("3");
        loadMapGroup_ConfigScanOneGroup("2");
        loadMapGroup_ConfigScanOneGroup("1");
    }

    void loadMapGroup_ConfigScanOneGroup(String group) {
        try {
            String strJsonConfig = sysParamService.getAsString("_CONFIG_SCAN_GROUP_"+ group +"_", "{}");
            JSONObject jsonObjectDb = new JSONObject(strJsonConfig);
            if (jsonObjectDb != null) {
                mapGroup_ConfigScan.put("_CONFIG_SCAN_GROUP_" + group + "_", jsonObjectDb);
            }
//            JSONObject jsonObjectCache = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ group +"_");
//            jsonObjectCache.put("limit_request_one_hour", jsonObjectDb.get("limit_request_one_hour"));
//            jsonObjectCache.put("min_seconds_between_requests", jsonObjectDb.get("min_seconds_between_requests"));
//            jsonObjectCache.put("millis_interval_sleeps_to_next_request", jsonObjectDb.get("millis_interval_sleeps_to_next_request"));
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }
}
