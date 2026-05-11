package vn.yotel.jobsearch247.nlp.thread;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import edu.stanford.nlp.ie.crf.CRFClassifier;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.exception.AppException;
import vn.yotel.commons.util.FileUtil;
import vn.yotel.jobsearch247.nlp.util.CRFUtil;
import vn.yotel.jobsearch247.nlp.util.CoreNLP;
import vn.yotel.thread.ProcessFileThread;

public class ProcessTraining extends ProcessFileThread {
    private Logger logger = LoggerFactory.getLogger(ProcessTraining.class);
	private boolean shouldBreak = false;
	private String prop;
	private CRFClassifier cRFClassifierModel;
	private Object cRFClassifierModelNotifier;
	
	@Override
	protected void initializeSession() throws AppException {
	}
	
	@Override
	protected void loadParameters () throws AppException {
        try {
        	cRFClassifierModel = CRFUtil.cRFClassifier();
        	super.loadParameters();
        	if (this.params != null) {
        		this.prop = this.getParamAsString("prop");
        	}
        	cRFClassifierModelNotifier = (Object) AppContext.getBean("cRFClassifierModelNotifier");
		} catch (Exception e) {
			logger.error("{}",e);
		}
    }

	@Override
	protected void listFile(String additionPath) throws Exception {
		shouldBreak = false;
		long lstart = System.currentTimeMillis();
		super.listFile(additionPath);
		long lend = System.currentTimeMillis();
		logger.info("listFile took {} miniseconds", (lend - lstart));
	}
	
	@Override
	protected void beforeProcessFileList() throws Exception {
		File[] arrFiles = listedFiles.toArray(new File[] {});
		Arrays.sort(arrFiles, new Comparator<File>() {
			@Override
			public int compare(File file1, File file2) {
				return file2.getName().compareTo(file1.getName());
			}
		});
		listedFiles.clear();
		listedFiles = Arrays.asList(arrFiles);
	}

	
	@Override
    protected boolean processSession() throws AppException {
        return super.processSession();
    }
	
	
	@Override
	protected void process(int fileIndex) throws Exception {
		if ((this.listFileCount > 20) && (fileIndex > 10)) {
			shouldBreak = true;
			logger.info("Exit to rescan directory.");
		}
		File selectedFile = this.listedFiles.get(fileIndex);
		if (selectedFile.exists()) {
			processTraining(fileIndex);
		} else {
			sleep(60*1000);
		}
		
	}

	protected void processTraining(int fileIndex) throws Exception {
		File selectedFile = this.listedFiles.get(fileIndex);
		if (selectedFile.exists()) {
			String trainingFilepath = selectedFile.getAbsolutePath();
			System.out.println(trainingFilepath);
			String modelFilePath = AppContext.getValue("modelFilePath");
			CoreNLP.trainAndWrite(modelFilePath, prop, trainingFilepath);
			try {
				String additionPath = "";
				FileUtil.backup(selectedFile.getAbsoluteFile().getParent() + "/", this.backupDir, selectedFile.getName(),
						formatBackupFileName(selectedFile.getName()), this.backupStyle, additionPath);
				cRFClassifierModel = CoreNLP.getModel(modelFilePath);
				CRFUtil.recreateCRFClassifier(cRFClassifierModel);
				synchronized (cRFClassifierModelNotifier) {
					cRFClassifierModelNotifier.notifyAll();
				}
			} catch (Exception e) {
				logger.error("{}",e);
				throw e;
			}
		} else {
			sleep(60*1000);
		}
	}

    @Override
	protected boolean shouldStopNow() {
		return this.requireStop || shouldBreak;
	}

    private void sleep(int miniSecond) {
        try {
            Thread.sleep(miniSecond);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
        }
    }

}
