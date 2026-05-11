package vn.yotel.jobsearch247.nlp.util;

import lombok.extern.slf4j.Slf4j;
import vn.edu.vnu.jvntext.jvntextpro.JVnTextPro;
@Slf4j
public class VnTextProUtil {
	private static JVnTextPro _jVnTextPro = null;

	public synchronized static JVnTextPro JVnTextPro() {
		try {
			if (_jVnTextPro == null) {
				_jVnTextPro = new JVnTextPro();
				_jVnTextPro.initSegmenter();
        		log.info("Load JvnTextPro success!");
			}
		} catch (Exception e) {
			log.error("cRFClassifier install error {}", e);
		}
		return _jVnTextPro;
	}

	public synchronized static JVnTextPro recreateCRFClassifier(JVnTextPro jVnTextPro_) {
		_jVnTextPro = jVnTextPro_;
		return _jVnTextPro;
	}
}
