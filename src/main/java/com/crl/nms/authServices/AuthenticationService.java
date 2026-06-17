package com.crl.nms.authServices;

import com.crl.nms.authModel.AuthenticationRequest;
import com.crl.nms.authModel.AuthenticationResponse;
import com.crl.nms.authModel.RegisterRequest;
import com.crl.nms.config.JwtService;
import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.model.DefaultModel;
import com.crl.nms.repository.EnterpriseRepositoryRepo;
import com.crl.nms.repository.NmsInfoEventRepo;
import com.crl.nms.repository.NmsNeTypesRepo;
import com.crl.nms.repository.SnmpProfileTemplateRepo;
import com.crl.nms.services.*;
import com.crl.nms.token.Token;
import com.crl.nms.token.TokenRepository;
import com.crl.nms.token.TokenType;
import com.crl.nms.user.EmsWebUser;
import com.crl.nms.user.UserRepository;
import com.crl.nms.utility.AppConstant;
import com.crl.nms.utility.AppNmsUtility;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.EmsWebUserVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

  private final NmsInfoEventRepo eventRepo;

  private final NmsNeTypesRepo nmsNeTypesRepo;

  private final UserRepository repository;

  private final TokenRepository tokenRepository;

  private final PasswordEncoder passwordEncoder;

  private final JwtService jwtService;

  private final AuthenticationManager authenticationManager;

  private final CustomDashboardService customDashboardService;

  private final EnterpriseRepositoryRepo enterpriseRepositoryRepo;

  private final SnmpProfileTemplateRepo snmpProfileTemplateRepo;

  private final TopologyService topologyService;

  private final HierarchyService hierarchyService;

  private final GeoMapService geoMapService;

  private final StaticDashboardService staticDashboardService;

  private final SysRoleService sysRoleService;

  private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);

  public AuthenticationResponse register(RegisterRequest request) {

    var user = EmsWebUser.builder()
            .firstname(request.getFirstname())
            .lastname(request.getLastname())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .role(request.getRole())
            .userStatus(request.getUserStatus())
            .build();
    var savedUser = repository.save(user);
    var jwtToken = jwtService.generateToken(user);
    var refreshToken = jwtService.generateRefreshToken(user);
    saveUserToken(savedUser, jwtToken);
    return AuthenticationResponse.builder()
            .accessToken(jwtToken)
            .refreshToken(refreshToken)
            .build();
  }

  public AuthenticationResponse authenticate(AuthenticationRequest request) {

    try {
      authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
    } catch (BadCredentialsException e) {
      logger.error("Invalid username or password");
      throw new RuntimeException("Invalid username or password");
    }
    var user = repository.findByEmail(request.getEmail())
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    var jwtToken = "";
    var refreshToken = "";
    var type = "";
    var remarks = "";
    var userStatus = user.getUserStatus() == null ? 0 : user.getUserStatus();
    if (userStatus == AppConstant.ACTIVE_USER) {
      jwtToken = jwtService.generateToken(user);
      refreshToken = jwtService.generateRefreshToken(user);
      revokeAllUserTokens(user);
      saveUserToken(user, jwtToken);
      user.setLastLoginTimeStamp(new Date());
      repository.save(user);
      Global.accessTokenMap.put(user.getEmail(), jwtToken);
      Global.token_user_map.put(jwtToken, emsWebUserToEmsWebUserVO(user));
      userLogInfo(user, "Logged in");
      type = MessageStringConstants.SUCCESS;
      remarks = MessageStringConstants.SUCCESS;
    } else {
      type = MessageStringConstants.FAILED;
      remarks = MessageStringConstants.USER_NOT_ACTIVE;
    }
    return AuthenticationResponse.builder()
            .accessToken(jwtToken)
            .refreshToken(refreshToken)
            .userId(user.getId())
            .gender(user.getGender())
            .firstName(user.getFirstname())
            .lastName(user.getLastname())
            .email(user.getUsername())
            .userStatus(userStatus)
            .role(user.getRole().getRole().toUpperCase())
            .defaultDashboardId(customDashboardService.getDefaultDashboard())
            .defaultTopologyId(topologyService.getDefaultTopology())
            .defaultHierarchyId(hierarchyService.getDefaultHierarchy())
            .defaultGeoMapId(geoMapService.getDefaultGeoMap())
            .defaultStaticDashboardId(staticDashboardService.getDefaultStaticDashboard())
            .defaultMIBId(getDefaultMibList())
            .defaultSNMPId(getDefaultSnmpList())
            .sysRoleData(sysRoleService.getSysRoleMenuByRole(user.getRole().getRole().toUpperCase()))
            .systemAttached(sysRoleService.getSysRoleSystemByUserId(user.getId()))
            .type(type)
            .remarks(remarks)
            .build();
  }

  public void logout(AuthenticationRequest authRequest, HttpServletRequest httpRequest) {

    var user = repository.findByEmail(authRequest.getEmail())
                          .orElseThrow();
    String authorizationHeader = httpRequest.getHeader("Authorization");
    String token;
    if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
      token = authorizationHeader.substring("Bearer ".length());
      Global.token_user_map.remove(token);
    }
    userLogInfo(user,"Logged Out");
  }

  private void saveUserToken(EmsWebUser user, String jwtToken) {

    if(tokenRepository.findByToken(jwtToken).isEmpty()){
      var token = Token.builder()
              .user(user)
              .token(jwtToken)
              .tokenType(TokenType.BEARER)
              .expired(false)
              .revoked(false)
              .build();
      tokenRepository.save(token);
    }else{
      logger.info("TOKEN FOUND !!!");
    }
  }

  private void revokeAllUserTokens(EmsWebUser user) {

    var validUserTokens = tokenRepository.findAllValidTokenByUser(user.getId());
    if (validUserTokens.isEmpty())
      return;
    validUserTokens.forEach(token -> {
      token.setExpired(true);
      token.setRevoked(true);
    });
    tokenRepository.saveAll(validUserTokens);
  }

  public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {

    final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
    final String refreshToken;
    final String userEmail;
    if (authHeader == null ||!authHeader.startsWith("Bearer ")) {
      return;
    }
    refreshToken = authHeader.substring(7);
    userEmail = jwtService.extractUsername(refreshToken);
    if (userEmail != null) {
      var user = this.repository.findByEmail(userEmail)
              .orElseThrow();
      var type = MessageStringConstants.FAILED;
      var remarks = MessageStringConstants.USER_NOT_ACTIVE;
      if (jwtService.isTokenValid(refreshToken, user)) {
        if (user.getUserStatus() == AppConstant.ACTIVE_USER) {
          var accessToken = jwtService.generateToken(user);
          revokeAllUserTokens(user);
          saveUserToken(user, accessToken);
        }
        var authResponse = AuthenticationResponse.builder()
                .refreshToken(refreshToken)
                .userId(user.getId())
                .firstName(user.getFirstname())
                .lastName(user.getLastname())
                .email(user.getUsername())
                .role(user.getRole().getRole().toUpperCase())
                .defaultDashboardId(customDashboardService.getDefaultDashboard())
                .defaultTopologyId(topologyService.getDefaultTopology())
                .defaultHierarchyId(hierarchyService.getDefaultHierarchy())
                .defaultGeoMapId(geoMapService.getDefaultGeoMap())
                .defaultStaticDashboardId(staticDashboardService.getDefaultStaticDashboard())
                .defaultMIBId(getDefaultMibList())
                .defaultSNMPId(getDefaultSnmpList())
                .sysRoleData(sysRoleService.getSysRoleMenuByRole(user.getRole().getRole().toUpperCase()))
                .systemAttached(sysRoleService.getSysRoleSystemByUserId(user.getId()))
                .type(type)
                .remarks(remarks)
                .build();
        new ObjectMapper().writeValue(response.getOutputStream(), authResponse);
      }
    }
  }

  public void reauthenticateToken(HttpServletRequest request, HttpServletResponse response) throws IOException {

    final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
    final String reauthenticateToken;
    final String userEmail;
    if (authHeader == null ||!authHeader.startsWith("Bearer ")) {
      return;
    }
    reauthenticateToken = authHeader.substring(7);
    userEmail = jwtService.extractUsername(reauthenticateToken);
    if (userEmail != null) {
      var user = this.repository.findByEmail(userEmail)
              .orElseThrow();
      if (jwtService.isTokenValid(reauthenticateToken, user)) {
        var jwtToken = "";
        var refreshToken = "";
        var type = MessageStringConstants.FAILED;
        var remarks = MessageStringConstants.USER_NOT_ACTIVE;
        var user_status=user.getUserStatus();
        var userStatus=user_status==null?0:user_status;
        if (userStatus == AppConstant.ACTIVE_USER) {
          jwtToken = reauthenticateToken;
          refreshToken = reauthenticateToken;
          saveUserToken(user, jwtToken);
          user.setLastLoginTimeStamp(AppNmsUtility.returnCurrUtilDate_Sec());
          repository.save(user);
          Global.accessTokenMap.put(user.getEmail(), jwtToken);
          Global.token_user_map.put(jwtToken, emsWebUserToEmsWebUserVO(user));
          System.out.println(Global.accessTokenMap);
          userLogInfo(user,"Logged in");
          type = MessageStringConstants.SUCCESS;
          remarks = MessageStringConstants.SUCCESS;
        } else {
          type = MessageStringConstants.FAILED;
          remarks = MessageStringConstants.USER_NOT_ACTIVE;
        }
        var authResponse = AuthenticationResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .firstName(user.getFirstname())
                .lastName(user.getLastname())
                .email(user.getUsername())
                .role(user.getRole().getRole().toUpperCase())
                .userStatus(userStatus)
                .defaultDashboardId(customDashboardService.getDefaultDashboard())
                .defaultTopologyId(topologyService.getDefaultTopology())
                .defaultHierarchyId(hierarchyService.getDefaultHierarchy())
                .defaultGeoMapId(geoMapService.getDefaultGeoMap())
                .defaultStaticDashboardId(staticDashboardService.getDefaultStaticDashboard())
                .defaultMIBId(getDefaultMibList())
                .defaultSNMPId(getDefaultSnmpList())
                .sysRoleData(sysRoleService.getSysRoleMenuByRole(user.getRole().getRole().toUpperCase()))
                .systemAttached(sysRoleService.getSysRoleSystemByUserId(user.getId()))
                .systemAttached(sysRoleService.getSysRoleSystemByUserId(user.getId()))
                .type(type)
                .remarks(remarks)
                .build();
        new ObjectMapper().writeValue(response.getOutputStream(), authResponse);
      }
    }
  }

  public void userLogInfo(EmsWebUser user, String operation) {

    String activityDesc = (user.getFirstname() + " " + operation).toUpperCase();
    NmsInfoEvents infoObj = new NmsInfoEvents();
    infoObj.setActivityDesc(activityDesc);
    infoObj.setNekey("NA");
    infoObj.setAckFlag(AppConstant.UNSEEN);
    NmsInfoEventsPK infoPKObj = new NmsInfoEventsPK();
    infoPKObj.setRecvDatetime(AppNmsUtility.returnCurrUtilDate_Sec());
    infoPKObj.setEmail(user.getEmail());
    infoObj.setNmsInfoEventsPK(infoPKObj);
    infoObj.setFirstname(user.getFirstname());
    infoObj.setLastname(user.getLastname());
    eventRepo.save(infoObj);
  }

  public EmsWebUserVO emsWebUserToEmsWebUserVO(EmsWebUser user){

    EmsWebUserVO emsWebUserVO = new EmsWebUserVO();
    emsWebUserVO.setId(user.getId());
    emsWebUserVO.setFirstname(user.getFirstname());
    emsWebUserVO.setLastname(user.getLastname());
    emsWebUserVO.setContactNo(user.getContactNo());
    emsWebUserVO.setEmail(user.getEmail());
    emsWebUserVO.setGender(user.getGender());
    emsWebUserVO.setUserStatus(user.getUserStatus());
    return emsWebUserVO;
  }

  private List<DefaultModel> getDefaultMibList(){

    List<NmsNeTypes> neTypesList = nmsNeTypesRepo.findSnmpDevice();
    List<DefaultModel> defaultModelList = new ArrayList<>();
    for(NmsNeTypes nmsNeTypes : neTypesList){
      DefaultModel defaultModel = new DefaultModel();
      defaultModel.setDeviceType(nmsNeTypes.getNeType().toString());
      defaultModel.setDeviceTypeStr(nmsNeTypes.getNeDesc());
      defaultModel.setDefault_id(getDefaultEnterprise(nmsNeTypes.getNeType()));
      defaultModelList.add(defaultModel);
    }
    return defaultModelList;
  }


  private EnterpriseRepositoryPK getDefaultEnterprise(Short neType){

    EnterpriseRepository enterpriseRepository = enterpriseRepositoryRepo.findDefaultByNeType(neType);
    if(enterpriseRepository != null){
      return enterpriseRepository.getEnterpriseRepositoryPK();
    }
      return null;
  }

  private List<DefaultModel> getDefaultSnmpList(){

    List<NmsNeTypes> neTypesList = nmsNeTypesRepo.findSnmpDevice();
    List<DefaultModel> defaultModelList = new ArrayList<>();
    for(NmsNeTypes nmsNeTypes : neTypesList){
      DefaultModel defaultModel = new DefaultModel();
      defaultModel.setDeviceType(nmsNeTypes.getNeType().toString());
      defaultModel.setDeviceTypeStr(nmsNeTypes.getNeDesc());
      defaultModel.setDefault_id(getDefaultSnmpTemplate(nmsNeTypes.getNeType()));
      defaultModelList.add(defaultModel);
    }
    return defaultModelList;
  }

  private Short getDefaultSnmpTemplate(Short neType){

    SnmpProfileTemplate snmpProfileTemplate = snmpProfileTemplateRepo.findDefaultByNeType(neType);
    if(snmpProfileTemplate != null){
      return snmpProfileTemplate.getProfileId();
    }
    return null;
  }
}
