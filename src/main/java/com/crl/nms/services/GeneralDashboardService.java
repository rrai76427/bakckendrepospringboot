package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.utility.AppConstant;
import com.crl.nms.utility.AppNmsUtility;
import com.crl.nms.vo.*;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author Sneha Prajapati
 */
@Service
@Transactional
public class GeneralDashboardService {

    @Autowired
    NmsNeTypesRepo neTypesRepo;

    @Autowired
    NmsNeDetailRepo neDetailRepo;

    @Autowired
    TopologyDetailsRepo topologyDetailsRepo;

    @Autowired
    NeConnectivityRepo neRepo;

    @Autowired
    NmsPerfIftableRepo prefRepo;

    @Autowired
    NmsDeviceLinkRepo linkRepo;

    @Autowired
    NmsAlarmsRepo alarmRepo;

    @Autowired
    NmsNeCpuRepo cpuRepo;

    @Autowired
    NmsNeRamRepo ramRepo;

    @Autowired
    NmsNeProcessesRepo processRepo;

    @Autowired
    NmsInfoEventRepo eventRepo;

    @Autowired
    NmsNeHddRepo hddRepo;

    @Autowired
    TopologyGroupRepo topologyGroupRepo;

    @Autowired
    NmsNeProcessesRepo neProcessRepo;

    @Autowired
    EnterpriseRepositoryRepo enterpriseRepo;

    @Autowired
    LinkStatusEnumRepo linkStatusEnumRepo;

    private Date ramLastUpatedDate = null;

    private Date cpuLastUpatedDate = null;

    private static final Logger logger = LoggerFactory.getLogger(GeneralDashboardService.class);

    public List<NeTypeStatusCountVO> getDeviceDownStatusAuto() {

        var neTypeStatusCountList = neDetailRepo.getNeTypeStatusCount();
        List<NeTypeStatusCountVO> neTypeStatusCountVOSlist = new ArrayList<>();
        for (var result : neTypeStatusCountList) {
            NeTypeStatusCountVO neTypeStatusCount = new NeTypeStatusCountVO();
            neTypeStatusCount.setNeType((Short) result.get(0));
            neTypeStatusCount.setNeTypeDesc((String) result.get(1));
            neTypeStatusCount.setNeTypeTotalCount((long) result.get(2));
            neTypeStatusCount.setNeStatusUpCount((long) result.get(3));
            neTypeStatusCount.setNeStatusPartialCount((long) result.get(4));
            neTypeStatusCount.setNeStatusDownCount((long) result.get(5));
            neTypeStatusCountVOSlist.add(neTypeStatusCount);
        }
        return neTypeStatusCountVOSlist;
    }

    private List<Object> addDataToResultList(long total, long val, String neDesc, short neType) {

        String valStr = val <= 0 ? "0" : val + "/" + total;
        return Arrays.asList(neDesc, valStr, neType);
    }

    private List<Short> getNeTypeListFromDB() {

        return neTypesRepo.findAll().stream()
                .map(NmsNeTypes::getNeType)
                .collect(Collectors.toList());
    }

    public List<List<Object>> getDeviceDownStatusAutoNodeDash(String nodeId) {

        List<NmsNeTypes> allNeType = neTypesRepo.findAll();
        List<NmsNeDetail> allNeDetail = neDetailRepo.findAll();
        List<List<Object>> list = new ArrayList<>();
        for (NmsNeTypes neType : allNeType) {
            String neDesc = neType.getNeDesc();
            short neTypeValue = neType.getNeType();
            long total = allNeDetail.stream()
                    .filter(detail -> detail.getNeType().getNeType().equals(neTypeValue) && detail.getNodeId() == Integer.parseInt(nodeId))
                    .count();
            long queryRes = allNeDetail.stream()
                    .filter(detail -> detail.getNeStatus().equals(AppConstant.NOT_HEALTHY) && detail.getNeType().getNeType().equals(neTypeValue) && detail.getNodeId() == Integer.parseInt(nodeId))
                    .count();
            list.add(addDataToResultList(total, queryRes, neDesc, neTypeValue));
        }
        long valOthers = allNeDetail.stream()
                .filter(detail -> detail.getNeStatus().equals(AppConstant.NOT_HEALTHY) && detail.getNodeId() == Integer.parseInt(nodeId) && !getNeTypeListFromDB().contains(detail.getNeType().getNeType()))
                .count();
        long totalOthers = allNeDetail.stream()
                .filter(detail -> detail.getNodeId() == Integer.parseInt(nodeId) && !getNeTypeListFromDB().contains(detail.getNeType().getNeType()))
                .count();
        list.add(addDataToResultList(totalOthers, valOthers, "OTHERS", (short) 0));
        return list;
    }

    public BarChartDownVOList getDeviceStatusBarChart(String neType) {

        List<NmsNeDetail> allNeDetail = neDetailRepo.findAll();
        BarChartDownVOList barObjList = new BarChartDownVOList();
        List<BarChartDownVO> dataListY = new ArrayList<>();
        processStatus(AppConstant.HEALTHY, allNeDetail, neType, "green", dataListY, barObjList);
        processStatus(AppConstant.NOT_HEALTHY, allNeDetail, neType, "red", dataListY, barObjList);
        processStatus(AppConstant.PARTIALLY_HEALTHY, allNeDetail, neType, "coral", dataListY, barObjList);
        return barObjList;
    }

    private void processStatus(Short status, List<NmsNeDetail> allNeDetail, String neType, String color, List<BarChartDownVO> dataListY, BarChartDownVOList barObjList) {

        List<String> dataX = new ArrayList<>();
        List<Long> dataList = new ArrayList<>();
        long val = allNeDetail.stream()
                .filter(detail -> detail.getNeStatus().equals(status) && detail.getNeType().getNeType().equals(Short.parseShort(neType)) && Global.nodeList.contains(detail.getNodeId()))
                .count();
        dataX.add(AppNmsUtility.getStatusStr(status));
        dataList.add(val);
        BarChartDownVO objData = new BarChartDownVO();
        objData.setName(AppNmsUtility.getStatusStr(status));
        objData.setData(dataList);
        objData.setColor(color);
        dataListY.add(objData);
        barObjList.setDataX(dataX);
        barObjList.setDataListY(dataListY);
    }

    public BarChartDownVOList getDeviceStatusBarChartNodeDash(String neType, String nodeId) {

        List<NmsNeDetail> allNeDetail = neDetailRepo.findAll();
        BarChartDownVOList barObjList = new BarChartDownVOList();
        List<BarChartDownVO> dataListY = new ArrayList<>();
        short neTypeShort = Short.parseShort(neType);
        processStatusWithNodeID(AppConstant.HEALTHY, allNeDetail, neTypeShort, Integer.parseInt(nodeId), "green", dataListY, barObjList);
        processStatusWithNodeID(AppConstant.NOT_HEALTHY, allNeDetail, neTypeShort, Integer.parseInt(nodeId), "red", dataListY, barObjList);
        processStatusWithNodeID(AppConstant.PARTIALLY_HEALTHY, allNeDetail, neTypeShort, Integer.parseInt(nodeId), "coral", dataListY, barObjList);
        return barObjList;
    }

    private void processStatusWithNodeID(Short status, List<NmsNeDetail> allNeDetail, short neTypeShort, int nodeId, String color, List<BarChartDownVO> dataListY, BarChartDownVOList barObjList) {

        List<String> dataX = new ArrayList<>();
        List<Long> dataList = new ArrayList<>();
        long val = allNeDetail.stream()
                .filter(detail -> detail.getNeStatus().equals(status) && detail.getNeType().getNeType().equals(neTypeShort) && detail.getNodeId() == nodeId)
                .count();
        dataX.add(AppNmsUtility.getStatusStr(status));
        dataList.add(val);
        BarChartDownVO objData = new BarChartDownVO();
        objData.setName(AppNmsUtility.getStatusStr(status));
        objData.setData(dataList);
        objData.setColor(color);
        dataListY.add(objData);
        barObjList.setDataX(dataX);
        barObjList.setDataListY(dataListY);
    }

    public DeviceDashboardDataVO getDeviceStatusDashByStatus(String neType, String status) {

        List<NmsNeDetail> allNeDetail = neDetailRepo.findAll();
        short statusInt = AppNmsUtility.getStatusInt(status);
        List<DeviceDashboardVO> deviceList = new ArrayList<>();
        allNeDetail.stream()
                .filter(detail -> detail.getNeStatus() == statusInt && detail.getNeType().getNeType().equals(Short.parseShort(neType)) && Global.nodeList.contains(detail.getNodeId()))
                .forEach(detail -> {
                    String loc = "NA";
                    String nodeName = "NA";
                    Optional<TopologyDetails> topologyList = topologyDetailsRepo.findById(detail.getNodeId());
                    if (topologyList.isPresent()) {
                        TopologyDetails topologyDetail = topologyList.get();
                        loc = topologyDetail.getLocation();
                        nodeName = topologyDetail.getNodeName();
                    }
                    DeviceDashboardVO devObj = new DeviceDashboardVO();
                    devObj.setNodename(nodeName + " " + loc);
                    devObj.setDeviceName(detail.getNeDesc());
                    devObj.setDeviceIp(detail.getNeIp());
                    devObj.setDeviceType(detail.getNeType().getNeType() + "");
                    devObj.setDeviceTypeStr(detail.getNeDesc());
                    devObj.setDeviceStatusStr(AppNmsUtility.getStatusStr(detail.getNeStatus()));
                    devObj.setDeviceStatusClr(AppNmsUtility.getStatusColor(detail.getNeStatus()));
                    devObj.setNekey(detail.getNekey());
                    deviceList.add(devObj);
                });
        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        deviceData.setData(deviceList);
        return deviceData;
    }

    public BarChartDownVOList getDeviceDownDetailedChartOthers() {

        List<NmsNeDetail> allNeDetail = neDetailRepo.findAll();
        List<Short> neTypeDBList = getNeTypeListFromDB();
        BarChartDownVOList barObjList = new BarChartDownVOList();
        List<String> dataX = Arrays.asList(AppNmsUtility.getStatusStr(AppConstant.HEALTHY),
                AppNmsUtility.getStatusStr(AppConstant.NOT_HEALTHY),
                AppNmsUtility.getStatusStr(AppConstant.PARTIALLY_HEALTHY));
        List<Long> dataListY = Arrays.asList(0L, 0L, 0L);
        allNeDetail.stream()
                .filter(detail -> Global.nodeList.contains(detail.getNodeId()))
                .filter(detail -> !neTypeDBList.contains(detail.getNeType().getNeType()))
                .forEach(detail -> {
                    int status = detail.getNeStatus();
                    if (status == AppConstant.HEALTHY) {
                        dataListY.set(0, dataListY.get(0) + 1);
                    } else if (status == AppConstant.NOT_HEALTHY) {
                        dataListY.set(1, dataListY.get(1) + 1);
                    } else if (status == AppConstant.PARTIALLY_HEALTHY) {
                        dataListY.set(2, dataListY.get(2) + 1);
                    }
                });
        List<BarChartDownVO> dataList = IntStream.range(0, dataX.size())
                .mapToObj(i -> {
                    BarChartDownVO objData = new BarChartDownVO();
                    objData.setName(dataX.get(i));
                    objData.setData(Collections.singletonList(dataListY.get(i)));
                    objData.setColor(i == 0 ? "green" : (i == 1 ? "red" : "coral"));
                    return objData;
                })
                .collect(Collectors.toList());
        barObjList.setDataX(dataX);
        barObjList.setDataListY(dataList);
        return barObjList;
    }

    public DeviceDashboardDataVO getDeviceStatusDashOthers(String status) {

        List<NmsNeDetail> allNeDetail = neDetailRepo.findAll();
        short statusInt = AppNmsUtility.getStatusInt(status);
        List<DeviceDashboardVO> deviceList = allNeDetail.stream()
                .filter(neDetail ->
                        neDetail.getNeStatus() == statusInt &&
                                !getNeTypeListFromDB().contains(neDetail.getNeType().getNeType()) &&
                                Global.nodeList.contains(neDetail.getNodeId())
                )
                .map(neDetail -> {
                    String loc = "";
                    String nodeName = "NA";
                    Optional<TopologyDetails> topologyList = topologyDetailsRepo.findById(neDetail.getNodeId());
                    if (topologyList.isPresent()) {
                        TopologyDetails topologyDetail = topologyList.get();
                        loc = topologyDetail.getLocation();
                        nodeName = topologyDetail.getNodeName();
                    }
                    DeviceDashboardVO devObj = new DeviceDashboardVO();
                    devObj.setNodename(nodeName + " " + loc);
                    devObj.setDeviceName(neDetail.getNeDesc());
                    devObj.setDeviceIp(neDetail.getNeIp());
                    devObj.setDeviceType(neDetail.getNeType() + "");
                    devObj.setDeviceTypeStr(AppNmsUtility.getDeviceTypeStr(neDetail.getNeType().getNeType()));
                    devObj.setDeviceStatusStr(AppNmsUtility.getStatusStr(neDetail.getNeStatus()));
                    devObj.setDeviceStatusClr(AppNmsUtility.getStatusColor(neDetail.getNeStatus()));
                    devObj.setNekey(neDetail.getNekey());
                    return devObj;
                })
                .collect(Collectors.toList());
        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        deviceData.setData(deviceList);
        return deviceData;
    }

    public Map<String, String> getNodeId() {

        List<TopologyDetails> allTopology = topologyDetailsRepo.findAll();
        Map<String, String> mapList = new LinkedHashMap<>();
        for (TopologyDetails topologyDetails : allTopology) {
            mapList.put(topologyDetails.getNodeId().toString(), topologyDetails.getNodeName());
        }
        return mapList;
    }

    public String checkSwitchNeKey(String destNeKey, String destPort) {

        List<NeConnectivity> allNe = neRepo.findAll();
        String validStr = AppConstant.SWITCHPORT + "";
        for (NeConnectivity neConnectivity : allNe) {
            if (neConnectivity.getNeConnectivityPK().getDestNekey().equals(destNeKey) && neConnectivity.getNeConnectivityPK().getDestPort() != Long.parseLong(destPort)) {
                return validStr;
            }
        }
        return "2";
    }

    public Map<String, String> getDevicePorts(String neKey) {
        List<NeConnectivity> allNe = neRepo.findAll();
        List<NeConnectivity> cntL = new ArrayList<>();
        List<NmsPerfIftable> allPref = prefRepo.findAll();
        List<NmsPerfIftable> lst = new ArrayList<>();
        Map<String, String> mapList = new LinkedHashMap<>();
        for (NeConnectivity neConnectivity : allNe) {
            if (neConnectivity.getNeConnectivityPK().getSrcNekey().equals(neKey)) {
                cntL.add(neConnectivity);
            }
        }
        List<Integer> cntyList = new ArrayList<>();
        if (!cntL.isEmpty()) {
            for (NeConnectivity neConnectivity : cntL) {
                Integer in = Integer.parseInt(neConnectivity.getNeConnectivityPK().getSrcPort() + "");
                cntyList.add(in);
            }
            for (NmsPerfIftable nmsPerfIftable : allPref) {
                if (!cntyList.contains(nmsPerfIftable.getNmsPerfIftablePK().getIfindex())) {
                    lst.add(nmsPerfIftable);
                }
            }
            for (NmsPerfIftable nmsPerfIftable : lst) {
                mapList.put(nmsPerfIftable.getNmsPerfIftablePK().getIfindex() + "", nmsPerfIftable.getIfdescr());
            }
        } else {
            for (NmsPerfIftable nmsPerfIftable : allPref) {
                if (nmsPerfIftable.getNmsPerfIftablePK().getNekey().equals(neKey)) {
                    lst.add(nmsPerfIftable);
                }
            }
            for (NmsPerfIftable nmsPerfIftable : lst) {
                mapList.put(nmsPerfIftable.getNmsPerfIftablePK().getIfindex() + "", nmsPerfIftable.getNmsPerfIftablePK().getIfindex() + "");
            }
        }
        return mapList;
    }

    public DeviceDashboardDataVO getDeviceListDash() {
        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        List<NmsNeDetail> lst = neDetailRepo.findAll();
        List<DeviceDashboardVO> deviceList = new ArrayList<>();
        for (NmsNeDetail dbObj : lst) {
            NmsNeTypes nmsNeType;
            nmsNeType = dbObj.getNeType();
            DeviceDashboardVO devObj = new DeviceDashboardVO();
            devObj.setDeviceName(dbObj.getNeDesc());
            devObj.setDeviceIp(dbObj.getNeIp());
            devObj.setDeviceType(dbObj.getNeType() + "");
            devObj.setDeviceTypeStr(AppNmsUtility.getDeviceTypeStr(nmsNeType.getNeType()));
            devObj.setDeviceStatusStr(AppNmsUtility.getStatusStr(dbObj.getNeStatus()));
            devObj.setDeviceStatusClr(AppNmsUtility.getStatusColor(dbObj.getNeStatus()));
            devObj.setNekey(dbObj.getNekey());
            deviceList.add(devObj);
        }
        deviceData.setData(deviceList);
        return deviceData;
    }

    public DeviceDashboardDataVO getDeviceListNodeDashByNeType(String neType, String nodeId) {
        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        List<NmsNeDetail> allNe = neDetailRepo.findAll();
        List<NmsNeDetail> lst = new ArrayList<>();
        List<NmsDeviceLink> allLink = linkRepo.findAll();
        List<NmsDeviceLink> linkList = new ArrayList<>();
        for (NmsNeDetail nmsNeDetail : allNe) {
            if (nmsNeDetail.getNeType().getNeType() == Short.parseShort(neType) && nmsNeDetail.getNodeId() == Integer.parseInt(nodeId)) {
                lst.add(nmsNeDetail);
            }
        }
        List<DeviceDashboardVO> deviceList = new ArrayList<>();
        for (NmsNeDetail dbObj : lst) {
            DeviceDashboardVO devObj = new DeviceDashboardVO();
            NmsNeTypes nmsNeType;
            nmsNeType = dbObj.getNeType();
            short neType1 = nmsNeType.getNeType();
            String loc = "";
            String nodeName = "NA";
            Optional<TopologyDetails> topologyDetail = topologyDetailsRepo.findById(dbObj.getNodeId());
            if (topologyDetail.isPresent()) {
                loc = topologyDetail.get().getLocation();
                nodeName = topologyDetail.get().getNodeName();
            }
            if (nmsNeType.getNeType() == AppConstant.VM) {
                for (NmsDeviceLink nmsDeviceLink : allLink) {
                    if (nmsDeviceLink.getNmsNeDetail().getNekey().equals(dbObj.getNekey())) {
                        linkList.add(nmsDeviceLink);
                    }
                }
                for (NmsDeviceLink dbList : linkList) {

                    devObj.setEmsLink(dbList.getDeviceLink());
                }
            } else {
                devObj.setEmsLink("");
            }
            logger.info("location " + loc);
            devObj.setDeviceName(dbObj.getNeDesc());
            devObj.setNodename(nodeName + " " + loc);
            devObj.setDeviceIp(dbObj.getNeIp());
            devObj.setDeviceType(neType1 + "");
            devObj.setDeviceTypeStr(AppNmsUtility.getDeviceTypeStr(neType1));
            devObj.setDeviceStatusStr(AppNmsUtility.getStatusStr(dbObj.getNeStatus()));
            devObj.setDeviceStatusClr(AppNmsUtility.getStatusColor(dbObj.getNeStatus()));
            devObj.setNekey(dbObj.getNekey());
            deviceList.add(devObj);
        }
        deviceData.setData(deviceList);
        deviceData.setTotalCount(String.valueOf(deviceList.size()));
        return deviceData;
    }


    public List<DonutChartVO> getDeviceDownChart() {

        List<NmsNeDetail> allNe = neDetailRepo.findByneStatus(AppConstant.NOT_HEALTHY);
        List<DonutChartVO> chartDataList = new ArrayList<>();
        Map<Short, Integer> mapList = new HashMap<>();
        int val;
        for (NmsNeDetail nmsNeDetail : allNe) {
            if (mapList.containsKey(nmsNeDetail.getNeType().getNeType())) {
                val = mapList.get(nmsNeDetail.getNeType().getNeType());
                val = val + 1;
                mapList.replace(nmsNeDetail.getNeType().getNeType(), val);
            } else {
                mapList.put(nmsNeDetail.getNeType().getNeType(), 0);
            }
        }
        logger.info("$$$$$$$$$$$$$$$$ getDeviceDownChart size = " + mapList.size());
        for (Map.Entry<Short, Integer> entry : mapList.entrySet()) {
            short neType = entry.getKey();
            DonutChartVO chartObj = new DonutChartVO();
            switch (neType) {
                case AppConstant.SERVER:
                    chartObj.setColor(AppConstant.RED_COLOR);
                    chartObj.setLabel("SERVER");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.WORKSTATION:
                    chartObj.setColor(AppConstant.YELLOW_COLOR);
                    chartObj.setLabel("WORKSTATION");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.CAMERA:
                    chartObj.setColor(AppConstant.BLUE_COLOR);
                    chartObj.setLabel("CAMERA");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.PTZCAMERA:
                    chartObj.setColor(AppConstant.MAGENTA_COLOR);
                    chartObj.setLabel("PTZCAMERA");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.RADAR:
                    chartObj.setColor(AppConstant.ORANGE_COLOR);
                    chartObj.setLabel("RADAR");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.ESPF:
                    chartObj.setColor(AppConstant.LIGHT_MAGENTA_COLOR);
                    chartObj.setLabel("ESPF");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.UVDS_DIDS_FFT:
                    chartObj.setColor(AppConstant.GREY_COLOR);
                    chartObj.setLabel("UVDS_DIDS_FFT");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.UPS:
                    chartObj.setColor(AppConstant.BLACK_COLOR);
                    chartObj.setLabel("UPS");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.ROUTER:
                    chartObj.setColor(AppConstant.BROWN_COLOR);
                    chartObj.setLabel("ROUTER");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.SWITCH:
                    chartObj.setColor(AppConstant.PALE_COLOR);
                    chartObj.setLabel("SWITCH");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.VM:
                    chartObj.setColor(AppConstant.CYAN_COLOR);
                    chartObj.setLabel("VM");
                    chartObj.setValue((long) entry.getValue());
                    break;
                case AppConstant.GPS:
                    chartObj.setColor(AppConstant.PINK_COLOR);
                    chartObj.setLabel("GPS");
                    chartObj.setValue((long) entry.getValue());
                    break;
            }
            chartDataList.add(chartObj);
        }
        return chartDataList;
    }

    public List<List<Object>> getDeviceDownDonut() {

        List<NmsNeDetail> allNeDetail = neDetailRepo.findByNodeIdIn(Global.nodeList);
        List<Short> statusList = Arrays.asList(AppConstant.NOT_HEALTHY, AppConstant.PARTIALLY_HEALTHY, AppConstant.HEALTHY);
        Map<Short, Long> statusCountMap = new HashMap<>();
        for (NmsNeDetail neDetail : allNeDetail) {
            if (statusList.contains(neDetail.getNeStatus())) {
                statusCountMap.put(neDetail.getNeStatus(), statusCountMap.getOrDefault(neDetail.getNeStatus(), 0L) + 1);
            }
        }
        List<List<Object>> list = new ArrayList<>();
        for (Map.Entry<Short, Long> entry : statusCountMap.entrySet()) {
            List<Object> usageObj = new ArrayList<>();
            short neStatus = entry.getKey();
            switch (neStatus) {
                case AppConstant.NOT_HEALTHY:
                    usageObj.add("DOWN");
                    break;
                case AppConstant.PARTIALLY_HEALTHY:
                    usageObj.add("PARTIALLY_HEALTHY");
                    break;
                case AppConstant.HEALTHY:
                    usageObj.add("HEALTHY");
                    break;
            }
            usageObj.add(entry.getValue());
            list.add(usageObj);
        }
        return list;
    }

    public List<List<Object>> getNodeStatusDonut() {
        List<TopologyDetails> allTopology = topologyDetailsRepo.findAll();
        List<Short> statusList = Arrays.asList(AppConstant.NOT_HEALTHY, AppConstant.PARTIALLY_HEALTHY, AppConstant.HEALTHY);
        Map<Short, Long> statusCountMap = new HashMap<>();
        for (TopologyDetails topology : allTopology) {
            if (Global.nodeList.contains(topology.getNodeId()) && statusList.contains(topology.getNodeState())) {
                statusCountMap.put(topology.getNodeState(), statusCountMap.getOrDefault(topology.getNodeState(), 0L) + 1);
            }
        }
        List<List<Object>> list = new ArrayList<>();
        for (short nodeStatus : statusList) {
            List<Object> usageObj = new ArrayList<>();
            switch (nodeStatus) {
                case AppConstant.NOT_HEALTHY:
                    usageObj.add("DOWN");
                    break;
                case AppConstant.PARTIALLY_HEALTHY:
                    usageObj.add("PARTIALLY_HEALTHY");
                    break;
                case AppConstant.HEALTHY:
                    usageObj.add("HEALTHY");
                    break;
            }
            usageObj.add(statusCountMap.getOrDefault(nodeStatus, 0L));
            list.add(usageObj);
        }
        return list;
    }


    public List<float[]> getCpuUtilGraph(String neKey) {
        List<float[]> graphDataSet = new ArrayList<>();
        List<NmsNeCpu> cpuList = cpuRepo.findBynekeyNekey(neKey);
        for (NmsNeCpu nmsNeCpu : cpuList) {
            float[] dataXY = new float[2];
            BigDecimal cpuPercent = nmsNeCpu.getCpuPercentusage();
            dataXY[1] = cpuPercent.floatValue();
            Date updateTimeDB = nmsNeCpu.getNmsNeCpuPK().getUpdatetime();
            long updateTime = updateTimeDB.getTime();
            dataXY[0] = (float) updateTime;
            graphDataSet.add(dataXY);
        }
        return graphDataSet;
    }

    public List<float[]> getRamUtilGraph(String neKey) {
        List<float[]> graphDataSet = new ArrayList<>();
        List<NmsNeRam> ramList = ramRepo.findByNmsNeRamPKNekey(neKey);
        for (NmsNeRam ram : ramList) {
            float[] dataXY = new float[2];
            BigDecimal ramPercent = ram.getRamPercentusage();
            dataXY[1] = ramPercent.floatValue();
            Date updateTimeDB = ram.getNmsNeRamPK().getUpdatetime();
            long updateTime = updateTimeDB.getTime();
            dataXY[0] = (float) updateTime;
            graphDataSet.add(dataXY);
        }
        return graphDataSet;
    }


    public DashToolTipVO getDeviceToolTip(String Id) {
        List<Short> faultList = new ArrayList<>();
        faultList.add(AppConstant.FAULT_OPEN);
        faultList.add(AppConstant.FAULT_AUTO_ESCLATION);
        faultList.add(AppConstant.FAULT_MANUAL_ESCLATION);
        List<NmsAlarms> allAlarm = alarmRepo.findAll();
        Map<Short, Integer> mapList = new HashMap<>();
        int val;
        for (NmsAlarms nmsAlarms : allAlarm) {
            if (faultList.contains(nmsAlarms.getFaultStatus()) && nmsAlarms.getNekey().equals(Id)) {
                if (mapList.containsKey(nmsAlarms.getSeverity())) {
                    val = mapList.get(nmsAlarms.getSeverity());
                    val = val + 1;
                    mapList.replace(nmsAlarms.getSeverity(), val);
                } else {
                    mapList.put(nmsAlarms.getSeverity(), 0);
                }
            }
        }
        DashToolTipVO dashObj = new DashToolTipVO();
        dashObj.setCriticalCnt("0");
        dashObj.setNonCriticalCnt("0");
        dashObj.setInformCnt("0");
        NmsNeDetailModel neObj = Global.neDetailsViewInfo.get(Id);
        if (neObj != null) {
            dashObj.setNeName(neObj.getNeDesc());
            dashObj.setNeIp(neObj.getNeIp());
        }
        for (Map.Entry<Short, Integer> entry : mapList.entrySet()) {
            short severity = entry.getKey();
            switch (severity) {
                case AppConstant.CRITICAL:
                    dashObj.setCriticalCnt((long) entry.getValue() + "");

                    break;
                case AppConstant.MINOR:
                    dashObj.setNonCriticalCnt((long) entry.getValue() + "");
                    break;
                case AppConstant.INFORMATIVE:
                    dashObj.setInformCnt((long) entry.getValue() + "");
                    break;
            }
        }
        return dashObj;
    }

    public StackChartDataVO getTop10CpuUtil() {

        List<NmsNeCpu> allCpu = cpuRepo.findAll();
        List<String> distinctLst = new ArrayList<>();
        for (NmsNeCpu nmsNeCpu : allCpu) {
            if (Global.nodeList.contains(nmsNeCpu.getNekey().getNodeId()) &&
                    !distinctLst.contains(nmsNeCpu.getNekey().getNekey())) {
                distinctLst.add(nmsNeCpu.getNekey().getNekey());
            }
        }
        StackChartDataVO stackObjList = new StackChartDataVO();
        List<String> dataX = new ArrayList<>();
        List<StackChartVO> dataListY = new ArrayList<>();
        BigDecimal bd = new BigDecimal(100);
        for (String neKey : distinctLst) {
            List<NmsNeCpu> lst = new ArrayList<>();
            for (NmsNeCpu nmsNeCpu : allCpu) {
                if (neKey.equals(nmsNeCpu.getNekey().getNekey())) {
                    lst.add(nmsNeCpu);
                }
            }
            for (int j = 0; j < Math.min(10, lst.size()); j++) {
                NmsNeCpu cpuDbObj = lst.get(j);
                BigDecimal used = cpuDbObj.getCpuPercentusage();
                BigDecimal free = bd.subtract(used);
                NmsNeDetailModel neObj = Global.neDetailsViewInfo.get(cpuDbObj.getNekey().getNekey());
                String d = cpuDbObj.getNmsNeCpuPK().getUpdatetime().toString();
                String finalTime = d.split("\\.")[0];
                if (neObj != null) {
                    dataX.add(neObj.getNeDesc());
                    String color = AppNmsUtility.getStatusColor(Short.parseShort(neObj.getNeStatus()));
                    String ip = neObj.getNeDesc() + "(" + neObj.getNeIp() + ")";
                    StackHighChart stackObj1 = new StackHighChart();
                    stackObj1.setY(used);
                    stackObj1.setColor(color);
                    stackObj1.setIp(ip);
                    stackObj1.setTime(finalTime);
                    StackHighChart stackObj2 = new StackHighChart();
                    stackObj2.setY(free);
                    stackObj2.setColor("whitesmoke");
                    stackObj2.setIp(ip);
                    stackObj2.setTime("");
                    List<StackHighChart> finalData1 = new ArrayList<>();
                    List<StackHighChart> finalData2 = new ArrayList<>();
                    finalData1.add(stackObj2);
                    finalData2.add(stackObj1);
                    StackChartVO Obj1 = new StackChartVO();
                    Obj1.setIndex(1);
                    Obj1.setData(finalData1);
                    StackChartVO Obj2 = new StackChartVO();
                    Obj2.setIndex(2);
                    Obj2.setData(finalData2);
                    dataListY.add(Obj2);
                    dataListY.add(Obj1);
                }
            }
        }
        stackObjList.setDataX(dataX);
        stackObjList.setDataListY(dataListY);
        return stackObjList;
    }


    public StackChartDataVO getTop10RamUtil() {
        List<NmsNeRam> allRam = ramRepo.findAll();
        List<String> distinctLst = new ArrayList<>();
        for (NmsNeRam ram : allRam) {
            if (Global.nodeList.contains(ram.getNmsNeDetail().getNodeId()) && !distinctLst.contains(ram.getNmsNeRamPK().getNekey())) {
                distinctLst.add(ram.getNmsNeRamPK().getNekey());
            }
        }
        StackChartDataVO stackObjList = new StackChartDataVO();
        List<String> dataX = new ArrayList<>();
        List<StackChartVO> dataListY = new ArrayList<>();
        for (String neKey : distinctLst) {
            List<NmsNeRam> lst = new ArrayList<>();
            for (NmsNeRam ram : allRam) {
                if (neKey.equals(ram.getNmsNeRamPK().getNekey())) {
                    lst.add(ram);
                }
            }
            for (int j = 0; j < Math.min(10, lst.size()); j++) {
                NmsNeRam cpuDbObj = lst.get(j);
                BigDecimal used = cpuDbObj.getRamPercentusage();
                BigDecimal free = new BigDecimal(100).subtract(used);
                String d = cpuDbObj.getNmsNeRamPK().getUpdatetime().toString();
                String finalTime = d.split("\\.")[0];
                NmsNeDetailModel neObj = Global.neDetailsViewInfo.get(cpuDbObj.getNmsNeRamPK().getNekey());
                if (neObj != null) {
                    dataX.add(neObj.getNeDesc());
                    String color = AppNmsUtility.getStatusColor(Short.parseShort(neObj.getNeStatus()));
                    String ip = neObj.getNeDesc() + "(" + neObj.getNeIp() + ")";
                    StackHighChart stackObj1 = new StackHighChart();
                    stackObj1.setY(used);
                    stackObj1.setColor(color);
                    stackObj1.setIp(ip);
                    stackObj1.setTime(finalTime);
                    StackHighChart stackObj2 = new StackHighChart();
                    stackObj2.setY(free);
                    stackObj2.setColor("whitesmoke");
                    stackObj2.setIp(ip);
                    stackObj2.setTime("");
                    dataListY.add(new StackChartVO());
                    dataListY.get(dataListY.size() - 1).setIndex(2);
                    dataListY.get(dataListY.size() - 1).setData(List.of(stackObj1));
                    dataListY.add(new StackChartVO());
                    dataListY.get(dataListY.size() - 1).setIndex(1);
                    dataListY.get(dataListY.size() - 1).setData(List.of(stackObj2));
                }
            }
        }
        stackObjList.setDataX(dataX);
        stackObjList.setDataListY(dataListY);
        return stackObjList;
    }


    public DashboardDataVO getTop10DeviceDown() {
        DashboardDataVO dashList = new DashboardDataVO();
        List<DashboardVO> Records = new ArrayList<>();
        Map<Short, Integer> mapList = new HashMap<>();
        List<NmsNeDetail> allNe = neDetailRepo.findAll();
        int val;
        for (NmsNeDetail nmsNeDetail : allNe) {
            if (nmsNeDetail.getNeStatus().equals(AppConstant.NOT_HEALTHY) && Global.nodeList.contains(nmsNeDetail.getNodeId())) {
                if (mapList.containsKey(nmsNeDetail.getNeType().getNeType())) {
                    val = mapList.get(nmsNeDetail.getNeType().getNeType());
                    val = val + 1;
                    mapList.replace(nmsNeDetail.getNeType().getNeType(), val);
                } else {
                    mapList.put(nmsNeDetail.getNeType().getNeType(), 1);
                }
            }
        }
        for (Map.Entry<Short, Integer> entry : mapList.entrySet()) {
            DashboardVO dashObj = new DashboardVO();
            dashObj.setNeTypeStr(AppNmsUtility.getDeviceTypeStr(entry.getKey()));
            dashObj.setDownCnt((long) entry.getValue() + "");
            Records.add(dashObj);
        }
        dashList.setResult("OK");
        dashList.setRecords(Records);
        return dashList;
    }

    public List<List<Object>> getTop10AppDown() {

        List<Object> usageObj;
        List<List<Object>> list = new ArrayList<>();
        Map<String, Integer> mapList = new HashMap<>();
        List<NmsNeProcesses> allProcess = processRepo.findAll();
        int val;
        for (NmsNeProcesses process : allProcess) {
            if (process.getProcstatus().equals(AppConstant.DOWN) && Global.nodeList.contains(process.getNmsNeDetail().getNodeId())) {
                if (mapList.containsKey(process.getNmsNeProcessesPK().getProcname())) {
                    val = mapList.get(process.getNmsNeProcessesPK().getProcname());
                    val = val + 1;
                    mapList.replace(process.getNmsNeProcessesPK().getProcname(), val);
                } else {
                    mapList.put(process.getNmsNeProcessesPK().getProcname(), 1);
                }
            }
        }
        for (Map.Entry<String, Integer> entry : mapList.entrySet()) {
            usageObj = new ArrayList<>();
            usageObj.add(entry.getKey());
            usageObj.add((long) entry.getValue());
            list.add(usageObj);
        }
        return list;
    }


    public InformativeViewDataVO getInformativeAlerts(String neKey) {

        List<InformativeViewVO> alarmInfoList = new ArrayList<>();
        InformativeViewDataVO alarmObj = new InformativeViewDataVO();
        List<NmsInfoEvents> infoAlarms = eventRepo.findBynekey(neKey);
        for (NmsInfoEvents infoAlarm : infoAlarms) {
            InformativeViewVO obj = new InformativeViewVO();
            obj.setAlarmDesc(infoAlarm.getActivityDesc());
            obj.setRecvDateTime(infoAlarm.getNmsInfoEventsPK().getRecvDatetime().toString() + " ");
            obj.setUser(infoAlarm.getFirstname() + " " + infoAlarm.getLastname());
            obj.setNeKey(neKey);
            alarmInfoList.add(obj);
        }
        alarmObj.setData(alarmInfoList);
        return alarmObj;
    }


    public InfoVO getISSnmpStatusByType(String neType, String neKey) {

        InfoVO obj = new InfoVO();
        Optional<NmsNeDetail> lst = neDetailRepo.findById(neKey);
        if (lst.isPresent()) {
            if (lst.get().getSnmpProfileStatus() == AppConstant.SNMP_STATUS_SET || lst.get().getSnmpProfileStatus() == AppConstant.SNMP_STATUS_DEFAULT) {
                obj.setValue(lst.get().getSnmpProfileStatus() + "");
            } else {
                obj.setValue("2");
            }
        }
        return obj;
    }

    public void addLinkSubmit(AddLink object) {

        Optional<NmsNeDetail> lst = neDetailRepo.findById(object.getDestNeKey());
        if (lst.isPresent()) {
            NeConnectivity nConnect = new NeConnectivity();
            NeConnectivityPK nPk = new NeConnectivityPK();
            nPk.setDestNekey(object.getDestNeKey());
            nPk.setSrcNekey(object.getSrcnekey());
            nPk.setSrcPort(Long.parseLong(object.getDeviceport()));
            nPk.setDestPort(Long.parseLong(object.getDestPort()));
            nConnect.setNeConnectivityPK(nPk);
            nConnect.setSrcNeip(object.getSrcIp());
            nConnect.setDestNeip(lst.get().getNeIp());
            nConnect.setUpdatedBy(object.userName);
            nConnect.setLinkstatus(AppConstant.ACTIVE);
            nConnect.setSrcNodeid(Global.nmsLevel.getNmsLevelPK().getNodeId() + "");
            nConnect.setDestNodeid(Global.nmsLevel.getNmsLevelPK().getNodeId() + "");
            nConnect.setUpdatedOn(AppNmsUtility.returnCurrUtilDate_Sec());
            neRepo.save(nConnect);
        }
    }

    public Map<String, String> getDestDevicePorts(String destNeKey) {

        Map<String, String> mapList = new LinkedHashMap<>();
        List<NmsPerfIftable> lst = new ArrayList<>();
        List<NmsPerfIftable> allNmsPref = prefRepo.findAll();
        List<NeConnectivity> cntL = neRepo.findByneConnectivityPKDestNekey(destNeKey);
        List<Integer> cntyList = new ArrayList<>();
        if (!cntL.isEmpty()) {
            for (NeConnectivity neConnectivity : cntL) {
                Integer in = Integer.parseInt(neConnectivity.getNeConnectivityPK().getDestPort() + "");
                cntyList.add(in);
            }
            for (NmsPerfIftable nmsPerfIftable : allNmsPref) {
                if (nmsPerfIftable.getNmsPerfIftablePK().getNekey().equals(destNeKey) && !cntyList.contains(nmsPerfIftable.getNmsPerfIftablePK().getIfindex())) {
                    lst.add(nmsPerfIftable);
                }
            }
            for (NmsPerfIftable nmsPerfIftable : lst) {
                mapList.put(nmsPerfIftable.getNmsPerfIftablePK().getIfindex() + "", nmsPerfIftable.getIfdescr());
            }
        } else {
            for (NmsPerfIftable nmsPerfIftable : allNmsPref) {
                if (nmsPerfIftable.getNmsPerfIftablePK().getNekey().equals(destNeKey)) {
                    lst.add(nmsPerfIftable);
                }
            }
            for (NmsPerfIftable nmsPerfIftable : lst) {
                mapList.put(nmsPerfIftable.getNmsPerfIftablePK().getIfindex() + "", nmsPerfIftable.getIfdescr());
            }
        }
        return mapList;
    }

    public DeviceDashboardDataVO getDeviceListOthersDash() {
        AppNmsUtility.initNeTypeList();
        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        List<Short> neTypesDBList = getNeTypeListFromDB();
        List<NmsNeDetail> allDetail = neDetailRepo.findAll();
        List<NmsNeDetail> lst = new ArrayList<>();
        for (NmsNeDetail nmsNeDetail : allDetail) {
            if (!neTypesDBList.contains(nmsNeDetail.getNeType().getNeType()) && Global.nodeList.contains(nmsNeDetail.getNodeId())) {
                lst.add(nmsNeDetail);
            }
        }
        List<DeviceDashboardVO> deviceList = new ArrayList<>();
        for (NmsNeDetail dbObj : lst) {
            DeviceDashboardVO devObj = new DeviceDashboardVO();
            if (dbObj.getNeType().getNeType() == AppConstant.VM) {
                List<NmsDeviceLink> linkList = linkRepo.findBynmsNeDetailNekey(dbObj.getNekey());
                for (NmsDeviceLink dbList : linkList) {
                    devObj.setEmsLink(dbList.getDeviceLink());
                }
            } else {
                devObj.setEmsLink("");
            }
            devObj.setDeviceName(dbObj.getNeDesc());
            devObj.setDeviceIp(dbObj.getNeIp());
            devObj.setDeviceType(dbObj.getNeType() + "");
            devObj.setDeviceTypeStr(AppNmsUtility.getDeviceTypeStr(dbObj.getNeType().getNeType()));
            devObj.setDeviceStatusStr(AppNmsUtility.getStatusStr(dbObj.getNeStatus()));
            devObj.setDeviceStatusClr(AppNmsUtility.getStatusColor(dbObj.getNeStatus()));
            devObj.setNekey(dbObj.getNekey());
            deviceList.add(devObj);
        }
        deviceData.setData(deviceList);
        return deviceData;
    }


    public NodeHealthDataVO getNodeStatusDetailsByHealth(String type) {

        List<NodeHealthVO> alarmList = new ArrayList<>();
        NodeHealthDataVO mainObject = new NodeHealthDataVO();
        logger.info("type ------------- " + type);
        short severity = 0;
        switch (type) {
            case AppConstant.HEALTHY_STR:
                severity = 1;
                break;
            case AppConstant.PARTIALLY_HEALTHY_STR:
                severity = 2;
                break;
            case AppConstant.NOT_HEALTHY_STR:
                severity = 3;
                break;
            default:
                break;
        }
        List<TopologyDetails> allTopology = topologyDetailsRepo.findAll();
        List<TopologyDetails> dbList = new ArrayList<>();
        for (TopologyDetails topologyDetails : allTopology) {
            if (topologyDetails.getNodeState().equals(severity) && Global.nodeList.contains(topologyDetails.getNodeId())) {
                dbList.add(topologyDetails);
            }
        }
        dbList.sort(Comparator.comparing(TopologyDetails::getUpdatedOn).reversed());
        for (int i = 0; i < dbList.size(); i++) {
            NodeHealthVO healthObj = new NodeHealthVO();
            healthObj.setNodeIdStr(dbList.get(i).getNodeName() + " " + dbList.get(i).getLocation());
            healthObj.setUpdatedDateTime(dbList.get(i).getUpdatedOn().toString());
            healthObj.setHealthStr(type);
            healthObj.setNodeId(dbList.get(i).getNodeId() + "");
            switch (severity) {
                case 1:
                    healthObj.setHealthColorStr("green");
                    break;
                case 2:
                    healthObj.setHealthColorStr("coral");
                    break;
                case 3:
                    healthObj.setHealthColorStr("red");
                    break;
                default:
                    break;
            }
            healthObj.setDt_RowId(i + 1 + "");
            alarmList.add(healthObj);
        }
        mainObject.setData(alarmList);
        return mainObject;
    }


    public DeviceDashboardDataVO getDeviceListDashByNeTypeByStatus(String neType) {

        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        List<NmsNeDetail> allDetail = neDetailRepo.findAll();
        List<NmsNeDetail> lst = new ArrayList<>();
        for (NmsNeDetail nmsNeDetail : allDetail) {
            if (nmsNeDetail.getNeType().getNeType().equals(Short.parseShort(neType)) && nmsNeDetail.getNeStatus().equals(AppConstant.NOT_HEALTHY)) {
                lst.add(nmsNeDetail);
            }
        }
        List<DeviceDashboardVO> deviceList = getDeviceDashboardVOS(lst);
        deviceData.setData(deviceList);
        return deviceData;
    }

    private static List<DeviceDashboardVO> getDeviceDashboardVOS(List<NmsNeDetail> lst) {
        List<DeviceDashboardVO> deviceList = new ArrayList<>();
        for (NmsNeDetail dbObj : lst) {
            NmsNeTypes nmsNeType;
            nmsNeType = dbObj.getNeType();
            DeviceDashboardVO devObj = new DeviceDashboardVO();
            devObj.setDeviceName(dbObj.getNeDesc());
            devObj.setDeviceIp(dbObj.getNeIp());
            devObj.setDeviceType(dbObj.getNeType() + "");
            devObj.setDeviceTypeStr(AppNmsUtility.getDeviceTypeStr(nmsNeType.getNeType()));
            devObj.setDeviceStatusStr(AppNmsUtility.getStatusStr(dbObj.getNeStatus()));
            devObj.setDeviceStatusClr(AppNmsUtility.getStatusColor(dbObj.getNeStatus()));
            devObj.setNekey(dbObj.getNekey());
            deviceList.add(devObj);
        }
        return deviceList;
    }

    public NeProcessDetailsDataVO getDownProcessList(AddProcess process) {

        List<NeProcessDetailsVO> procList = new ArrayList<>();
        NeProcessDetailsDataVO neObjInfo = new NeProcessDetailsDataVO();
        List<NmsNeProcesses> allProcess = processRepo.findAll();
        List<NmsNeProcesses> neProcessListDB = new ArrayList<>();
        for (NmsNeProcesses nmsNeProcesses : allProcess) {
            if (nmsNeProcesses.getProcstatus().equals(AppConstant.DOWN) && nmsNeProcesses.getNmsNeProcessesPK().getProcname().equals(process.processName)) {
                neProcessListDB.add(nmsNeProcesses);
            }
        }
        for (NmsNeProcesses nmsNeProcesses : neProcessListDB) {
            NeProcessDetailsVO obj = new NeProcessDetailsVO();
            NmsNeDetailModel object = Global.neDetailsViewInfo.get(nmsNeProcesses.getNmsNeProcessesPK().getNekey());
            obj.setName(nmsNeProcesses.getNmsNeProcessesPK().getProcname());
            obj.setStatus(Short.parseShort(nmsNeProcesses.getProcstatus().toString()));
            obj.setStatusClr(AppNmsUtility.getProcStatusColor(Short.parseShort(nmsNeProcesses.getProcstatus().toString())));
            obj.setStatusStr(AppNmsUtility.getprocStatusStr(Short.parseShort(nmsNeProcesses.getProcstatus().toString())));
            obj.setProcNo(nmsNeProcesses.getProcno());
            obj.setProcPath(nmsNeProcesses.getProcpath());
            obj.setProcSize(nmsNeProcesses.getProcsize());
            obj.setProcChksum(nmsNeProcesses.getProccksum());
            obj.setRunDuration(nmsNeProcesses.getRunDuration());
            if (nmsNeProcesses.getCpuPercent() == null) {
                obj.setCpuUtilPercent("NA");
            } else {
                obj.setCpuUtilPercent(nmsNeProcesses.getCpuPercent().toString());
            }
            if (nmsNeProcesses.getMemPercent() == null) {
                obj.setMemUtilPercent("NA");
            } else {
                obj.setMemUtilPercent(nmsNeProcesses.getMemPercent().toString());
            }
            obj.setIowriteBytes(nmsNeProcesses.getIowriteBytes());
            obj.setIoreadBytes(nmsNeProcesses.getIoreadBytes());
            if ("UNKNOWN".equals(AppNmsUtility.getprocStateStr(nmsNeProcesses.getProcstate()))) {
                obj.setProStateStr("NA");
            }
            obj.setProStateStr(AppNmsUtility.getprocStateStr(nmsNeProcesses.getProcstate()));
            obj.setProStateClr(AppNmsUtility.getProcStateColor((nmsNeProcesses.getProcstate())));
            obj.setNeKey(nmsNeProcesses.getNmsNeProcessesPK().getNekey());
            if (object == null) {
                obj.setNeName("NA");
            } else {
                obj.setNeName(object.getNeDesc());
            }
            procList.add(obj);
        }
        neObjInfo.setData((procList));
        return neObjInfo;
    }

    public DeviceDashboardDataVO getDeviceListDashByStatus(String neStatus) {
        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        List<NmsNeDetail> allDetails = neDetailRepo.findAll();
        List<NmsNeDetail> lst = new ArrayList<>();
        for (NmsNeDetail allDetail : allDetails) {
            if (allDetail.getNeStatus().equals(Short.parseShort(neStatus)) && Global.nodeList.contains(allDetail.getNodeId())) {
                lst.add(allDetail);
            }
        }
        List<DeviceDashboardVO> deviceList = new ArrayList<>();
        for (NmsNeDetail dbObj : lst) {
            NmsNeTypes nmsNeType;
            nmsNeType = dbObj.getNeType();
            String loc = "";
            String nodeName = "NA";
            Optional<TopologyDetails> topologyList = topologyDetailsRepo.findById(dbObj.getNodeId());
            if (topologyList.isPresent()) {
                TopologyDetails topologyDetail = topologyList.get();
                loc = topologyDetail.getLocation();
                nodeName = topologyDetail.getNodeName();
            }
            DeviceDashboardVO devObj = new DeviceDashboardVO();
            devObj.setDeviceName(dbObj.getNeDesc());
            devObj.setNodename(nodeName + " " + loc);
            devObj.setDeviceIp(dbObj.getNeIp());
            devObj.setDeviceType(dbObj.getNeType().getNeType() + "");
            devObj.setDeviceTypeStr(AppNmsUtility.getDeviceTypeStr(nmsNeType.getNeType()));
            devObj.setDeviceStatusStr(AppNmsUtility.getStatusStr(dbObj.getNeStatus()));
            devObj.setDeviceStatusClr(AppNmsUtility.getStatusColor(dbObj.getNeStatus()));
            devObj.setNekey(dbObj.getNekey());
            deviceList.add(devObj);
        }
        deviceData.setData(deviceList);
        return deviceData;
    }

    public LineChartVO getRamUtilLineChart(String neKey) {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        List<NmsNeRam> lst = ramRepo.findByNmsNeRamPKNekeyOrderByNmsNeRamPKUpdatetime(neKey);
        for (NmsNeRam nmsNeRam : lst) {
            float[] dataXY = new float[2];
            BigDecimal ramPercent = nmsNeRam.getRamPercentusage();
            dataXY[1] = ramPercent.floatValue();
            Date updateTimeDB = nmsNeRam.getNmsNeRamPK().getUpdatetime();
            long updateTime = updateTimeDB.getTime();
            dataXY[0] = (float) updateTime;
            dataListY.add(dataXY[1] + "");
            timeListX.add(updateTimeDB + "");
            ramLastUpatedDate = updateTimeDB;
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getCPUUtilLineChart(String neKey) {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        List<NmsNeCpu> allCpu = cpuRepo.findAllByOrderByNmsNeCpuPKUpdatetime();
        List<NmsNeCpu> lst = new ArrayList<>();
        for (NmsNeCpu nmsNeCpu : allCpu) {
            if (nmsNeCpu.getNekey().getNekey().equals(neKey)) {
                lst.add(nmsNeCpu);
            }
        }
        for (NmsNeCpu nmsNeCpu : lst) {
            float[] dataXY = new float[2];
            BigDecimal cpuPercent = nmsNeCpu.getCpuPercentusage();
            dataXY[1] = cpuPercent.floatValue();
            Date updateTimeDB = nmsNeCpu.getNmsNeCpuPK().getUpdatetime();
            long updateTime = updateTimeDB.getTime();
            dataXY[0] = (float) updateTime;
            dataListY.add(dataXY[1] + "");
            timeListX.add(updateTimeDB + "");
            cpuLastUpatedDate = updateTimeDB;
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO updateCPUUtilLineChart(String neKey) {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        List<NmsNeCpu> allCpu = cpuRepo.findAllByOrderByNmsNeCpuPKUpdatetimeDesc();
        List<NmsNeCpu> lst = new ArrayList<>();
        for (NmsNeCpu nmsNeCpu : allCpu) {
            if (nmsNeCpu.getNekey().getNekey().equals(neKey) && nmsNeCpu.getNmsNeCpuPK().getUpdatetime().compareTo(cpuLastUpatedDate) > 0) {
                lst.add(nmsNeCpu);
            }
        }
        logger.info("updateCPUUtilLineChart List size= " + lst.size() + "cpuLastUpdatedDate " + cpuLastUpatedDate);
        for (NmsNeCpu nmsNeCpu : lst) {
            float[] dataXY = new float[2];
            BigDecimal cpuPercent = nmsNeCpu.getCpuPercentusage();
            dataXY[1] = cpuPercent.floatValue();
            Date updateTimeDB = nmsNeCpu.getNmsNeCpuPK().getUpdatetime();
            long updateTime = updateTimeDB.getTime();
            dataXY[0] = (float) updateTime;
            dataListY.add(dataXY[1] + "");
            timeListX.add(updateTimeDB + "");
            cpuLastUpatedDate = updateTimeDB;
        }
        if (!lst.isEmpty()) {
            chartData.setDataListY(dataListY);
            chartData.setTimeListX(timeListX);
            return chartData;
        } else {
            return null;
        }
    }

    public LineChartVO updateRAMUtilLineChart(String neKey) {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        List<NmsNeRam> lst = ramRepo.findByNmsNeRamPKNekeyOrderByNmsNeRamPKUpdatetimeDesc(neKey);
        for (NmsNeRam nmsNeRam : lst) {
            if (nmsNeRam.getNmsNeRamPK().getUpdatetime().compareTo(ramLastUpatedDate) > 0) {
                float[] dataXY = new float[2];
                BigDecimal ramPercent = nmsNeRam.getRamPercentusage();
                dataXY[1] = ramPercent.floatValue();
                Date updateTimeDB = nmsNeRam.getNmsNeRamPK().getUpdatetime();
                long updateTime = updateTimeDB.getTime();
                dataXY[0] = (float) updateTime;
                dataListY.add(dataXY[1] + "");
                timeListX.add(updateTimeDB + "");
                ramLastUpatedDate = updateTimeDB;
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public StackChart3DDataVO getHDDStackChart(String neKey) {

        List<Object[]> lst = hddRepo.findLatestValuesByNekey(neKey);
        StackChart3DDataVO stackObjList = new StackChart3DDataVO();
        List<String> dataX = new ArrayList<>();
        List<Float> usedList = new ArrayList<>();
        List<Float> freeList = new ArrayList<>();
        List<Stack3DChartVO> dataListY = new ArrayList<>();
        for (Object[] nmsNeHdd : lst) {
            float used = Float.parseFloat((String) nmsNeHdd[1]);
            float free = Float.parseFloat((String) nmsNeHdd[2]);
            usedList.add(used);
            freeList.add(free);
            dataX.add((String) nmsNeHdd[0]);
        }
        Stack3DChartVO stackObj1 = new Stack3DChartVO();
        stackObj1.setBackgroundColor(AppConstant.CRIMSON_RED_COLOR);
        stackObj1.setLabel("Used Space");
        stackObj1.setData(usedList);
        Stack3DChartVO stackObj2 = new Stack3DChartVO();
        stackObj2.setBackgroundColor(AppConstant.DARK_GREEN_COLOR);
        stackObj2.setLabel("Free Space");
        stackObj2.setData(freeList);
        dataListY.add(stackObj1);
        dataListY.add(stackObj2);
        stackObjList.setDataX(dataX);
        stackObjList.setDataListY(dataListY);
        return stackObjList;
    }

    public ProcInfoVO getCriticalProcessInfo(String neKey) {

        ProcInfoVO processObjList = new ProcInfoVO();
        List<NmsNeProcesses> dbList = processRepo.findByNmsNeProcessesPKNekeyAndProcnoLessThanEqual(neKey, 30);
        List<AppInfoVO> procList = new ArrayList<>();
        for (NmsNeProcesses dbObj : dbList) {
            AppInfoVO processObj = new AppInfoVO();
            processObj.setProcName(dbObj.getNmsNeProcessesPK().getProcname());
            processObj.setProcStatusStr(AppNmsUtility.getprocStatusStr(dbObj.getProcstatus()));
            processObj.setProcStatusClr(AppNmsUtility.getProcStatusColor(dbObj.getProcstatus()));
            processObj.setProcCksum(dbObj.getProccksum());
            processObj.setProcPath(dbObj.getProcpath());
            processObj.setIoread(dbObj.getIoreadBytes());
            processObj.setIowrite(dbObj.getIowriteBytes());
            processObj.setProcState(dbObj.getProcstate() + "");
            processObj.setMemUtilPercent(dbObj.getMemPercent() + "");
            processObj.setCpuUtilPercent(dbObj.getCpuPercent() + "");
            processObj.setRunDuration(dbObj.getRunDuration());
            processObj.setProcSize(dbObj.getProcsize());
            procList.add(processObj);
        }
        processObjList.setData(procList);
        return processObjList;
    }

    public ProcInfoVO getUserProcessInfo(String neKey) {

        ProcInfoVO processObjList = new ProcInfoVO();
        List<NmsNeProcesses> dbList = processRepo.findByNmsNeProcessesPKNekeyAndProcnoGreaterThan(neKey, 30);
        List<AppInfoVO> procList = new ArrayList<>();
        for (NmsNeProcesses dbObj : dbList) {
            AppInfoVO processObj = new AppInfoVO();
            processObj.setProcName(dbObj.getNmsNeProcessesPK().getProcname());
            processObj.setProcStatusStr(AppNmsUtility.getprocStatusStr(dbObj.getProcstatus()));
            processObj.setProcStatusClr(AppNmsUtility.getProcStatusColor(dbObj.getProcstatus()));
            processObj.setProcCksum(dbObj.getProccksum());
            processObj.setProcPath(dbObj.getProcpath());
            processObj.setIoread(dbObj.getIoreadBytes());
            processObj.setIowrite(dbObj.getIowriteBytes());
            processObj.setProcState(dbObj.getProcstate() + "");
            processObj.setMemUtilPercent(dbObj.getMemPercent() + "");
            processObj.setCpuUtilPercent(dbObj.getCpuPercent() + "");
            processObj.setRunDuration(dbObj.getRunDuration());
            processObj.setProcSize(dbObj.getProcsize());
            procList.add(processObj);
        }
        processObjList.setData(procList);
        return processObjList;
    }


    public Map<Integer, String> getNeDetailGroupName() {
        Map<Integer, String> returnMap = new HashMap<>();
        List<String> groupNameList = neDetailRepo.findDistinctNeGroup();
        int count = 0;
        for (String groupName : groupNameList) {
            if (groupName != null) {
                count++;
                returnMap.put(count, groupName);
            }
        }
        return returnMap;
    }

    public void setNeDetailGroupName(NeDetailGroupModel neObj) {
        List<NodeDataGoJsVo> neDetailsList = neObj.getNeDetailsList();
        for (NodeDataGoJsVo neDetailObj : neDetailsList) {
            Optional<NmsNeDetail> neDetail = neDetailRepo.findById(neDetailObj.getKey());
            if (neDetail.isPresent()) {
                neDetail.get().setNeGroup(neObj.getGroupName());
                neDetailRepo.save(neDetail.get());
            }
        }
    }

    public void updateNeDetailGroupName(NeDetailGroupModel neObj) {
        List<NmsNeDetail> nmsNeDetailList = neDetailRepo.findByNeGroup(neObj.getGroupName());
        for (NmsNeDetail nmsNeDetail : nmsNeDetailList) {
            nmsNeDetail.setNeGroup("null");
            neDetailRepo.save(nmsNeDetail);
        }
        List<NodeDataGoJsVo> neDetailsList = neObj.getNeDetailsList();
        for (NodeDataGoJsVo neDetailObj : neDetailsList) {
            Optional<NmsNeDetail> neDetail = neDetailRepo.findById(neDetailObj.getKey());
            if (neDetail.isPresent()) {
                neDetail.get().setNeGroup(neObj.getGroupName());
                neDetailRepo.save(neDetail.get());
            }
        }
    }

    public TopologyGroup getTopologyGroup(String groupName) {
        Optional<TopologyGroup> topologyGroup = topologyGroupRepo.findById(groupName);
        return topologyGroup.orElse(null);
    }

    public List<TopologyGroup> getAllTopologyGroup() {
        return topologyGroupRepo.findAll();
    }

    public Map<String, String> getDeviceType() {

        Map<String, String> map = new LinkedHashMap<>();
        List<NmsNeTypes> allTypes = neTypesRepo.findAll();
        for (NmsNeTypes type : allTypes) {
            map.put(String.valueOf(type.getNeType()), type.getNeDesc());
        }
        return map;
    }

    public DeviceDashboardDataVO getDeviceList() {

        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        List<DeviceDashboardVO> deviceList = new ArrayList<>();
        List<NmsNeDetail> lst = neDetailRepo.findAll();
        NmsNeDetail details;
        for (NmsNeDetail nmsNeDetail : lst) {
            details = nmsNeDetail;
            NmsNeTypes nmsNeTypes = details.getNeType();
            String loc;
            String nodeName;
            List<TopologyDetails> lstTopology = topologyDetailsRepo.findAll();
            for (TopologyDetails topologyDetails : lstTopology) {
                if (topologyDetails.getNodeId().equals(details.getNodeId())) {
                    loc = topologyDetails.getLocation();
                    nodeName = topologyDetails.getNodeName();
                    DeviceDashboardVO setDeviceValues = new DeviceDashboardVO();
                    setDeviceValues.setDeviceIp(details.getNeIp());
                    setDeviceValues.setDeviceName(details.getNeDesc());
                    setDeviceValues.setDeviceStatusClr(AppNmsUtility.getStatusColor(details.getNeStatus()));
                    setDeviceValues.setDeviceStatusStr(AppNmsUtility.getStatusStr(details.getNeStatus()));
                    setDeviceValues.setDeviceType(nmsNeTypes.getNeType() + "");
                    setDeviceValues.setDeviceTypeStr(AppNmsUtility.getDeviceTypeStr(nmsNeTypes.getNeType()));
                    setDeviceValues.setNekey(details.getNekey());
                    setDeviceValues.setNodename(nodeName + " " + loc);
                    deviceList.add(setDeviceValues);
                }
            }
        }
        deviceData.setData(deviceList);
        return deviceData;
    }

    public AddDeviceModel getDeviceDetails(String neKey) {

        AddDeviceModel retObj = new AddDeviceModel();
        Optional<NmsNeDetail> neData = neDetailRepo.findById(neKey);
        if (neData.isPresent()) {
            retObj.setDeviceName(neData.get().getNeDesc());
            retObj.setDeviceType(neData.get().getNeType().getNeDesc());
            retObj.setDeviceIP(neData.get().getNeIp());
            retObj.setDeviceStatus(Global.id_deviceStatusMap.get(neData.get().getNeStatus().toString()).getDescription());
            retObj.setUrl(neData.get().getURL());
        }
        return retObj;
    }

    public Map<String, String> getDeviceServerType() {

        Map<String, String> map = new LinkedHashMap<>();
        List<NmsNeTypes> allTypes = neTypesRepo.findAll();
        for (NmsNeTypes type : allTypes) {
            if (type.getNeType() == AppConstant.WORKSTATION || type.getNeType() == AppConstant.SERVER) {
                map.put(String.valueOf(type.getNeType()), type.getNeDesc());
            }
        }
        return map;
    }

    public String getNMSStatus() {

        String neIp = Global.nmsLevel.getNmsLevelPK().getNmsIp();
        String status = null;
        if (neIp != null) {
            logger.info("neIp ------------------------------ " + neIp);
            List<NmsNeDetail> nmsNeDetailList = neDetailRepo.findByneIp(neIp);
            if (nmsNeDetailList.size() == 1) {
                status = nmsNeDetailList.get(0).getNeStatus().toString();
            }
        }
        return status;
    }

    public String getNMSClientStatus(String neKey) {

        String processName = AppConstant.NMS_CLIENT;
        NmsNeProcessesPK key = new NmsNeProcessesPK();
        key.setNekey(neKey);
        key.setProcname(processName);
        Optional<NmsNeProcesses> existData = neProcessRepo.findById(key);
        return existData.map(nmsNeProcesses -> nmsNeProcesses.getProcstatus().toString()).orElse("-1");
    }

    public DeviceDashboardDataVO getCriticalServerList() {

        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        List<DeviceDashboardVO> deviceList = new ArrayList<>();
        List<NmsNeDetail> detailList = neDetailRepo.findAll();
        for (int i = 0; i < detailList.size(); i++) {
            if (detailList.get(i).getNeType().getNeType() == AppConstant.SERVER || detailList.get(i).getNeType().getNeType() == AppConstant.WORKSTATION) {
                NmsNeDetail dbObj = detailList.get(i);
                NmsNeTypes nmsNeType;
                nmsNeType = dbObj.getNeType();
                DeviceDashboardVO devObj = new DeviceDashboardVO();
                devObj.setDeviceName(dbObj.getNeDesc());
                devObj.setDt_RowId(i + 1 + "");
                devObj.setIsCrtitcalFlag(dbObj.getIsCriticalServer() + "");
                devObj.setDeviceIp(dbObj.getNeIp());
                devObj.setDeviceType(nmsNeType.getNeType() + "");
                devObj.setDeviceTypeStr(AppNmsUtility.getDeviceTypeStr(nmsNeType.getNeType()));
                devObj.setDeviceStatusStr(AppNmsUtility.getStatusStr(dbObj.getNeStatus()));
                devObj.setDeviceStatusClr(AppNmsUtility.getStatusColor(dbObj.getNeStatus()));
                devObj.setNodeId(dbObj.getNodeId() + "");
                devObj.setNekey(dbObj.getNekey());
                deviceList.add(devObj);
            }
        }
        deviceData.setData(deviceList);
        return deviceData;
    }

    public String getCriticalServerExists(String neKey) {

        String status = null;
        Optional<NmsNeDetail> obj = neDetailRepo.findById(neKey);
        if (obj.isPresent()) {
            if (obj.get().getIsCriticalServer() == 1) {
                status = "1";
            } else {
                status = "2";
            }
        }
        return status;
    }

    public Map<String, String> getDeviceNameByType(String deviceType) {

        Map<String, String> map = new LinkedHashMap<>();
        List<NmsNeDetail> deviceList = neDetailRepo.findByneTypeNeType(Short.parseShort(deviceType));
        for (NmsNeDetail nmsNeDetail : deviceList) {
            map.put(nmsNeDetail.getNekey(), nmsNeDetail.getNeDesc());
        }
        return map;
    }

    public Map<String, String> getDeviceNameByTypeEMS(String deviceType) {

        Map<String, String> map = new LinkedHashMap<>();
        List<NmsNeDetail> deviceList = neDetailRepo.findByneTypeNeType(Short.parseShort(deviceType));
        for (NmsNeDetail nmsNeDetail : deviceList) {
            map.put(nmsNeDetail.getNekey(), nmsNeDetail.getNeDesc());
        }
        return map;
    }

    public AddDeviceModel getDeviceDetailsByThreshold(String neKey, String threshParam) {

        AddDeviceModel retObj = new AddDeviceModel();
        Optional<NmsNeDetail> dbObj = neDetailRepo.findById(neKey);
        if (dbObj.isPresent()) {
            retObj.setDeviceName(dbObj.get().getNeDesc());
            retObj.setDeviceIP(dbObj.get().getNeIp());
            retObj.setUrl(dbObj.get().getURL());
            retObj.setDeviceType(dbObj.get().getNeType() + "");
            switch (Short.parseShort(threshParam)) {
                case AppConstant.CPU:
                    retObj.setThreshLimit(dbObj.get().getCpuLimit() + "");
                    break;
                case AppConstant.RAM:
                    retObj.setThreshLimit(dbObj.get().getRamLimit() + "");
                    break;
                case AppConstant.HDD:
                    retObj.setThreshLimit(dbObj.get().getHddLimit() + "");
                    break;
                default:
                    break;
            }
        }
        return retObj;
    }

    public Map<String, String> getNodeName() {

        List<TopologyDetails> resultList = topologyDetailsRepo.findAll();
        Map<String, String> mapList = new LinkedHashMap<>();
        for (TopologyDetails topologyDetails : resultList) {
            mapList.put(topologyDetails.getNodeId().toString(), topologyDetails.getNodeName());
        }
        return mapList;
    }


    public Map<String, String> getTemplateType() {

        List<EnterpriseRepository> emp = enterpriseRepo.findAll();
        List<String> templateList = new ArrayList<>();
        Map<String, String> mapList = new LinkedHashMap<>();
        for (EnterpriseRepository enterpriseRepository : emp) {
            if (!templateList.contains(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName())) {
                templateList.add(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName());
            }
        }
        for (int i = 0; i < templateList.size(); i++) {
            mapList.put(i + "", templateList.get(i));
        }
        return mapList;
    }

    public Integer getNeTypeIndex() {

        return neTypesRepo.findMaxNeType() + 1;
    }

    public List<LinkStatusEnum> getLinkEnumList() {

        return linkStatusEnumRepo.findAll();
    }
}
