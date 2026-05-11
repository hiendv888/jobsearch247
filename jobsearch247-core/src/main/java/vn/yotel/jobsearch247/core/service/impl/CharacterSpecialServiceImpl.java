package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.CharacterSpecial;
import vn.yotel.jobsearch247.core.repository.CharacterSpecialRepo;
import vn.yotel.jobsearch247.core.service.CharacterSpecialService;

import javax.annotation.Resource;
import java.util.List;

@Service(value = "characterSpecialService")
public class CharacterSpecialServiceImpl extends GenericBoImpl<CharacterSpecial, Long> implements CharacterSpecialService {
    @Resource CharacterSpecialRepo characterSpecialRepo;

    @Override
    public CharacterSpecialRepo getDAO() {
        return characterSpecialRepo;
    }

    public List<CharacterSpecial> findAllByStatus(Integer status) {
        return characterSpecialRepo.findAllByStatus(status);
    }

    @Override
    public List<CharacterSpecial> getAllTypeWordActive() {
        return characterSpecialRepo.getAllByTypeAndStatus(CharacterSpecial.Type.WORD, 1);
    }

    @Override
    public List<CharacterSpecial> getAllTypeWordByStatus(Integer status) {
        return characterSpecialRepo.getAllByTypeAndStatus(CharacterSpecial.Type.WORD, status);
    }

    @Override
    public CharacterSpecial getFirstByStrSpecial(String strSpecial) {
        return characterSpecialRepo.getFirstByStrSpecial(strSpecial);
    }

    @Override
    public List<CharacterSpecial> getAllTypeFigureActive() {
        return characterSpecialRepo.getAllByTypeAndStatus(CharacterSpecial.Type.FIGURE, 1);
    }

    @Override
    public List<CharacterSpecial> getAllPending() {
        return characterSpecialRepo.findAllByStatus(5);
    }
}
