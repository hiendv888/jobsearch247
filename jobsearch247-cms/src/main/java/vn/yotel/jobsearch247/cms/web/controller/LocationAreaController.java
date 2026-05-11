package vn.yotel.jobsearch247.cms.web.controller;

import com.google.gson.Gson;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.cms.helper.LocationArearHelper;
import vn.yotel.jobsearch247.cms.model.LocationAreaBase;
import vn.yotel.jobsearch247.core.jpa.LocationArea;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.service.LocationAreaService;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping(value = "/location-area")
@Slf4j
public class LocationAreaController {

    Gson gson = new Gson();
    ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private LocationAreaService locationAreaService;

    @RequestMapping ( value = "/list", method = RequestMethod.GET)
    public String locationAreaList (Model model, Pageable pageable) {
        try{
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]> locationAreaPage = locationAreaService.getLocationAreaPage(_pageable);
            List<LocationAreaBase> locationAreaBaseList = LocationArearHelper.parseLocationArea(locationAreaPage.getContent());
            final Page<LocationAreaBase> page = new PageImpl<>(locationAreaBaseList, pageable, locationAreaPage.getTotalElements());
            model.addAttribute("locationAreaPage", page);
            return "LocationArea/list";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @SneakyThrows
    @RequestMapping(value = "/edit/{id}", method = RequestMethod.GET)
    public String editLocationArea(Model model, @PathVariable("id") Integer id, Pageable pageable) {
        try{
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]> locationAreaPage = locationAreaService.getLocationById(id, _pageable);
            List<LocationAreaBase> locationAreaBaseList = LocationArearHelper.parseLocationArea(locationAreaPage.getContent());
            LocationAreaBase locationArea = locationAreaBaseList.get(0);
            model.addAttribute("locationAreaEdit", locationArea);
            return "LocationArea/update";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @SneakyThrows
    @RequestMapping(value = "/listLocationTags/{id}", method = {RequestMethod.POST, RequestMethod.GET}, produces = "application/json")
    @ResponseBody
    public List<String> getListLocationTags(@PathVariable(name = "id") Integer id) {
        try{
            LocationArea locationArea = locationAreaService.findById(id);
            List<String> listLocationTags = objectMapper.readValue(locationArea.getLocationTags(), List.class);
            return listLocationTags;
        }catch (Exception e){
            log.error("", e);
            throw e;
        }
    }

    @RequestMapping(value = "/update", method = RequestMethod.GET)
    public String update(Model model, @ModelAttribute("locationAreaEdit") LocationArea locationAreaEdit, @RequestParam("listLocationTags") String listLocationTags) {
        try{
            List<String> listKeyword = new ArrayList<>();
            String[] arrJobTags = listLocationTags.split(",");
            for (String eachKeyword : arrJobTags) {
                eachKeyword = eachKeyword.trim();
                listKeyword.add(eachKeyword);
            }
            String jsonString = gson.toJson(listKeyword); // parse ra dạng json.
            LocationArea locationArea1 = locationAreaService.findById(locationAreaEdit.getId());
            locationArea1.setLocationTags(jsonString);
            locationAreaService.update(locationArea1);
            return "redirect:/location-area/edit/" + locationAreaEdit.getId();
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @RequestMapping(value = "/list/location", method = RequestMethod.GET)
    @ResponseBody
    public List<BaseChoice> ListLocation() {
        try{
            List<BaseChoice> listLocation = locationAreaService.findAllByAdministrativeLevel(null);
            return listLocation;
        }catch (Exception e){
            log.error("", e);
            throw e;
        }

    }

    @RequestMapping(value = "/list-location-province", method = RequestMethod.GET)
    @ResponseBody
    public List<BaseChoice> getListLocationProvince() {
        try{
            List<BaseChoice> listLocation = locationAreaService.findAllByAdministrativeLevel(LocationArea.AdministrativeLevel.PROVINCE.value());
            return listLocation;
        }catch (Exception e){
            log.error("", e);
            throw e;
        }
    }

    @RequestMapping(value = "/search", method = RequestMethod.GET)
    public String jobSearch(Model model, @ModelAttribute(name = "searchLocation") String searchLocation,
                            @ModelAttribute(name = "location-id") String value, Pageable pageable) {
        try{
            if ( value.equals("") || value.equals(null)) {
                return "redirect:/location-area/list";
            } else {
                Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
                Page<Object[]> locationAreaPage = locationAreaService.getLocationById(new Integer(value), _pageable);
                List<LocationAreaBase> locationAreaBaseList = LocationArearHelper.parseLocationArea(locationAreaPage.getContent());
                final Page<LocationAreaBase> page = new PageImpl<>(locationAreaBaseList, pageable, locationAreaPage.getTotalElements());
                model.addAttribute("locationAreaPage", page);
                model.addAttribute("searchLocation", searchLocation);
                return "LocationArea/list";
            }
        }catch (Exception e){
            log.error("", e);
            return "500";
        }

    }

}
