package vn.yotel.jobsearch247.cms;

import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.CharacterSpecial;
import vn.yotel.jobsearch247.core.service.CharacterSpecialService;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component(value = "appParamsScanCms")
public class AppParamsCms {

    public List<CharacterSpecial> characterSpecialList = new ArrayList<>();
    public List<String> charactersInvalid = new ArrayList<>();
    public List<String> figureCharacters = new ArrayList<>();
    public List<String> detectCharSpecialList = new ArrayList<>();

    @Resource private CharacterSpecialService characterSpecialService;
    @Resource private SysParamService sysParamService;

    @PostConstruct
    private void initParam() {
        loadAppParamsScanCmt();
        loadCharInvalid();
        loadFigureCharacters();
    }

//    @Scheduled (cron = "0/60 * * * * ?")
    private void runEach60s() {
        loadAppParamsScanCmt();
        loadCharInvalid();
        loadFigureCharacters();
    }

//    @Scheduled (cron = "0 * * * * ?")
    private void runHeadMinutes() {
    }

    private void loadAppParamsScanCmt() {
        loadCharacterSpecialList();
    }

    private void loadCharacterSpecialList() {
        List<CharacterSpecial> listActive = characterSpecialService.getAllTypeWordByStatus(1);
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
}
