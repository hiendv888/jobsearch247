package vn.yotel.jobsearch247.nlp.util;

import edu.stanford.nlp.ie.crf.CRFClassifier;
import lombok.extern.slf4j.Slf4j;
import vn.yotel.commons.context.AppContext;
@Slf4j
public class CRFUtil {
	private static CRFClassifier _cRFClassifier = null;

	public synchronized static CRFClassifier cRFClassifier() {
		try {
			if (_cRFClassifier == null) {
				String modelFilePath = AppContext.getValue("modelFilePath");
				_cRFClassifier = CoreNLP.getModel(modelFilePath);
        		log.info("Load model vi-ver success!");
			}
		} catch (Exception e) {
			log.error("cRFClassifier install error {}", e);
		}
		return _cRFClassifier;
	}

	public synchronized static CRFClassifier recreateCRFClassifier(CRFClassifier cRFClassifier_) {
		_cRFClassifier = cRFClassifier_;
		return _cRFClassifier;
	}
}
