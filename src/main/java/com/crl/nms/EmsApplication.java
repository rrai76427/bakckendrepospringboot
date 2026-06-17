package com.crl.nms;

import com.crl.nms.authServices.AuthenticationService;
import com.crl.nms.authModel.RegisterRequest;
import com.crl.nms.connection.WebSocketUtility;
import com.crl.nms.databases.*;
import com.crl.nms.license.LicenseService;
import com.crl.nms.messages.TrapRepositoryPojo;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.services.SysRoleService;
import com.crl.nms.user.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import com.crl.nms.services.AppNmsUtilityService;
import javax.sql.DataSource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StreamUtils;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class EmsApplication {

	private final JdbcTemplate jdbcTemplate;

	Resource resource;

	private final ObjectMapper objectMapper = new ObjectMapper();

	private static final Logger logger = LoggerFactory.getLogger(EmsApplication.class);

	public EmsApplication(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Value("${spring.nms.ip}")
	private String nmsIp;

	private static final String USER_ROLE_JSON_FILE = "configJson/roleConfig.json";

	private static final String DEVICE_TYPE_JSON_FILE = "configJson/deviceType.json";

	private static final String ENTERPRISE_REPOSITORY_JSON_FILE = "configJson/defaultEnterpriseConfig.json";

	private static final String ALARM_SEVERITY_ENUM_JSON_FILE = "configJson/alarmSeverity.json";

	private static final String AUTHENTICATION_PROTOCOL_JSON_FILE = "configJson/authenticationProtocol.json";

	private static final String DEVICE_STATUS_JSON_FILE = "configJson/deviceStatus.json";

	private static final String FAULT_STATUS_JSON_FILE = "configJson/faultStatus.json";

	private static final String GEO_MAP_TYPE_JSON_FILE = "configJson/geoMapType.json";

	private static final String LINK_STATUS_JSON_FILE = "configJson/linkStatus.json";

	private static final String PRIVACY_PROTOCOL_JSON_FILE = "configJson/privacyProtocol.json";

	private static final String PROCESS_STATE_JSON_FILE = "configJson/processState.json";

	private static final String PROCESS_STATUS_JSON_FILE = "configJson/processStatus.json";

	private static final String SYSTEM_JSON_FILE = "configJson/system.json";

	private static final String NMS_LEVEL_TYPE_JSON_FILE = "configJson/nmsLevelType.json";

	private static final String NMS_ALARM_CLASSIFICATION_JSON_FILE = "configJson/alarmClassification.json";

	private static final String NMS_TRAP_REPOSITORY_JSON_FILE = "configJson/trapRepository.json";

	private static final String STATIC_DASHBOARD_JSON_FILE = "configJson/staticDashboard.json";

	private static final String GEO_MAP_DATA_JSON_FILE = "configJson/geoMapData.json";

	private static final String NODE_HIERARCHY_JSON_FILE = "configJson/nodeHierarchy.json";

	public static void main(String[] args) {

		String jarExecutionPath = System.getProperty("user.dir");
		logger.info("JAR EXECUTION PATH : " + jarExecutionPath);
		String dynamicPath = "file:" + jarExecutionPath + "/applicationbackend.properties";
		System.setProperty("spring.config.location", dynamicPath);
		SpringApplication.run(EmsApplication.class, args);

	}

	@Transactional
	@Bean
	public CommandLineRunner commandLineRunner(AuthenticationService service,
											   UserRepository userrepository,
											   NmsLevelRepo nmslevelrepo,
											   AppNmsUtilityService utilService,
											   WebSocketUtility webSocketClient,
											   SysRoleService roleService,
											   SysRoleMenuConfigRepo roleRepository,
											   EnterpriseRepositoryRepo enterpriseRepositoryRepo,
											   AlarmSeverityEnumRepo alarmSeverityEnumRepo,
											   DeviceStatusEnumRepo deviceStatusEnumRepo,
											   FaultStatusEnumRepo faultStatusEnumRepo,
											   LinkStatusEnumRepo linkStatusEnumRepo,
											   ProcessStateEnumRepo processStateEnumRepo,
											   ProcessStatusEnumRepo processStatusEnumRepo,
											   AuthenticationProtocolEnumRepo authenticationProtocolEnumRepo,
											   GeoMapTypeListRepo geoMapTypeListRepo,
											   PrivacyProtocolEnumRepo privacyProtocolEnumRepo,
											   SystemEnumRepo systemEnumRepo,
											   NmsLevelEnumRepository nmsLevelEnumRepository,
											   NmsAlarmClassificationRepo nmsAlarmClassificationRepo,
											   NmsTrapRepositoryRepo nmsTrapRepositoryRepo,
											   StaticDashboardRepo staticDashboardRepo,
											   TopologyDetailsRepo topologyDetailsRepo,
											   GeoMapRepo geoMapRepo,
											   LicenseService licenseService,
											   DataSource dataSource,
											   NmsNeTypesRepo nmsNeTypesRepo) {

		return args -> {
//			String licenseData="1001:feature1:2025-03-30";
//			String signature="MEUCIQD66IZklV24pm6tbE8WIgzOSnAiaw3pzwzzkoWkvntMfgIge/4mJiw5tjDR2cDh2Nd1KQELxnaSsned4ZMSVxwEEDA=";
//			String publicKeyString="MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEJelT4Dvz0MOZllMvdbvlL59nj/TyCYVI04dYjU+GcavX3HQcEDiI7PC8xA0BCNMbR38OXcK41ga+f5IBSY36SA==";
//			boolean returndata = licenseService.validateLicense(licenseData,signature,publicKeyString);
//			if(!returndata) {
//				System.exit(0);
//			}
			boolean isPartitionSqlProvided = Arrays.asList(args).contains("--partition-sql");
			if(isPartitionSqlProvided) {
				try {
					JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
					EmsApplication executor = new EmsApplication(jdbcTemplate);
					String sql = StreamUtils.copyToString(
							new ClassPathResource("partition.sql").getInputStream(),
							StandardCharsets.UTF_8
					);
					ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
					ExecutorService executorService = Executors.newSingleThreadExecutor();
					System.out.println("SQL script RUNNING...");
					System.out.println("==================================================================>>>>>");
					ScheduledFuture<?> progressFuture = scheduler.scheduleAtFixedRate(
							() -> System.out.print("\rSQL script is running... " + getSpinnerChar()),
							0, 500, TimeUnit.MILLISECONDS
					);
					Future<?> sqlExecutionFuture = executorService.submit(() -> jdbcTemplate.execute(sql));
					sqlExecutionFuture.get();
					progressFuture.cancel(true);
					System.out.println("\nSQL script executed successfully!");
					System.out.println("<<<<<==================================================================");
					scheduler.shutdown();
					executorService.shutdown();
				} catch (Exception e) {
					System.err.println("\n Error executing SQL script: " + e.getMessage());
				}
			}
			fillNmsLevelEnumFromConfig(nmsLevelEnumRepository);
			fillNodeHierarchyFromConfig(topologyDetailsRepo);
			nmslevelrepo.deleteAll();
			NmsLevelPK nmslevelpk=new NmsLevelPK();
			nmslevelpk.setNmsIp(nmsIp);
			nmslevelpk.setNodeId(1001);
			var nmslevel= NmsLevel.builder()
					.nodeType(1)
					.nmsLevelPK(nmslevelpk)
					.build();
			nmslevelrepo.save(nmslevel);
			fillRolesFromConfig(userrepository, roleRepository, roleService, service);
			fillDeviceTypeFromConfig(nmsNeTypesRepo);
			fillEnterpriseRepositoryFromConfig(enterpriseRepositoryRepo);
			fillAlarmSeverityFromConfig(alarmSeverityEnumRepo);
			fillAuthenticationProtocolFromConfig(authenticationProtocolEnumRepo);
			fillDeviceStatusFromConfig(deviceStatusEnumRepo);
			fillFaultStatusFromConfig(faultStatusEnumRepo);
			fillGeoMapTypeFromConfig(geoMapTypeListRepo);
			fillLinkStatusFromConfig(linkStatusEnumRepo);
			fillPrivacyProtocolFromConfig(privacyProtocolEnumRepo);
			fillProcessStateFromConfig(processStateEnumRepo);
			fillProcessStatusFromConfig(processStatusEnumRepo);
			fillSystemFromConfig(systemEnumRepo);
			fillAlarmClassificationFromConfig(nmsAlarmClassificationRepo);
			fillNmsTrapRepositoryFromConfig(nmsTrapRepositoryRepo);
			fillStaticDashboardFromConfig(staticDashboardRepo);
			fillGeoMapFromConfig(geoMapRepo);
			utilService.initializeService();
			webSocketClient.createNeDetailThread();
			webSocketClient.checkWebSocketStatus();
		};
	}

	private static char getSpinnerChar() {
		char[] spinner = {'|', '/', '-', '\\'};
		return spinner[(int) (System.currentTimeMillis() / 500 % 4)];
	}

	public void fillRolesFromConfig(UserRepository userRepository, SysRoleMenuConfigRepo roleRepository, SysRoleService sysRoleService, AuthenticationService service) throws IOException {

		try {
			Resource resource = new ClassPathResource(USER_ROLE_JSON_FILE);
			RoleConfiguration roleConfiguration = objectMapper.readValue(resource.getInputStream(), RoleConfiguration.class);
			Map<String, RoleData> roles = roleConfiguration.getRoles();
			if (roles != null) {
				for (String roleName : roles.keySet()) {
					RoleData roleData = roles.get(roleName);
					createRoleIfNotExists(userRepository, roleRepository, sysRoleService, roleName.toUpperCase(), roleData, service);
				}
			} else {
				logger.warn("No roles found in the configuration file.");
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file: " + e.getMessage(), e);
		}
	}


	private void createRoleIfNotExists(UserRepository userRepository, SysRoleMenuConfigRepo roleRepository, SysRoleService sysRoleService, String roleName, RoleData roleData, AuthenticationService service) {

		Optional<SysRoleMenuConfig> existingRole = roleRepository.findByRole(roleName.toUpperCase());
		if (existingRole.isPresent()) {
			logger.info("Role " + roleName + " already exists in the table !!!");
		} else {
			SysRoleMenuConfig role = new SysRoleMenuConfig(roleName, roleData.getConfiguration(), roleData.getHelp(), "DEFAULT", roleData.getMain(), roleData.getReport(), roleData.getUser_management());
			Integer roleId = sysRoleService.insertNewRow(role);
			logger.info("Role " + roleName + " created and saved to the table.");
			if(userRepository.findByEmail(roleData.getEmail()).isEmpty()){
				var admin = RegisterRequest.builder()
						.firstname(roleData.getFirst_name())
						.lastname(roleData.getLast_name())
						.email(roleData.getEmail())
						.password(roleData.getPassword())
						.userStatus(roleData.getStatus())
						.role(sysRoleService.getRole(roleId))
						.build();
				logger.info(roleName + " token: " + service.register(admin).getAccessToken());
			}else{
				logger.info(roleName + " is already present !!");
			}
		}
	}

	private void fillDeviceTypeFromConfig(NmsNeTypesRepo nmsNeTypesRepo) throws Exception {

		try {
			resource = new ClassPathResource(DEVICE_TYPE_JSON_FILE);
			DeviceTypeJsonReader deviceTypeJsonReader = objectMapper.readValue(resource.getInputStream(), DeviceTypeJsonReader.class);
			for (NmsNeTypes nmsNeTypes : deviceTypeJsonReader.getDeviceType()) {
				Optional<NmsNeTypes> neTypesOptional = nmsNeTypesRepo.findById(nmsNeTypes.getNeType());
				if(neTypesOptional.isPresent()) {
					logger.info("Device Type " + nmsNeTypes.getNeDesc() + " already exists in the table !!!");
				} else {
					nmsNeTypes.setNeDesc(nmsNeTypes.getNeDesc().toUpperCase());
					nmsNeTypesRepo.save(nmsNeTypes);
				}
			}
		} catch (Exception e){
			throw new Exception("Error loading or parsing JSON file: " + e.getMessage(), e);
		}
	}

	public void fillEnterpriseRepositoryFromConfig(EnterpriseRepositoryRepo enterpriseRepositoryRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(ENTERPRISE_REPOSITORY_JSON_FILE);
			DefaultEnterpriseConfigModelList defaultEnterpriseConfigModelList = objectMapper.readValue(resource.getInputStream(), DefaultEnterpriseConfigModelList.class);
			for (DefaultEnterpriseConfigModel defaultEnterpriseConfigModel : defaultEnterpriseConfigModelList.getTemplates()) {
				if(enterpriseRepositoryRepo.findByenterpriseRepositoryPKTemplateName(defaultEnterpriseConfigModel.getTemplateName()).isEmpty()){
					EnterpriseRepositoryPK repositoryPK = new EnterpriseRepositoryPK();
					repositoryPK.setTemplateName(defaultEnterpriseConfigModel.getTemplateName());
					repositoryPK.setTrapOid(defaultEnterpriseConfigModel.getTrapOid());
					EnterpriseRepository enterpriseRepository = new EnterpriseRepository();
					enterpriseRepository.setEnterpriseRepositoryPK(repositoryPK);
					enterpriseRepository.setMibDataType(defaultEnterpriseConfigModel.getMibDataType());
					enterpriseRepository.setParamName(defaultEnterpriseConfigModel.getParameterName());
					enterpriseRepository.setInterpretation(defaultEnterpriseConfigModel.getInterpretation());
					enterpriseRepository.setSyntax(defaultEnterpriseConfigModel.getSyntax());
					enterpriseRepository.setDisplayFlag(defaultEnterpriseConfigModel.getDisplayFlag());
					enterpriseRepository.setNeType(defaultEnterpriseConfigModel.getDeviceType());
					enterpriseRepositoryRepo.save(enterpriseRepository);
					logger.info(defaultEnterpriseConfigModel.getParameterName() + " INTERPRETATION : " + enterpriseRepository.getInterpretation());
				} else {
					logger.info(defaultEnterpriseConfigModel.getParameterName() + " INTERPRETATION ALREADY EXISTS !!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file: " + e.getMessage(), e);
		}
	}

	private void fillAlarmSeverityFromConfig(AlarmSeverityEnumRepo alarmSeverityEnumRepo) throws IOException {
		 try {
			 Resource resource = new ClassPathResource(ALARM_SEVERITY_ENUM_JSON_FILE);
			 AlarmSeverityEnumList alarmSeverityEnumList = objectMapper.readValue(resource.getInputStream(), AlarmSeverityEnumList.class);
			 for (AlarmSeverityEnum alarmSeverityEnumJson: alarmSeverityEnumList.getSeverity()){
				 if(alarmSeverityEnumRepo.findById(alarmSeverityEnumJson.getId()).isEmpty()){
					 alarmSeverityEnumRepo.save(alarmSeverityEnumJson);
					 logger.info("ALARM SEVERITY FOR IS ADDED : " + alarmSeverityEnumJson);
				 } else {
					 logger.info("ALARM SEVERITY FOR "+alarmSeverityEnumJson.getDescription().toUpperCase()+" ALREADY EXISTS !!!");
				 }
			 }
		 } catch (IOException e) {
			 throw new IOException("Error loading or parsing JSON file: " + e.getMessage(), e);
		 }
	}

	private void fillAuthenticationProtocolFromConfig(AuthenticationProtocolEnumRepo authenticationProtocolEnumRepo) throws IOException {
		try {
			Resource resource = new ClassPathResource(AUTHENTICATION_PROTOCOL_JSON_FILE);
			AuthenticationProtocolList authenticationProtocolList = objectMapper.readValue(resource.getInputStream(), AuthenticationProtocolList.class);
			for (AuthenticationProtocolEnum authenticationProtocolEnumJson : authenticationProtocolList.getAuthenticationProtocol()) {
				if (!authenticationProtocolEnumRepo.existsById(authenticationProtocolEnumJson.getId())) {
					AuthenticationProtocolEnum authenticationProtocolEnum = new AuthenticationProtocolEnum(authenticationProtocolEnumJson.getId(), authenticationProtocolEnumJson.getProtocol());
					authenticationProtocolEnumRepo.save(authenticationProtocolEnum);
					logger.info("AUTHENTICATION PROTOCOL FOR IS ADDED : " + authenticationProtocolEnum);
				} else {
					logger.info("AUTHENTICATION PROTOCOL FOR " + authenticationProtocolEnumJson.getProtocol().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file: " + e.getMessage(), e);
		}
	}

	private void fillDeviceStatusFromConfig(DeviceStatusEnumRepo deviceStatusEnumRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(DEVICE_STATUS_JSON_FILE);
			DeviceStatusEnumList deviceStatusEnumList = objectMapper.readValue(resource.getInputStream(), DeviceStatusEnumList.class);
			for (DeviceStatusEnum deviceStatusEnumJson : deviceStatusEnumList.getDeviceStatus()) {
				if (!deviceStatusEnumRepo.existsById(deviceStatusEnumJson.getId())) {
					deviceStatusEnumRepo.save(deviceStatusEnumJson);
					logger.info("DEVICE STATUS FOR IS ADDED : " + deviceStatusEnumJson);
				} else {
					logger.info("DEVICE STATUS FOR " + deviceStatusEnumJson.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + DEVICE_STATUS_JSON_FILE + ": " +  e.getMessage(), e);
		}
	}

	private void fillFaultStatusFromConfig(FaultStatusEnumRepo faultStatusEnumRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(FAULT_STATUS_JSON_FILE);
			FaultStatusEnumList faultStatusEnumList = objectMapper.readValue(resource.getInputStream(), FaultStatusEnumList.class);
			for (FaultStatusEnum faultStatusEnum : faultStatusEnumList.getFaultStatus()) {
				if (!faultStatusEnumRepo.existsById(faultStatusEnum.getId())) {
					faultStatusEnumRepo.save(faultStatusEnum);
					logger.info("FAULT STATUS FOR IS ADDED : " + faultStatusEnum);
				} else {
					logger.info("FAULT STATUS FOR " + faultStatusEnum.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + FAULT_STATUS_JSON_FILE + ": " +  e.getMessage(), e);
		}
	}

	private void fillGeoMapTypeFromConfig(GeoMapTypeListRepo geoMapTypeListRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(GEO_MAP_TYPE_JSON_FILE);
			GeoMapTypeListJson geoMapTypeListJson = objectMapper.readValue(resource.getInputStream(), GeoMapTypeListJson.class);
			for (GeoMapTypeList geoMapTypeList : geoMapTypeListJson.getGeoMapType()) {
				if (!geoMapTypeListRepo.existsById(geoMapTypeList.getId())) {
					geoMapTypeListRepo.save(geoMapTypeList);
					logger.info("GEOMAP TYPE FOR IS ADDED : " + geoMapTypeList);
				} else {
					logger.info("GEOMAP TYPE FOR " + geoMapTypeList.getName().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + GEO_MAP_TYPE_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillLinkStatusFromConfig(LinkStatusEnumRepo linkStatusEnumRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(LINK_STATUS_JSON_FILE);
			LinkStatusList linkStatusList = objectMapper.readValue(resource.getInputStream(), LinkStatusList.class);
			for (LinkStatusEnum linkStatusEnum : linkStatusList.getLinkStatus()) {
				if (!linkStatusEnumRepo.existsById(linkStatusEnum.getId())) {
					linkStatusEnumRepo.save(linkStatusEnum);
					logger.info("LINK STATUS FOR IS ADDED : " + linkStatusEnum);
				} else {
					logger.info("LINK STATUS FOR " + linkStatusEnum.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + LINK_STATUS_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillPrivacyProtocolFromConfig(PrivacyProtocolEnumRepo privacyProtocolEnumRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(PRIVACY_PROTOCOL_JSON_FILE);
			PrivacyProtocolList privacyProtocolList = objectMapper.readValue(resource.getInputStream(), PrivacyProtocolList.class);
			for (PrivacyProtocolEnum privacyProtocolEnum : privacyProtocolList.getPrivacyProtocol()) {
				if (!privacyProtocolEnumRepo.existsById(privacyProtocolEnum.getId())) {
					privacyProtocolEnumRepo.save(privacyProtocolEnum);
					logger.info("PRIVACY PROTOCOL FOR IS ADDED : " + privacyProtocolEnum);
				} else {
					logger.info("PRIVACY PROTOCOL FOR " + privacyProtocolEnum.getProtocol().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + PRIVACY_PROTOCOL_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillProcessStateFromConfig(ProcessStateEnumRepo processStateEnumRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(PROCESS_STATE_JSON_FILE);
			ProcessStateList processStateList = objectMapper.readValue(resource.getInputStream(), ProcessStateList.class);
			for (ProcessStateEnum processStateEnum : processStateList.getProcessState()) {
				if (!processStateEnumRepo.existsById(processStateEnum.getId())) {
					processStateEnumRepo.save(processStateEnum);
					logger.info("PROCESS STATE FOR IS ADDED : " + processStateEnum);
				} else {
					logger.info("PROCESS STATE FOR " + processStateEnum.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + PROCESS_STATE_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillProcessStatusFromConfig(ProcessStatusEnumRepo processStatusEnumRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(PROCESS_STATUS_JSON_FILE);
			ProcessStatusList processStatusList = objectMapper.readValue(resource.getInputStream(), ProcessStatusList.class);
			for (ProcessStatusEnum processStatusEnum : processStatusList.getProcessStatus()) {
				if (!processStatusEnumRepo.existsById(processStatusEnum.getId())) {
					processStatusEnumRepo.save(processStatusEnum);
					logger.info("PROCESS STATUS FOR IS ADDED : " + processStatusEnum);
				} else {
					logger.info("PROCESS STATUS FOR " + processStatusEnum.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + PROCESS_STATUS_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillSystemFromConfig(SystemEnumRepo systemEnumRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(SYSTEM_JSON_FILE);
			SystemList systemList = objectMapper.readValue(resource.getInputStream(), SystemList.class);
			for (SystemEnum systemEnum : systemList.getSystem()) {
				if (!systemEnumRepo.existsById(systemEnum.getId())) {
					systemEnumRepo.save(systemEnum);
					logger.info("SYSTEM FOR IS ADDED : " + systemEnum);
				} else {
					logger.info("SYSTEM FOR " + systemEnum.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + SYSTEM_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillNmsLevelEnumFromConfig(NmsLevelEnumRepository nmsLevelEnumRepository) throws IOException {

		try {
			Resource resource = new ClassPathResource(NMS_LEVEL_TYPE_JSON_FILE);
			NmsLevelTypeList nmsLevelTypeList = objectMapper.readValue(resource.getInputStream(), NmsLevelTypeList.class);
			for (NmsLevelEnum nmsLevelEnum : nmsLevelTypeList.getNmsLevel()) {
				if (!nmsLevelEnumRepository.existsById(nmsLevelEnum.getId())) {
					nmsLevelEnumRepository.save(nmsLevelEnum);
					logger.info("NMS LEVEL ENUM IS ADDED : " + nmsLevelEnum);
				} else {
					logger.info("NMS LEVEL ENUM FOR " + nmsLevelEnum.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + NMS_LEVEL_TYPE_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillAlarmClassificationFromConfig(NmsAlarmClassificationRepo nmsAlarmClassificationRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(NMS_ALARM_CLASSIFICATION_JSON_FILE);
			AlarmClassificationList alarmClassificationList = objectMapper.readValue(resource.getInputStream(), AlarmClassificationList.class);
			for (NmsAlarmClassification nmsAlarmClassification : alarmClassificationList.getAlarmClassifications()) {
				if (!nmsAlarmClassificationRepo.existsById(nmsAlarmClassification.getAlarmId())) {
					nmsAlarmClassificationRepo.save(nmsAlarmClassification);
					logger.info("ALARM CLASSIFICATION IS ADDED : " + nmsAlarmClassification);
				} else {
					logger.info("ALARM CLASSIFICATION FOR " + nmsAlarmClassification.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + NMS_ALARM_CLASSIFICATION_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillNmsTrapRepositoryFromConfig(NmsTrapRepositoryRepo nmsTrapRepositoryRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(NMS_TRAP_REPOSITORY_JSON_FILE);
			TrapRepositoryList trapRepositoryList = objectMapper.readValue(resource.getInputStream(), TrapRepositoryList.class);
			for (TrapRepositoryPojo trapRepositoryJson : trapRepositoryList.getTrapRepository()) {
				NmsTrapRepositoryPK nmsTrapRepositoryPK = new NmsTrapRepositoryPK();
				nmsTrapRepositoryPK.setOid(trapRepositoryJson.getOid());
				nmsTrapRepositoryPK.setSpecificValue(Long.parseLong(trapRepositoryJson.getSpecificValue()));
				nmsTrapRepositoryPK.setGenericValue(Short.parseShort(trapRepositoryJson.getGenericValue()));
				if (!nmsTrapRepositoryRepo.existsById(nmsTrapRepositoryPK)) {
					NmsTrapRepository nmsTrapRepository = new NmsTrapRepository();
					nmsTrapRepository.setNmsTrapRepositoryPK(nmsTrapRepositoryPK);
					nmsTrapRepository.setAlarmId(Short.parseShort(trapRepositoryJson.getAlarmId()));
					nmsTrapRepository.setDescription(trapRepositoryJson.getDescription());
					nmsTrapRepository.setFwdValue(Short.parseShort(trapRepositoryJson.getFwdValue()));
					nmsTrapRepository.setLogMesg(trapRepositoryJson.getLogMsg());
					nmsTrapRepository.setName(trapRepositoryJson.getName());
					nmsTrapRepository.setNeType(Short.parseShort(trapRepositoryJson.getNeType()));
					nmsTrapRepository.setNotification(Short.parseShort(trapRepositoryJson.getNotification()));
					nmsTrapRepository.setSeverity(Short.parseShort(trapRepositoryJson.getSeverity()));
					nmsTrapRepository.setType(Short.parseShort(trapRepositoryJson.getType()));
					nmsTrapRepository.setAudio(Short.parseShort(trapRepositoryJson.getAudio()));
					nmsTrapRepositoryRepo.save(nmsTrapRepository);
					logger.info("TRAP REPOSITORY IS ADDED : " + trapRepositoryJson);
				} else {
					logger.info("TRAP REPOSITORY FOR " + trapRepositoryJson.getName() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + NMS_TRAP_REPOSITORY_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillStaticDashboardFromConfig(StaticDashboardRepo staticDashboardRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(STATIC_DASHBOARD_JSON_FILE);
			StaticDashboardList staticDashboardList = objectMapper.readValue(resource.getInputStream(), StaticDashboardList.class);
			for (StaticDashboard staticDashboard : staticDashboardList.getStaticDashboard()) {
				if (!staticDashboardRepo.existsById(staticDashboard.getDashboardId())) {
					staticDashboardRepo.save(staticDashboard);
					logger.info("STATIC DASHBOARD IS ADDED : " + staticDashboard);
				} else {
					logger.info("STATIC DASHBOARD FOR " + staticDashboard.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + STATIC_DASHBOARD_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillGeoMapFromConfig(GeoMapRepo geoMapRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(GEO_MAP_DATA_JSON_FILE);
			GeoMapList geoMapList = objectMapper.readValue(resource.getInputStream(), GeoMapList.class);
			for (GeoMap geoMap : geoMapList.getGeoMapData()) {
				if (!geoMapRepo.existsById(geoMap.getGeoMapId())) {
					geoMapRepo.save(geoMap);
					logger.info("GEO MAP IS ADDED : " + geoMap);
				} else {
					logger.info("GEO MAP FOR " + geoMap.getDescription().toUpperCase() + " ALREADY EXISTS !!!");
				}
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + GEO_MAP_DATA_JSON_FILE + ": " + e.getMessage(), e);
		}
	}

	private void fillNodeHierarchyFromConfig(TopologyDetailsRepo topologyDetailsRepo) throws IOException {

		try {
			Resource resource = new ClassPathResource(NODE_HIERARCHY_JSON_FILE);
			NodeHierarchyList nodeHierarchyList = objectMapper.readValue(resource.getInputStream(), NodeHierarchyList.class);
			for (TopologyDetails topologyDetails : nodeHierarchyList.getNodeHierarchy()) {
				if (topologyDetailsRepo.existsById(topologyDetails.getNodeId())) {
					topologyDetailsRepo.deleteById(topologyDetails.getNodeId());
				}
				topologyDetails.setUpdatedOn(new Date());
				topologyDetailsRepo.save(topologyDetails);
				logger.info("NODE IS ADDED : " + topologyDetails);
			}
		} catch (IOException e) {
			throw new IOException("Error loading or parsing JSON file " + NODE_HIERARCHY_JSON_FILE + ": " + e.getMessage(), e);
		}
	}
}
