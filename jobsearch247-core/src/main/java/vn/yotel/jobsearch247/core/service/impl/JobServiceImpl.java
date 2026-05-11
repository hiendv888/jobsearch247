package vn.yotel.jobsearch247.core.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.helper.BaseChoiceHelper;
import vn.yotel.jobsearch247.core.jpa.Job;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.repository.JobRepo;
import vn.yotel.jobsearch247.core.service.JobService;

import javax.annotation.Resource;
import java.util.List;

@Service(value = "jobService")
public class JobServiceImpl extends GenericBoImpl<Job, Long> implements JobService {
    Logger logger = LoggerFactory.getLogger(FbGroupServiceImpl.class);

    @Resource
    private JobRepo jobRepo;

    @Override
    public Job findOneByJob(String jobTags) {
        return jobRepo.getOneForJob(jobTags);
    }

    @Override
    public List<Job> listJob() {
        return jobRepo.findAll(new Sort(Sort.Direction.DESC, Job.ID_FIELD));
    }

    @Override
    public List<Object[]> getListBasic() {
        return jobRepo.getListBasic();
    }

    @Override
    public List<Object[]> findJobById(Long id) {
        return jobRepo.findJobById(id);
    }

    @Override
    public List<Job> findJobByName(String name) {
        return jobRepo.findByNameContains(name);
    }

    @Override
    public Job findByName(String jobName) {
        return jobRepo.findByName(jobName);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return super.toString();
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
    }

    @Override
    public <E extends JpaRepository<Job, Long>> E getDAO() {
        return (E)jobRepo;
    }

    @Override
    public List<Object[]> getListForChoices() {
        return jobRepo.getListForChoices();
    }

    @Override
    public List<Job> getList(Long id, Integer status) {
        return jobRepo.getList(id, status);
    }

    @Override
    public List<BaseChoice> getListAllForChoices() {
        List<Object[]> objects = jobRepo.getListAllForChoices();
        return BaseChoiceHelper.buildList(objects);
    }

    @Override
    public List<Job> findByParentId(Long parentId) {
        return jobRepo.findByParentId(parentId);
    }
}


