package com.crl.nms.services;

import com.crl.nms.databases.LocationData;
import com.crl.nms.databases.SysRoleMenuConfig;
import com.crl.nms.databases.SysRoleSystemConfig;
import com.crl.nms.databases.SystemEnum;
import com.crl.nms.messages.UserInfo;
import com.crl.nms.messages.UserInformation;
import com.crl.nms.messages.UserStatusUpdateRequest;
import com.crl.nms.model.*;
import com.crl.nms.repository.LocationDataRepo;
import com.crl.nms.repository.SysRoleMenuConfigRepo;
import com.crl.nms.repository.SysRoleSystemConfigurationRepo;
import com.crl.nms.repository.SystemEnumRepo;
import com.crl.nms.specification.NmsUserSpecification;
import com.crl.nms.token.TokenRepository;
import com.crl.nms.user.EmsWebUser;
import com.crl.nms.user.UserRepository;
import com.crl.nms.utility.MessageStringConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
@RequiredArgsConstructor
public class UserManagementService {
    @Autowired
    UserRepository userRepository;

    @Autowired
    TokenRepository tokenRepository;

    @Autowired
    SysRoleService sysRoleService;

    @Autowired
    LocationDataRepo locationDataRepo;

    @Autowired
    SysRoleMenuConfigRepo sysRoleMenuConfigRepo;

    @Autowired
    SystemEnumRepo systemEnumRepo;

    @Autowired
    SysRoleSystemConfigurationRepo sysRoleSystemConfigurationRepo;

    private final PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper;

    public FetchingTemplateModel<?> getUserDetailList(UserRequestModel message) {

        var fetchingTemplateModel = new FetchingTemplateModel<UserInformation>();
        try{
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));
            Page<EmsWebUser> emsWebUserList = userRepository.findAll(NmsUserSpecification.filterBy(message.getFirstName(), message.getFirstName(), message.getUserRole(),
                    message.getUserContact(), message.getUserEmail(), message.getUserStatus(), message.getUserId(), message.getSortBy(), message.getSortOrder()), pageable);
            var userInformationList = new ArrayList<UserInformation>();
            for(EmsWebUser emsWebUser : emsWebUserList.getContent()){
                UserInformation userInformation = new UserInformation();
                userInformation.setFirstName(emsWebUser.getFirstname());
                userInformation.setLastName(emsWebUser.getLastname());
                userInformation.setUserRole(emsWebUser.getRole().getRole().toUpperCase());
                userInformation.setUserEmail(emsWebUser.getEmail());
                userInformation.setUserGender(emsWebUser.getGender());
                if(emsWebUser.getContactNo() != null){
                    userInformation.setUserContact(emsWebUser.getContactNo());
                } else {
                    userInformation.setUserContact("NA");
                }
                userInformation.setUserId(emsWebUser.getId().toString());
                if (emsWebUser.getLastLoginTimeStamp() == null) {
                    userInformation.setLastLoginTimeStamp("NA");
                } else {
                    userInformation.setLastLoginTimeStamp(emsWebUser.getLastLoginTimeStamp().toString());
                }
                if(emsWebUser.getLastLogOutTimeStamp() != null){
                    userInformation.setLastLogoutTimeStamp(emsWebUser.getLastLogOutTimeStamp().toString());
                } else {
                    userInformation.setLastLogoutTimeStamp("NA");
                }
                userInformation.setSysRoleData(sysRoleService.getSysRoleMenuByRole(emsWebUser.getRole().getRole().toUpperCase()));
                userInformation.setSystemAttached(sysRoleService.getSysRoleSystemByUserId(emsWebUser.getId()));
                var user_status=emsWebUser.getUserStatus();
                String userStatus=user_status==null?"0":user_status.toString();
                userInformation.setUserStatus(userStatus);
                userInformationList.add(userInformation);
            }
            fetchingTemplateModel.setData(userInformationList);
            long count = userRepository.count(NmsUserSpecification.filterBy(message.getFirstName(), message.getFirstName(), message.getUserRole(),
                    message.getUserContact(), message.getUserEmail(), message.getUserStatus(), message.getUserId(), message.getSortBy(), message.getSortOrder()));
            fetchingTemplateModel.setTotal(String.valueOf(count));
            fetchingTemplateModel.setType("SUCCESS");
            fetchingTemplateModel.setRemarks("SUCCESSFULLY SENT");
            return fetchingTemplateModel;
        } catch(Exception ex){
            fetchingTemplateModel.setData(null);
            fetchingTemplateModel.setTotal("0");
            fetchingTemplateModel.setType("ERROR");
            fetchingTemplateModel.setRemarks("INCORRECT API");
            return fetchingTemplateModel;
        }
    }

    public String deleteUser(Integer id) {

        try {
            Optional<EmsWebUser> emsWebUse = userRepository.findById(id);
            if(emsWebUse.isPresent()){
                if(emsWebUse.get().getRole().getRole().equalsIgnoreCase("SUPER_ADMIN")){
                    return "SUPER ADMIN cannot be deleted !!";
                } else {
                    tokenRepository.deleteByUser(emsWebUse.get());
                    userRepository.deleteById(id);
                    return "Deleted !!!";
                }
            }
            return "Error in Deleting !!!";
        }catch (Exception ex){
            return ex.getMessage();
        }
    }

    public Map<Integer, String> getUserRoleListMap() {

        Map<Integer, String> map = new LinkedHashMap<>();
        List<SysRoleMenuConfig> rolelist=sysRoleService.getAllRole();
        for(SysRoleMenuConfig role : rolelist){
            map.put(role.getRoleId(),role.getRole().toUpperCase());
        }
        return map;
    }

    public Map<String, Object> getUserRoleList() {

        Map<String, Object> map = new LinkedHashMap<>();
        try{
            List<String> roleList = new ArrayList<>();
            List<SysRoleMenuConfig> rolelist=sysRoleService.getAllRole();
            for(SysRoleMenuConfig role : rolelist){
                roleList.add(role.getRole().toUpperCase());
            }
            map.put(MessageStringConstants.DATA, roleList);
            map.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            map.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return map;
        } catch (Exception ex){
            map.put(MessageStringConstants.DATA, null);
            map.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            map.put(MessageStringConstants.REMARK, ex);
            return map;
        }
    }

    public ResponseModel submitAddNewUser(UserInfo message) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<EmsWebUser> emsWebUserList = userRepository.findAll();
            for (EmsWebUser emsWebUserObj : emsWebUserList) {
                if (emsWebUserObj.getEmail().equalsIgnoreCase(message.getUserEmail())) {
                    throw new Exception("EMAIL ID IS ALREADY USED. PLEASE PROVIDE THE DIFFERENT TITLE!!");
                }
            }
            EmsWebUser emsWebUser = new EmsWebUser();
            emsWebUser.setPassword(passwordEncoder.encode(message.getPassword()));
            emsWebUser.setContactNo(message.getUserContact());
            emsWebUser.setEmail(message.getUserEmail());
            emsWebUser.setRole(sysRoleMenuConfigRepo.findByRole(message.getUserRole().toUpperCase()).get());
            emsWebUser.setFirstname(message.getFirstName());
            emsWebUser.setLastname(message.getLastName());
            emsWebUser.setGender(message.getGender());
            emsWebUser.setUserStatus(Short.valueOf("0"));
            userRepository.save(emsWebUser);
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
            Optional<EmsWebUser> emsWebUserOptional = userRepository.findByEmail(message.getUserEmail());
            if(emsWebUserOptional.isEmpty()){
                throw new Exception(MessageStringConstants.SOME_ERROR_OCCURRED);
            }
            responseInfoModel.setId(emsWebUserOptional.get().getId());
            responseInfoModel.setValue(emsWebUserOptional.get().getEmail());
            responseInfoModelList.add(responseInfoModel);
            responseModel.setData(responseInfoModelList);
            sysRoleService.addSysRoleSystem(new SysRoleSystemConfigModel(
                    emsWebUserOptional.get().getId(), JsonNodeFactory.instance.objectNode()));
            responseModel.setType(MessageStringConstants.SUCCESS);
            responseModel.setRemarks(MessageStringConstants.USER_CREATED);
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType(MessageStringConstants.FAILED);
            responseModel.setRemarks(MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public ResponseModel submitEditUser(EditUserModel message) {

        ResponseModel responseModel = new ResponseModel();
        try {
            if(message.getUserId() == null || message.getUserId().isEmpty()){
                throw new Exception(MessageStringConstants.USER_ID_NOT_GIVEN);
            }
            Optional<EmsWebUser> emsWebUserOp = userRepository.findById(Integer.parseInt(message.getUserId()));
            if (emsWebUserOp.isEmpty()) {
                throw new Exception(MessageStringConstants.USER_ID_DOES_NOT_EXIST);
            }
            var emsWebUser = emsWebUserOp.get();
            if(message.getUserContact() != null && !message.getUserContact().isEmpty()){
                emsWebUser.setContactNo(message.getUserContact());
            }
            if(message.getFirstName() != null && !message.getFirstName().isEmpty()){
                emsWebUser.setFirstname(message.getFirstName());
            }
            if(message.getLastName() != null && !message.getLastName().isEmpty()){
                emsWebUser.setLastname(message.getLastName());
            }
            if (message.getUserEmail() != null && !message.getUserEmail().isEmpty()) {
                var userWithThisEmail = userRepository.findByEmail(message.getUserEmail());
                if (userWithThisEmail.isPresent() && userWithThisEmail.get().getId() != Integer.parseInt(message.getUserId())) {
                    throw new Exception(MessageStringConstants.EMAIL_ALREADY_EXIST);
                }
                emsWebUser.setEmail(message.getUserEmail());
            }
            if (message.getUserRole() != null && !message.getUserRole().isEmpty()) {
                var role = sysRoleMenuConfigRepo.findByRole(message.getUserRole().toUpperCase());
                if (role.isEmpty()) {
                    throw new Exception(MessageStringConstants.ROLE_DOES_NOT_EXIST);
                }
                emsWebUser.setRole(role.get());
            }
            userRepository.save(emsWebUser);
            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
            responseInfoModel.setId(emsWebUser.getId());
            responseInfoModel.setValue(emsWebUser.getEmail());
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            responseInfoModelList.add(responseInfoModel);
            responseModel.setData(responseInfoModelList);
            responseModel.setType(MessageStringConstants.SUCCESS);
            responseModel.setRemarks(MessageStringConstants.DATA_UPDATED);
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType(MessageStringConstants.ERROR);
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }


    public Map<String, Object> validateOldPassword(ValidateOldPasswordModel validateOldPasswordModel){

        Map<String, Object> responseModel = new HashMap<>();
        try{
            Optional<EmsWebUser> userObj = userRepository.findById(Integer.parseInt(validateOldPasswordModel.getUserId()));
            responseModel.put(MessageStringConstants.DATA, userObj.filter(emsWebUser -> passwordEncoder.matches(validateOldPasswordModel.getOldPassword(), emsWebUser.getPassword())).isPresent());
            responseModel.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseModel.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
        } catch (Exception ex) {
            responseModel.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseModel.put(MessageStringConstants.REMARK, ex.getMessage());
            responseModel.put(MessageStringConstants.DATA, null);
        }
        return responseModel;
    }

    public GenericResponse<?> submitPassword(ChangePasswordModel message){

        Optional<EmsWebUser> userObj = userRepository.findById(Integer.parseInt(message.getUserId()));
        if(userObj.isPresent()){
            if(message.getNewPassword().equals(message.getConfirmPassword())){
                userObj.get().setPassword(passwordEncoder.encode(message.getNewPassword()));
                userRepository.save(userObj.get());
                UserInformation userInformation = new UserInformation();
                userInformation.setFirstName(userObj.get().getFirstname());
                userInformation.setLastName(userObj.get().getLastname());
                userInformation.setUserRole(userObj.get().getRole().getRole());
                userInformation.setUserEmail(userObj.get().getEmail());
                userInformation.setUserContact(userObj.get().getContactNo());
                userInformation.setUserId(userObj.get().getId().toString());
                userInformation.setUserGender(userObj.get().getGender());
                userInformation.setLastLoginTimeStamp(userObj.get().getLastLoginTimeStamp() != null ? userObj.get().getLastLoginTimeStamp().toString() : "NA");
                userInformation.setLastLogoutTimeStamp(userObj.get().getLastLogOutTimeStamp() != null ? userObj.get().getLastLogOutTimeStamp().toString() : "NA");
                userInformation.setUserStatus(userObj.get().getUserStatus().toString());
                return new GenericResponse<>(MessageStringConstants.SUCCESS, "PASSWORD CHANGED SUCCESSFULLY !!", userInformation);
            } else {
                return new GenericResponse<>(MessageStringConstants.FAILED, "NEW PASSWORD IS SAME AS OLD PASSWORD !!", null);
            }
        } else {
            return new GenericResponse<>(MessageStringConstants.FAILED, "USED ID IS NOT PRESENT !!", null);
        }
    }

    public void resetPassword(ResetPasswordModel message, String newPassword) {

        Optional<EmsWebUser> userObj = userRepository.findByEmail(message.getEmail());
        if(userObj.isPresent()) {
            userObj.get().setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(userObj.get());
        }
    }

    public GenericResponse<String> updateUserStatus(UserStatusUpdateRequest reqBody) {

        var response = new GenericResponse<String>();
        try {
            var dbSearch = userRepository.findByEmail(reqBody.getUserEmail());
            if (dbSearch.isEmpty()) {
                throw new Exception(MessageStringConstants.USER_DOES_NOT_EXIST);
            }
            var userToBeUpdated = dbSearch.get();
            userToBeUpdated.setUserStatus(reqBody.getUserStatus());
            userRepository.save(userToBeUpdated);
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_UPDATED);
            response.setData("User status changed to " + reqBody.getUserStatus());
            return response;
        }
        catch (Exception ex) {
            response.setType(MessageStringConstants.ERROR);
            response.setRemarks(MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
            return response;
        }
    }

    public Map<String, Object> getSysRoleMenuConfigList(){

        Map<String, Object> returnMap = new HashMap<>();
        try{
            returnMap.put(MessageStringConstants.DATA, sysRoleMenuConfigRepo.findAll());
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch (Exception ex){
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex);
            return returnMap;
        }
    }

    public ResponseModel getSystemLocationsList(){

        ResponseModel responseModel = new ResponseModel();
        try{
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            List<LocationData> locationDataList = locationDataRepo.findAll();
            for(LocationData locationData : locationDataList){
                ResponseInfoModel responseInfoModel = new ResponseInfoModel();
                responseInfoModel.setId(locationData.getLocationCode());
                responseInfoModel.setValue(locationData.getLocationName());
                responseInfoModelList.add(responseInfoModel);
            }
            responseModel.setData(responseInfoModelList);
            responseModel.setRemarks(MessageStringConstants.SENT);
            responseModel.setType(MessageStringConstants.SUCCESS);
            return responseModel;
        } catch (Exception ex){
            responseModel.setData(null);
            responseModel.setRemarks(String.valueOf(ex));
            responseModel.setType(MessageStringConstants.ERROR);
            return responseModel;
        }
    }

    public Map<String, Object> getSystemEnumList(){

        Map<String, Object> returnMap = new HashMap<>();
        try{
            List<SystemEnum> systemEnumList = systemEnumRepo.findAll();
            List<String> systemNameList = new ArrayList<>();
            for(SystemEnum systemEnum : systemEnumList){
                systemNameList.add(systemEnum.getDescription());
            }
            returnMap.put(MessageStringConstants.DATA, systemNameList);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch (Exception ex){
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex);
            return returnMap;
        }
    }

    public Map<String, Object> addSystemAttached(SystemAttachedRequestModel message){

        Map<String, Object> returnMap = new HashMap<>();
        try{
            List<SystemConfigurationDetailModel> configurationDetailModels = new ArrayList<>();
            Optional<SysRoleSystemConfig> sysRoleSystemConfig = sysRoleSystemConfigurationRepo.findById(Integer.parseInt(message.getUserId()));
            if(sysRoleSystemConfig.isPresent()){
                SystemConfigurationDetailModel systemConfigurationDetailModel = new SystemConfigurationDetailModel(message.getSystemList(), message.getLocationList());
                configurationDetailModels.add(systemConfigurationDetailModel);
                sysRoleSystemConfig.get().setDetail(objectMapper.valueToTree(configurationDetailModels));
                sysRoleSystemConfigurationRepo.save(sysRoleSystemConfig.get());
            }
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch (Exception ex){
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex);
            return returnMap;
        }
    }
}