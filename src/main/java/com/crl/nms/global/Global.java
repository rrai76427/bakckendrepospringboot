package com.crl.nms.global;

import com.crl.nms.authModel.AuthenticationResponse;
import com.crl.nms.databases.*;
import com.crl.nms.model.NmsNeDetailModel;
import com.crl.nms.model.SnmpMessageInfo;
import com.crl.nms.model.WebSocketStatusModel;
import com.crl.nms.utility.BeanInfo;
import com.crl.nms.vo.EmsWebUserVO;
import jakarta.websocket.Session;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Sneha Prajapati
 */

public class Global {

    public static boolean DEBUG = true;

    public static NmsLevel nmsLevel;

    public static int CORE_NMS_PORT = 23003;

    public static String CORE_NMS_IP = "";

    public static final ConcurrentHashMap<String, NmsNeDetailModel> neDetailsViewInfo = new ConcurrentHashMap<>();

    public static ConcurrentHashMap<String, BeanInfo.NETypeInfo> neTypeInfoHash_KeyNeName = new ConcurrentHashMap<>();

    public static ConcurrentHashMap<Short, BeanInfo.NETypeInfo> neTypeInfoHash_KeyNeType = new ConcurrentHashMap<>();

    public static ConcurrentHashMap<Integer, String> rsDACInfo = new ConcurrentHashMap<>();

    public static ConcurrentHashMap<Integer, String> topoDetailsViewInfo = new ConcurrentHashMap<>();

    public static ConcurrentHashMap<String, AuthenticationResponse> ip_managertokenresponse = new ConcurrentHashMap<>();

    public static ConcurrentHashMap<String, List<String>> neType_neKey_map = new ConcurrentHashMap<>();

    public static ConcurrentHashMap<String, String> duration_map = new ConcurrentHashMap<>();

    public static List<Integer> nodeList = new ArrayList<>();

    public static List<Short> NeTypeList = new ArrayList<>();

    public static List<Short> faultOpenList = new ArrayList<>();

    public static String KafkaIp;

    public static List<SnmpMessageInfo> snmpInfoList = new ArrayList<>();

    public static Map<String, WebSocketStatusModel> webSocketStatusModelMap_Disconnected = new ConcurrentHashMap<>();

    public static Map<String, Short> deviceIpHealthMap = new ConcurrentHashMap<>();

    public static Map<String, Session> webSocketStatusModelMap_Connected = new ConcurrentHashMap<>();

    public static Map<String, String> accessTokenMap = new ConcurrentHashMap<>();

    public static List<NmsNeDetail> snmpNeDetailList = new ArrayList<>();

    public static Map<String, NmsNeDetail> ip_nmsNeDetail_map = new ConcurrentHashMap<>();

    public static Map<String, NmsNeDetail> neKey_nmsNeDetail_map = new ConcurrentHashMap<>();

    public static Map<String, AlarmSeverityEnum> id_alarmSeverityMap = new ConcurrentHashMap<>();

    public static Map<String, DeviceStatusEnum> id_deviceStatusMap = new ConcurrentHashMap<>();

    public static Map<String, DeviceStatusEnum> description_deviceStatusMap = new ConcurrentHashMap<>();

    public static Map<String, NmsNeTypes> neType_NmsNeType_map = new ConcurrentHashMap<>();

    public static Map<String, EmsWebUserVO> token_user_map = new ConcurrentHashMap<>();

    public static Map<String, ProcessStateEnum> id_processStateMap = new ConcurrentHashMap<>();

    public static Map<String, ProcessStatusEnum> id_processStatusMap = new ConcurrentHashMap<>();

    public static Map<String, LinkStatusEnum> id_linkStatusMap = new ConcurrentHashMap<>();

    //public static Map<String, NodeDefinition> id_NodeDefinition = new ConcurrentHashMap<>();

    public static Map<String, Object> ip_ne_detail_map = new ConcurrentHashMap<>();

    public static Map<String, Object> id_deviceStatusDescriptionMap = new ConcurrentHashMap<>();

    public static Map<String, GeoMapTypeList> id_geomapTypeMap = new ConcurrentHashMap<>();

    public static Map<String, AuthenticationProtocolEnum> id_authentication_map = new ConcurrentHashMap<>();

    public static Map<String, PrivacyProtocolEnum> id_privacy_map = new ConcurrentHashMap<>();

    public static Map<String, NmsPatchInfo> id_patchInfo_map = new ConcurrentHashMap<>();

    public static Map<Integer, TopologyDetails> nodeId_detail_map = new ConcurrentHashMap<>();
}
