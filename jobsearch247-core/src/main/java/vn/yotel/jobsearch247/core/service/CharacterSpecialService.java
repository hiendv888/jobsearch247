package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.CharacterSpecial;

import java.util.List;

public interface CharacterSpecialService extends GenericBo<CharacterSpecial, Long> {
    List<CharacterSpecial> getAllTypeWordActive();

    List<CharacterSpecial> getAllTypeWordByStatus(Integer status);

    CharacterSpecial getFirstByStrSpecial(String strSpecial);

    List<CharacterSpecial> getAllTypeFigureActive();

    List<CharacterSpecial> getAllPending();
}
