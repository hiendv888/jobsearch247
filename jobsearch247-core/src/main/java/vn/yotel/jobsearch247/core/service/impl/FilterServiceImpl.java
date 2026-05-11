package vn.yotel.jobsearch247.core.service.impl;

import com.google.common.base.Strings;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.JsonNode;
import com.mashape.unirest.http.Unirest;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.json.JSONObject;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.*;
import vn.yotel.jobsearch247.core.service.*;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service(value = "filterService")
@Slf4j
public class FilterServiceImpl implements FilterService {
    
    List<String> listKeywordRecruit;
    List<String> listKeywordBlacklist;
    @Resource FbRecruiterService fbRecruiterService;
    @Resource FbCandidateService fbCandidateService;
    @Resource CandidateJobService candidateJobService;
    @Resource FbCommentService fbCommentService;
    @Resource KeywordService keywordService;
    @Resource SysParamService sysParamService;
    List<Keyword> listKeywordCandidate;
    Integer minLengthContentFilterRecruiter = 100;
    Integer maxLengthContentFilterCandidate = 75;
	ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
	public void init() {
		reloadParamsEach60s();
	}

	@Scheduled(cron = "0/60 * * * * ?")
	void reloadParamsEach60s() {
    	log.info("reloadParamsEach60s()");
		minLengthContentFilterRecruiter = Math.toIntExact(sysParamService.getAsLong("_MIN_LENGTH_CONTENT_CMT_FILTER_RECRUITER_", 100l));
		maxLengthContentFilterCandidate = Math.toIntExact(sysParamService.getAsLong("_MAX_LENGTH_CONTENT_CMT_FILTER_CANDIDATE_", 75l));
    	updateListKeywordCandidate();
		loadListKeywordBlacklist();
		loadListKeywordRecruit();
	}

	void updateListKeywordCandidate() {
		listKeywordCandidate = keywordService.getAllKeywordCandidateActive();
		Collections.sort(listKeywordCandidate, (s1, s2) -> {
			return s2.getAverageDetection() - (s1.getAverageDetection());
		});
	}

    @Override
    public void filterRecruiterAndCandidate(String fbUId, String fbUName, String content) {
    	if (!Strings.isNullOrEmpty(content) && !Strings.isNullOrEmpty(fbUId)) {
    		boolean isRecruiter = checkIsContentOfRecruiter(content);
    		if (isRecruiter) {
    			FbRecruiter fbRecruiterFromDb = fbRecruiterService.findOneByFbUId(fbUId);
    			if (fbRecruiterFromDb == null) {
    				FbRecruiter fbRecruiter = FbRecruiter.createRecruiter();
    				fbRecruiter.setFbUId(fbUId);
    				fbRecruiter.setFullName(fbUName);
    				fbRecruiterService.create(fbRecruiter);
    			} else {
    				fbRecruiterFromDb.setUpdateTime(new Date());
    				fbRecruiterService.update(fbRecruiterFromDb);
    			}
    		} else {
    			FbCandidate fbCandidateFromDb = fbCandidateService.findOneByFbUId(fbUId);
    			if (fbCandidateFromDb == null) {
    				fbCandidateFromDb = FbCandidate.createNew();
    				fbCandidateFromDb.setFbUId(fbUId);
    				fbCandidateFromDb.setFullName(fbUName);
    				fbCandidateService.create(fbCandidateFromDb);
    			} else {
    				fbCandidateFromDb.setUpdateTime(new Date());
    				fbCandidateService.update(fbCandidateFromDb);
    			}
    		}
    	}
    }
    
    @Override
    public void filterRecruiterAndCandidate(String fbUId, String fbUName, String content, Long jobId, Integer locationId, Integer foundFrom, Long idFbComment) {
    	if (!Strings.isNullOrEmpty(content) && !Strings.isNullOrEmpty(fbUId)) {
			FbRecruiter fbRecruiterFromDb = fbRecruiterService.findOneByFbUId(fbUId);

			boolean isRecruiter = checkIsContentOfRecruiter(content);
			if (content.length() > minLengthContentFilterRecruiter
					&& isRecruiter)
			{
    			if (fbRecruiterFromDb == null) {
    				FbRecruiter fbRecruiter = FbRecruiter.createRecruiter();
    				fbRecruiter.setFbUId(fbUId);
    				fbRecruiter.setFullName(fbUName);
    				fbRecruiterService.create(fbRecruiter);
    				log.info("create fbRecruiter fbUid = {}", fbRecruiter.getFbUId());
    			} else {
    				fbRecruiterFromDb.setUpdateTime(new Date());
    				fbRecruiterService.update(fbRecruiterFromDb);
					log.info("update fbRecruiter fbUid = {}", fbRecruiterFromDb.getFbUId());
    			}

    			if (foundFrom == CandidateJob.FoundFrom.FOUND_FROM_COMMENT) {
					FbComment fbComment = fbCommentService.findOne(idFbComment);
					fbComment.setNote("content contains keyword recruiter");
					fbCommentService.update(fbComment);
				}
    		} else if (fbRecruiterFromDb == null
					&& foundFrom == CandidateJob.FoundFrom.FOUND_FROM_COMMENT
			){
				if (checkContainsKeywordBlacklist(content)) {
					if (foundFrom == CandidateJob.FoundFrom.FOUND_FROM_COMMENT) {
						FbComment fbComment = fbCommentService.findOne(idFbComment);
						fbComment.setNote("content contains keyword blacklist");
						fbCommentService.update(fbComment);
					}
					return;
				}
				String cmtId = "";
				FbComment fbComment = fbCommentService.findOne(idFbComment);
    			FbCandidate fbCandidateFromDb = fbCandidateService.findOneByFbUId(fbUId);
    			String note = "";

				Integer maxLengthContentCmt = Math.toIntExact(sysParamService.getAsLong("_MAX_LENGTH_CONTENT_CMT_FILTER_CANDIDATE_", 75l));
				if (fbComment.getCommentContent().length() > maxLengthContentFilterCandidate) {
					fbComment.setNote("content length > " + maxLengthContentCmt);
					fbCommentService.update(fbComment);
					return;
				}

    			if (!detectKeywordCandidate(content)) {
    				note = "not found keyword candidate";
    				fbComment.setNote(note);
    				fbCommentService.update(fbComment);
    				return;
				}

				String msisdn = getMsisdnByFbUid(fbUId);
    			if (fbCandidateFromDb == null) {
    				fbCandidateFromDb = FbCandidate.createNew();
    				fbCandidateFromDb.setFbUId(fbUId);
    				fbCandidateFromDb.setFullName(fbUName);
    				fbCandidateFromDb.setPhoneNumber(msisdn);
    				fbCandidateFromDb.setAvatarInfo(fbComment.getAvatarInfo());
    				fbCandidateService.create(fbCandidateFromDb);
					log.info("create fbCandidate fbUid = {}", fbCandidateFromDb.getFbUId());
					note += "create fbCandidate, id:" + fbCandidateFromDb.getId();
    			} else if (fbCandidateFromDb != null){
    				fbCandidateFromDb.setUpdateTime(new Date());
					fbCandidateFromDb.setAvatarInfo(fbComment.getAvatarInfo());
					if (fbCandidateFromDb.getPhoneNumber() != msisdn) {
						fbCandidateFromDb.setPhoneNumber(msisdn);
					}
    				fbCandidateService.update(fbCandidateFromDb);
					log.info("update fbCandidate fbUid = {}", fbCandidateFromDb.getFbUId());
					note += "update fbCandidate, id:" + fbCandidateFromDb.getId();
    			}

				if (!Strings.isNullOrEmpty(fbComment.getReplyCommentId())){
					cmtId = fbComment.getReplyCommentId();
				} else {
					cmtId = fbComment.getCommentId();
				}

    			CandidateJob candidateJob = candidateJobService.findOneByTags(fbCandidateFromDb.getId(), jobId, locationId);
    			if(candidateJob == null) {
    				candidateJob = new CandidateJob();
    				candidateJob.setJobId(jobId);
					candidateJob.setLocationId(locationId);
    				candidateJob.setFbCandidateId(fbCandidateFromDb.getId());
    				candidateJob.setFoundFrom(foundFrom);
    				if (foundFrom == CandidateJob.FoundFrom.FOUND_FROM_POST) {
    					candidateJob.setPostId(cmtId);
					} else if (foundFrom == CandidateJob.FoundFrom.FOUND_FROM_COMMENT) {
    					candidateJob.setCommentId(cmtId);
					}
    				if (!Strings.isNullOrEmpty(cmtId)) {
						candidateJob.setFbLink("https://www.facebook.com/" + cmtId);
					}
    				candidateJob.setPostId(fbComment.getPostId());
    				candidateJobService.create(candidateJob);
					log.info("create candidateJob jobId = {}", candidateJob.getJobId());
					note += " | create candidateJob, id: " + candidateJob.getId();
    			}

    			fbComment.setNote(note);
				fbComment.setFbCandidateId(fbCandidateFromDb.getId());
				fbCommentService.update(fbComment);
    		} else if (fbRecruiterFromDb != null
					&& foundFrom == CandidateJob.FoundFrom.FOUND_FROM_COMMENT
			) {
				FbComment fbComment = fbCommentService.findOne(idFbComment);
				fbComment.setNote("found is recruiter in DB");
				fbCommentService.update(fbComment);
			}
    	}
    }

    public boolean detectKeywordCandidate(String content) {
    	String contentLoserCase = content.toLowerCase().trim();
		for (Keyword keyword : listKeywordCandidate) {
			try {
				if (keyword.getCompareType() == Keyword.CompareType.EQUALS && contentLoserCase.equals(keyword.getKeyword())) {
					tickUsedKeyword(keyword);
					return true;
				} else if (keyword.getCompareType() == Keyword.CompareType.CONTAINS && contentLoserCase.contains(keyword.getKeyword())) {
					tickUsedKeyword(keyword);
					return true;
				} else if (keyword.getCompareType() == Keyword.CompareType.REGEX) {
					String strRegex = keyword.getKeyword();
					Pattern pattern = Pattern.compile(strRegex);
					Matcher matcher = pattern.matcher(contentLoserCase);
					if (matcher.find()) {
						tickUsedKeyword(keyword);
						return true;
					}
				}
			} catch (Throwable t) {
				log.error("{}", t);
			}
		}
    	return false;
	}

	void tickUsedKeyword(Keyword keyword) {
    	keyword.setAmountDetect(keyword.getAmountDetect() + 1);
		try {
			long diffInMillis = Math.abs((new Date()).getTime() - keyword.getCreatedAt().getTime());
			Integer amountDay = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS));
			if (amountDay > 0) {
				Integer average = Math.toIntExact(keyword.getAmountDetect() / amountDay);
				keyword.setAverageDetection(average);
			}
		} catch (Throwable t) {
			log.error("{}", t);
		}
		keyword.setUpdatedAt(new Date());
		keywordService.update(keyword);
	}

    public boolean checkIsContentOfRecruiter(String content) {
        String contentLowerCase = content.toLowerCase();

        for (String keyword : listKeywordRecruit) {
            if (contentLowerCase.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

	@Override
	public boolean checkCmtIsRecruit(FbComment fbComment) {
    	if (fbComment.getCommentContent().length() > minLengthContentFilterRecruiter
			&& checkIsContentOfRecruiter(fbComment.getCommentContent())
			)
    	{
    		return true;
		}
		return false;
	}

	public boolean checkContainsKeywordBlacklist(String content) {
		String contentLowerCase = content.toLowerCase();

		for (String keyword : listKeywordBlacklist) {
			if (contentLowerCase.contains(keyword)) {
				return true;
			}
		}
		return false;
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

	public String getMsisdnByFbUid(String fbUid) {
		try {
			Map<String, String> headers = new HashMap<>();
			headers.put("Content-Type", "application/x-www-form-urlencoded");
			headers.put("accept", "*/*");
			headers.put("Accept-Encoding", "gzip, deflate, br");
			headers.put("Connection", "keep-alive");
			headers.put("Authorization", "bearer 323f90fa-6626-4f0d-ae8b-2a5da128934c");

			Map<String, Object> fields = new HashMap<>();
			fields.put("fbid", fbUid);

			HttpResponse<JsonNode> jsonResponse
					= Unirest.post("http://123.30.50.68:8082/v1/customers/msisdn")
					.headers(headers).fields(fields)
					.asJson();

			String strJson = jsonResponse.getBody().toString();
			JSONObject jsonObject = new JSONObject(strJson);
			Integer status = (Integer) jsonObject.get("status");
			if (status == 200) {
				String content = jsonObject.get("content").toString();
				if (!Strings.isNullOrEmpty(content)) {
					JSONObject jsonContent = new JSONObject(content);
					return jsonContent.get("msisdn").toString();
//					String resultCode = jsonContent.get("resultCode").toString();
//					if (!Strings.isNullOrEmpty(resultCode) && resultCode.equals("1")) {
//					}
				}
			}
		} catch (Throwable t) {
			log.error("{}", t);
		}
		return null;
	}
}
