package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.model.SysRoleMenuConfigModel;
import com.crl.nms.model.SysRoleSystemConfigModel;
import com.crl.nms.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Satwik Anmol
 */

@Service
@Transactional
public class SysRoleService {

    @Autowired
    SysRoleMenuConfigRepo sysRoleMenuConfigRepo;

    @Autowired
    SysRoleSystemConfigurationRepo sysRoleSystemConfigurationRepo;

    @Autowired
    ObjectMapper objectMapper;


    @Transactional
    public Integer insertNewRow(SysRoleMenuConfig newRow) {

        Integer latestRoleId = sysRoleMenuConfigRepo.findLatestRoleId();
        Integer newRoleId = (latestRoleId != null) ? latestRoleId + 1 : 1;
        newRow.setRoleId(newRoleId);
        sysRoleMenuConfigRepo.save(newRow);
        return newRoleId;
    }

    public SysRoleMenuConfig getRole(Integer role){

        Optional<SysRoleMenuConfig> resFromDb = sysRoleMenuConfigRepo.findByRoleId(role);
        return resFromDb.orElse(null);
    }

    public List<SysRoleMenuConfig> getAllRole(){

        return sysRoleMenuConfigRepo.findAll();
    }
    public JsonNode getSysRoleMenuByRole(String role) {

        var resFromDb = sysRoleMenuConfigRepo.findByRole(role);
        if (resFromDb.isEmpty()) {
            return null;
        }
        SysRoleMenuConfig sysRoleMenuConfig = resFromDb.get();
        SysRoleMenuConfigModel sysRoleModal = new SysRoleMenuConfigModel(
                sysRoleMenuConfig.getRoleId(),
                sysRoleMenuConfig.getRole(),
                sysRoleMenuConfig.getConfiguration(),
                sysRoleMenuConfig.getHelp(),
                sysRoleMenuConfig.getLandingPage(),
                sysRoleMenuConfig.getMain(),
                sysRoleMenuConfig.getReport(),
                sysRoleMenuConfig.getUserManagement()
        );
        return objectMapper.valueToTree(sysRoleModal);
    }

    public JsonNode updateSysRoleMenuByRole(SysRoleMenuConfigModel req) {

        Optional<SysRoleMenuConfig> resFromDb = sysRoleMenuConfigRepo.findByRole(req.getRole());
        if (resFromDb.isEmpty()) {
            return null;
        }
        SysRoleMenuConfig newData = new SysRoleMenuConfig();
        newData.setConfiguration(req.getConfiguration());
        newData.setRole(req.getRole());
        newData.setHelp(req.getHelp());
        newData.setMain(req.getMain());
        newData.setLandingPage(req.getLandingPage());
        newData.setReport(req.getReport());
        newData.setUserManagement(req.getUserManagement());
        sysRoleMenuConfigRepo.save(newData);
        return objectMapper.valueToTree(req);
    }

    public JsonNode updateSysRoleMenuByRoleId(SysRoleMenuConfigModel req) {

        Optional<SysRoleMenuConfig> resFromDb = sysRoleMenuConfigRepo.findByRoleId(req.getRoleId());
        if (resFromDb.isEmpty()) {
            return null;
        }
        SysRoleMenuConfig newData = new SysRoleMenuConfig();
        newData.setConfiguration(req.getConfiguration());
        newData.setRole(req.getRole());
        newData.setHelp(req.getHelp());
        newData.setMain(req.getMain());
        newData.setLandingPage(req.getLandingPage());
        newData.setReport(req.getReport());
        newData.setUserManagement(req.getUserManagement());
        newData.setRole(req.getRole());
        newData.setRoleId(req.getRoleId());
        sysRoleMenuConfigRepo.save(newData);
        return objectMapper.valueToTree(newData);
    }

    public JsonNode addSysRoleMenu(SysRoleMenuConfigModel req) {

        SysRoleMenuConfig newData = new SysRoleMenuConfig();
        newData.setConfiguration(req.getConfiguration());
        newData.setRole(req.getRole().toUpperCase());
        newData.setHelp(req.getHelp());
        newData.setMain(req.getMain());
        newData.setLandingPage(req.getLandingPage());
        newData.setReport(req.getReport());
        newData.setUserManagement(req.getUserManagement());
        insertNewRow(newData);


        return objectMapper.valueToTree(newData);
    }

    public JsonNode deleteSysRoleMenuByRole(String role) {

        Optional<SysRoleMenuConfig> resFromDb = sysRoleMenuConfigRepo.findByRole(role);
        if (resFromDb.isEmpty()) {
            return null;
        }
        SysRoleMenuConfig sysRoleMenuConfig = resFromDb.get();
        sysRoleMenuConfigRepo.deleteByRole(role);
        return  objectMapper.valueToTree(sysRoleMenuConfig);
    }

    public JsonNode getSysRoleSystemByUserId(Integer userId) {

        Optional<SysRoleSystemConfig> resFromDb = sysRoleSystemConfigurationRepo.findById(userId);
        if (resFromDb.isEmpty()) {
            return null;
        }
        SysRoleSystemConfig sysRoleSystemConfig = resFromDb.get();
        SysRoleSystemConfigModel sysRoleModal = new SysRoleSystemConfigModel(
                sysRoleSystemConfig.getUserId(),
                sysRoleSystemConfig.getDetail()
        );
        return objectMapper.valueToTree(sysRoleModal);
    }

    public JsonNode updateSysRoleSystemByUserId(SysRoleSystemConfigModel req) {

        Optional<SysRoleSystemConfig> resFromDb = sysRoleSystemConfigurationRepo.findById(req.getUserId());
        if (resFromDb.isEmpty()) {
            return null;
        }
        SysRoleSystemConfig newData = new SysRoleSystemConfig();
        newData.setUserId(req.getUserId());
        newData.setDetail(req.getDetails());
        sysRoleSystemConfigurationRepo.save(newData);
        return objectMapper.valueToTree(req);
    }

    public JsonNode addSysRoleSystem(SysRoleSystemConfigModel req) {

        SysRoleSystemConfig newData = new SysRoleSystemConfig();
        newData.setUserId(req.getUserId());
        newData.setDetail(req.getDetails());
        sysRoleSystemConfigurationRepo.save(newData);
        return objectMapper.valueToTree(newData);
    }

    public JsonNode deleteSysRoleSystemByUserId(Integer userId) {

        Optional<SysRoleSystemConfig> resFromDb = sysRoleSystemConfigurationRepo.findById(userId);
        if (resFromDb.isEmpty()) {
            return null;
        }
        SysRoleSystemConfig sysRoleSystemConfig = resFromDb.get();
        sysRoleSystemConfigurationRepo.deleteById(userId);
        return objectMapper.valueToTree(sysRoleSystemConfig);
    }
}
