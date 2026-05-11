package vn.yotel.jobsearch247.nlp.thread;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import edu.stanford.nlp.ie.crf.CRFClassifier;
import vn.edu.vnu.jvntext.jvntextpro.JVnTextPro;
import vn.edu.vnu.jvntext.jvntextpro.conversion.CompositeUnicode2Unicode;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.exception.AppException;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.jpa.Job;
import vn.yotel.jobsearch247.core.jpa.LocationArea;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.service.FbGroupService;
import vn.yotel.jobsearch247.core.service.JobService;
import vn.yotel.jobsearch247.core.service.LocationAreaService;
import vn.yotel.jobsearch247.nlp.util.CRFUtil;
import vn.yotel.jobsearch247.nlp.util.CoreNLP;
import vn.yotel.jobsearch247.nlp.util.VnTextProUtil;
import vn.yotel.thread.ManageableThread;

public class ProcessNlpPost extends ManageableThread {
    Logger logger = LoggerFactory.getLogger(ProcessNlpPost.class);
    private FbGroupPostService fbGroupPostService;
    private FbGroupService fbGroupService;
    private String regex;
    private Pattern  pattern;
    private Matcher matcher;
	private CRFClassifier cRFClassifierModel;
	private JVnTextPro vnTextPro;
	private CompositeUnicode2Unicode unicodeNormalizer;
	private JobService jobService;
	private LocationAreaService locService;
	private Object cRFClassifierModelNotifier;
	
	@Override
	protected void loadParameters () throws AppException {
        try {
        	if (this.params != null) {
        		this.regex = (this.getParamAsString("regex"));
        	}
        	unicodeNormalizer = new CompositeUnicode2Unicode();
        	fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");
        	jobService = (JobService) AppContext.getBean("jobService");
        	fbGroupService = (FbGroupService) AppContext.getBean("fbGroupService");
        	locService = (LocationAreaService) AppContext.getBean("locationAreaService");
        	cRFClassifierModelNotifier = (Object) AppContext.getBean("cRFClassifierModelNotifier");
			pattern = Pattern.compile(regex);
		} catch (Exception e) {
			logger.error("{}",e);
		}
    }

    @Override
    protected boolean processSession() throws AppException {
        try {
        	processPost();
        } catch (Exception e) {
            logger.error("{}", e);
        }
		return true;
    }

    public void processPost(){
        while (!requireStop) {
            try {
            	vnTextPro = VnTextProUtil.JVnTextPro();
            	List<FbGroupPost> listFbGroupPost = this.fbGroupPostService.getList1kByStatus();
            	String postContent = "";
            	if(listFbGroupPost.size() > 0) {
            		for (FbGroupPost fbGroupPost : listFbGroupPost) {
            			try {
            				synchronized (cRFClassifierModelNotifier) {
            					cRFClassifierModel = CRFUtil.cRFClassifier();
            				}
							matcher = pattern.matcher(fbGroupPost.getPostContent());
							//replace special character
							postContent = matcher.replaceAll("");
							//convert unicode
//					        postContent = unicodeNormalizer.convert(postContent);
					        //word segment with vntextpro
					    	postContent = vnTextPro.wordSegment(postContent);
					    	//tagging word with standford nlp
							String result = CoreNLP.doTagging(cRFClassifierModel, postContent);
							String[] results = result.split(" ");
							StringBuilder jobTags = new StringBuilder();
							StringBuilder locationTags = new StringBuilder();
							StringBuilder salaryTags = new StringBuilder();
							StringBuilder orgTags = new StringBuilder();
							String[] tag;
							String[] locTag;
							String[] jobTag;
							Job job = null;
							String area = null;
							int areaParentId = 0;
							LocationArea loc = null;
							FbGroup fbGroup = fbGroupService.findOneByFbGroupId(fbGroupPost.getFbGroupId());
							if(fbGroup != null && fbGroup.getArea() != null) {
								area = fbGroup.getArea().toUpperCase();
								LocationArea locAreaParent = locService.findOneByLocationAreaParent(area);
								if(locAreaParent != null) {
									areaParentId = locAreaParent.getId();
									loc = locAreaParent;
								}
							}
							for (String tagging : results) {
								tag = tagging.split("/");
								if(tag.length > 1) {
//									if(tagging.contains("_") && (tagging.contains("B-JOB") || tagging.contains("I-JOB"))) {
									if(tag[0].length() >= 5) {
										if(tagging.contains("B-JOB") || tagging.contains("I-JOB")) {
//											jobTag = tagging.split("_");
//											if (jobTag.length <= 1) continue;
											jobTags.append(",").append(tag[0]);
											Job jobTmp = jobService.findOneByJob(tag[0].toUpperCase());
											job = (jobTmp!=null?jobTmp:job);
										}
									}
									if(tagging.contains("B-ORG") || tagging.contains("I-ORG")) {
										orgTags.append(",").append(tag[0]);
									}
									if(tagging.contains("B-SALARY") || tagging.contains("I-SALARY")) {
										salaryTags.append(",").append(tag[0]);
									}
									if(tagging.contains("LOC")) {
										locTag = tagging.split("_");
										if (locTag.length <= 1) continue;
										LocationArea locTmp = null;
										locationTags.append(",").append(tag[0]);
										if(areaParentId > 0) {
											locTmp = locService.findOneByLocationAreaAndParentId(tag[0].toUpperCase(),areaParentId);
										} else {
											locTmp = locService.findOneByLocationArea(tag[0].toUpperCase());
										}
										loc = (locTmp!=null?locTmp:loc);
									}
								}
							}
							fbGroupPost.setJobTags(jobTags.toString());
							fbGroupPost.setLocationTags(locationTags.toString());
							fbGroupPost.setOrgTags(orgTags.toString());
							fbGroupPost.setSalaryTags(salaryTags.toString());
							fbGroupPost.setPostContentSegment(result);
							fbGroupPost.setStatus(FbGroupPost.PROCESS_UNKNOWN);
							if(job != null) {
								fbGroupPost.setJobId(job.getId());
							}
							if(loc != null) {
								fbGroupPost.setLocationId(loc.getId());
							}
							if(job != null && loc != null) {
								fbGroupPost.setStatus(FbGroupPost.PROCESSED);
							}
						} catch (Exception e) {
							fbGroupPost.setStatus(FbGroupPost.PROCESS_FAIL);
							logger.error("{}, {}",postContent, e);
						} finally {
							fbGroupPostService.update(fbGroupPost);
						}
					}
            		sleep(60*1000);
            	} else {
            		sleep(60*1000);
            	}
            } catch (Exception e) {
                logger.error("{}", e);
            }
        }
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
