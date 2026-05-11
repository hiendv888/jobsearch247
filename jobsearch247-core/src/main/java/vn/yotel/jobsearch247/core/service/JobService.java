package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.Job;
import vn.yotel.jobsearch247.core.model.BaseChoice;

import java.util.List;

public interface JobService extends GenericBo<Job, Long> {

    Job findOneByJob(String jobTags);

    List<Job> listJob();

    List<Object[]> findJobById(Long id);

    List<Job> findJobByName(String name);

    List<Object[]> getListForChoices();

    List<Object[]> getListBasic();

    Job findByName(String jobName);

    List<Job> getList(Long id, Integer status);

    List<BaseChoice> getListAllForChoices();

    List<Job> findByParentId(Long parentId);
}
