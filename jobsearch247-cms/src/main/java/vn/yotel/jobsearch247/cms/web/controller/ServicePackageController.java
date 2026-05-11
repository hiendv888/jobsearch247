package vn.yotel.jobsearch247.cms.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.core.helper.ServicePackageHelper;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.model.ServicePackageDurationType;
import vn.yotel.jobsearch247.core.model.ServicePackageItem;
import vn.yotel.jobsearch247.core.model.ServicePackageModel;
import vn.yotel.jobsearch247.core.service.ServicePackageService;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Controller
@Slf4j
@RequestMapping(value = "/service-package")
public class ServicePackageController {

    @Autowired
    private ServicePackageService servicePackageService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public String listServicePackage(Model model) {
        try {
            List<ServicePackage> servicePackagesActive= servicePackageService.findByStatus(ServicePackage.Status.ACTIVE.value());
            List<ServicePackage> servicePackagesInActive = servicePackageService.findByStatus(ServicePackage.Status.INACTIVE.value());
            for ( int i = 0; i < servicePackagesInActive.size(); i++) {
                servicePackagesActive.add(servicePackagesInActive.get(i));
            }
            List<ServicePackageModel> servicePackageModels = vn.yotel.jobsearch247.core.helper.ServicePackageHelper.parseFromDataResults(servicePackagesActive);
            model.addAttribute("items", servicePackageModels);
            model.addAttribute("columns", ServicePackageHelper.getListDurationType(true));

        } catch (Exception ex) {
            log.error("", ex);
            model.addAttribute("servicePackageModels", null);
        }
        return "ServicePackage/list";
    }

    @RequestMapping(value = "show/{id}", method = RequestMethod.GET)
    public String showFormUpdateSP(Model model, @PathVariable(name = "id") Integer locationId) {
        try {
            ServicePackage servicePackage = servicePackageService.findByLocationId(locationId);
            ServicePackageModel servicePackageModels = vn.yotel.jobsearch247.core.helper.ServicePackageHelper.parseFromDataResult(servicePackage);
            List<ServicePackageItem> servicePackageItemList = servicePackageModels.getServicePackageItems();
            List<ServicePackageDurationType> typeList = ServicePackageHelper.getListDurationType(true);
            for ( int i = 0; i< servicePackageItemList.size(); i++ ) {
                servicePackageItemList.get(i).setUnit(typeList.get(i).getUnit());
            }
            model.addAttribute("items", servicePackageModels);
            model.addAttribute("columns", typeList);
        } catch (Exception ex) {
            log.error("", ex);
            model.addAttribute("servicePackageModels", null);
        }
        return "ServicePackage/update";
    }

    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public String updateSP(@ModelAttribute("items") @Valid ServicePackageModel servicePackageModel) throws Exception {
        ServicePackage servicePackage = servicePackageService.findOne(servicePackageModel.getId());
        servicePackageModel.setCreatedTime(servicePackage.getCreatedTime());
        BeanUtils.copyProperties(servicePackage, servicePackageModel);
        servicePackage.setItems(objectMapper.writeValueAsString(servicePackageModel.getServicePackageItems()));
        servicePackageService.update(servicePackage);
        return "redirect:/service-package/show/" + servicePackageModel.getLocationId();
    }

    @RequestMapping(value = "/showFormNewSP", method = RequestMethod.GET)
    public String showFormAddSP(Model model) {
        try{
            ServicePackageModel servicePackageModels = new ServicePackageModel();
            List<ServicePackageItem> servicePackageItemList = new ArrayList<>();
            List<ServicePackageDurationType> typeList = ServicePackageHelper.getListDurationType(true);
            for (ServicePackageDurationType servicePackageDurationType : typeList ) {
                ServicePackageItem servicePackageItem = new ServicePackageItem();
                servicePackageItem.setDuration(servicePackageDurationType.getNumber());
                servicePackageItem.setCode(" ");
                servicePackageItem.setUnit(servicePackageDurationType.getUnit());
                servicePackageItemList.add(servicePackageItem);
            }
            servicePackageModels.setServicePackageItems(servicePackageItemList);
            model.addAttribute("items", servicePackageModels);
            model.addAttribute("columns", typeList);
            return "ServicePackage/new";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @RequestMapping(value = "/addNewSP", method = RequestMethod.GET)
    public String addNewSP(@ModelAttribute("items") @Valid ServicePackageModel servicePackageModel) throws Exception {
        ServicePackage servicePackage = new ServicePackage();
        servicePackage.setLocationId(servicePackageModel.getLocationId());
        servicePackage.setLocationName(servicePackageModel.getLocationName());
        servicePackage.setCreatedTime(new Date());
        servicePackage.setStatus(ServicePackage.Status.ACTIVE.value());
        servicePackage.setItems(objectMapper.writeValueAsString(servicePackageModel.getServicePackageItems()));
        servicePackageService.update(servicePackage);
        return "redirect:/service-package/list";
    }


    @RequestMapping(value = "/update-status-SP", method = RequestMethod.GET)
    @ResponseBody
    public String updateStateScanPostApi(@RequestParam("status") int state,
                                         @RequestParam("id") Long id
    ) {
        try{
            ServicePackage servicePackage = servicePackageService.findById(id);
            servicePackage.setStatus(state);
            servicePackageService.update(servicePackage);
            return "Success!";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }

    }

    @RequestMapping(value = "list-service-package", method = RequestMethod.GET)
    @ResponseBody
    public List<BaseChoice> getListServicePackage() throws Exception{
        try{
            List<ServicePackage> servicePackages = servicePackageService.findByStatus(ServicePackage.Status.ACTIVE.value());
            List<ServicePackageModel> servicePackageModels = ServicePackageHelper.parseFromDataResults(servicePackages);
            List<BaseChoice> listServicePackage = new ArrayList<>();
            for ( int i = 0; i < servicePackageModels.size(); i++){
                List<ServicePackageItem> servicePackageItemList = servicePackageModels.get(i).getServicePackageItems();
                for ( int j = 0; j < servicePackageItemList.size(); j++ ) {
                    String code = servicePackageItemList.get(j).getCode();
                    BaseChoice baseChoice = new BaseChoice();
                    baseChoice.setLabel(code);
                    baseChoice.setValue(code);
                    listServicePackage.add(baseChoice);
                }
            }
            return listServicePackage;
        }catch (Exception e){
            log.error("", e);
            throw e;
        }
    }
}
