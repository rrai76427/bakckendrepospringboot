package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.messages.NmsServiceInstallResponsePOJO;
import com.crl.nms.messages.NmsServicePOJO;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.utility.SnmpConstant;
import com.crl.nms.vo.*;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Sneha Prajapati
 */
@Service
@Transactional
public class DeviceDashboardService {

    @Autowired
    NmsPerfIftableRepo nmsPerfIftableRepo;

    @Autowired
    IfAdminStatusRepo adminStatusRepo;

    @Autowired
    IfIndexRepo indexRepo;

    @Autowired
    IfInDiscardsRepo inDiscardsRepo;

    @Autowired
    IfInErrorsRepo inErrorsRepo;

    @Autowired
    IfInNUcastPktsRepo inNUcastPktsRepo;

    @Autowired
    IfInOctetsRepo inOctetsRepo;

    @Autowired
    IfInUcastPktsRepo inUcastPktsRepo;

    @Autowired
    IfInUnknownProtosRepo inUnknownProtosRepo;

    @Autowired
    IfLastChangeRepo lastChangeRepo;

    @Autowired
    IfMtuRepo mtuRepo;

    @Autowired
    IfOperStatusRepo operStatusRepo;

    @Autowired
    IfOutDiscardsRepo outDiscardsRepo;

    @Autowired
    IfOutErrorsRepo outErrorsRepo;

    @Autowired
    IfOutNUcastPktsRepo outNUcastPktsRepo;

    @Autowired
    IfOutOctetsRepo outOctetsRepo;

    @Autowired
    IfOutQlenRepo outQlenRepo;

    @Autowired
    IfOutUcastPktsRepo outUcastPktsRepo;

    @Autowired
    IfSpeedRepo speedRepo;

    @Autowired
    IfTypeRepo typeRepo;

    @Autowired
    NmsNeCpuRepo cpuRepo;

    @Autowired
    NmsNeRamRepo ramRepo;

    @Autowired
    NmsNeDetailRepo nmsNeDetailRepo;

    @Autowired
    NmsSnmpEnterPriseDataRepo snmpEnterPriseDataRepo;

    @Autowired
    NmsNeHddRepo hddRepo;

    @Autowired
    NmsNeProcessesRepo nmsNeProcessesRepo;

    @Autowired
    NmsAlarmsRepo alarmRepo;

    @Autowired
    NmsNeDeviceStatsRepo nmsNeDeviceStatsRepo;

    private static final Logger logger = LoggerFactory.getLogger(DeviceDashboardService.class);

    public InfoDataVO getSnmpDetails(String neKey) {

        InfoDataVO neObjInfo = new InfoDataVO();
        List<InfoVO> neInfoList = new ArrayList<>();
        List<NmsSnmpEnterPriseData> defdetailsList = snmpEnterPriseDataRepo.findBynmsSnmpEnterPriseDataPKNeKeyOrderByUpdatedOnDesc(neKey);
        for (NmsSnmpEnterPriseData nmsSnmpEnterPriseData : defdetailsList) {
            InfoVO obj = new InfoVO();
            obj.setProperty(nmsSnmpEnterPriseData.getParamName());
            obj.setValue(nmsSnmpEnterPriseData.getParamValue());
            obj.setDate(nmsSnmpEnterPriseData.getUpdatedOn().toString());
            obj.setOid(nmsSnmpEnterPriseData.getNmsSnmpEnterPriseDataPK().getTrapOid());
            obj.setMibDataType(nmsSnmpEnterPriseData.getMibDataType());
            neInfoList.add(obj);
        }
        neObjInfo.setData(neInfoList);
        return neObjInfo;
    }

    public LineChartVO getCPULineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<NmsNeCpu> lst = cpuRepo.findByNekeyNekeyAndNmsNeCpuPKUpdatetimeBetweenOrderByNmsNeCpuPKUpdatetimeDesc(message.getNekey(), startDate, endDate);
        for (NmsNeCpu nmsNeCpu : lst) {
            BigDecimal cpuPercent = nmsNeCpu.getCpuPercentusage();
            dataListY.add(cpuPercent.toString());
            timeListX.add(formatter.format(nmsNeCpu.getNmsNeCpuPK().getUpdatetime()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }


    private long getDateDifferenceInDays(Date fromDate, Date toDate) {

        long diffInMillie = Math.abs(toDate.getTime() - fromDate.getTime());
        return diffInMillie / (24 * 60 * 60 * 1000);
    }

    private Date calculateStartDate(DateModel message, DateFormat formatter) throws ParseException {

        Date startDate;
        if (!Objects.equals(message.getFromDate(), "") && !Objects.equals(message.getToDate(), "")) {
            Date fromDate = formatter.parse(message.getFromDate());
            Date toDate = formatter.parse(message.getToDate());
            long differenceInDaysToCheck = getDateDifferenceInDays(fromDate, toDate);
            if (differenceInDaysToCheck > 7) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(fromDate);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                startDate = calendar.getTime();
            } else {
                startDate = fromDate;
            }
        } else if (Objects.equals(message.getFromDate(), "") && !Objects.equals(message.getToDate(), "")) { // fromDate is null
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.YEAR, -1);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            startDate = calendar.getTime();
        } else if (!Objects.equals(message.getFromDate(), "") && Objects.equals(message.getToDate(), "")) { // toDate is null
            Date fromDate = formatter.parse(message.getFromDate());
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(fromDate);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            startDate = calendar.getTime();
        } else { // fromDate and toDate is null
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.YEAR, -1);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            startDate = calendar.getTime();
        }
        return startDate;
    }

    private Date calculateEndDate(DateModel message, DateFormat formatter) throws ParseException {

        Date endDate;
        if (!Objects.equals(message.getFromDate(), "") && !Objects.equals(message.getToDate(), "")) {
            Date fromDate = formatter.parse(message.getFromDate());
            Date toDate = formatter.parse(message.getToDate());
            long differenceInDaysToCheck = getDateDifferenceInDays(fromDate, toDate);
            if (differenceInDaysToCheck > 7) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(toDate);
                calendar.set(Calendar.HOUR_OF_DAY, 23);
                calendar.set(Calendar.MINUTE, 59);
                calendar.set(Calendar.SECOND, 59);
                calendar.set(Calendar.MILLISECOND, 999);
                endDate = calendar.getTime();
            } else {
                endDate = toDate;
            }
        } else if (Objects.equals(message.getFromDate(), "") && !Objects.equals(message.getToDate(), "")) { // fromDate is null
            Date toDate = formatter.parse(message.getToDate());
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(toDate);
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            calendar.set(Calendar.MILLISECOND, 999);
            endDate = calendar.getTime();
        } else { // toDate is null or both fromDate and toDate are null
            endDate = new Date();
        }
        return endDate;
    }

    public List<NmsperfIftableVO> getNeKeyPerfIfTable(String neKey) {

        List<NmsperfIftableVO> returnData = new ArrayList<>();
        List<NmsPerfIftable> nmsPerfIftableList = nmsPerfIftableRepo.findByNmsPerfIftablePKNekey(neKey);
        for (NmsPerfIftable nmsPerfIftable : nmsPerfIftableList) {
            NmsperfIftableVO nmsperfIftableVO = new NmsperfIftableVO();
            nmsperfIftableVO.setIfadminstatus(nmsPerfIftable.getIfadminstatus());
            nmsperfIftableVO.setIfdescr(nmsPerfIftable.getIfdescr());
            nmsperfIftableVO.setIfindex(String.valueOf(nmsPerfIftable.getNmsPerfIftablePK().getIfindex()));
            nmsperfIftableVO.setIfindiscards(nmsPerfIftable.getIfindiscards());
            nmsperfIftableVO.setIfinerrors(nmsPerfIftable.getIfinerrors());
            nmsperfIftableVO.setIfinnucastpkts(nmsPerfIftable.getIfinnucastpkts());
            nmsperfIftableVO.setIfinoctets(nmsPerfIftable.getIfinoctets());
            nmsperfIftableVO.setIfinucastpkts(nmsPerfIftable.getIfinucastpkts());
            nmsperfIftableVO.setIfinunknownprotos(nmsPerfIftable.getIfinunknownprotos());
            nmsperfIftableVO.setIflastchange(nmsPerfIftable.getIflastchange());
            nmsperfIftableVO.setIfmtu(nmsPerfIftable.getIfmtu());
            nmsperfIftableVO.setIfoperstatus(nmsPerfIftable.getIfoperstatus());
            nmsperfIftableVO.setIfoutdiscards(nmsPerfIftable.getIfoutdiscards());
            nmsperfIftableVO.setIfouterrors(nmsPerfIftable.getIfouterrors());
            nmsperfIftableVO.setIfoutnucastpkts(nmsPerfIftable.getIfoutnucastpkts());
            nmsperfIftableVO.setIfoutoctets(nmsPerfIftable.getIfoutoctets());
            nmsperfIftableVO.setIfoutqlen(nmsPerfIftable.getIfoutqlen());
            nmsperfIftableVO.setIfoutucastpkts(nmsPerfIftable.getIfoutucastpkts());
            nmsperfIftableVO.setIfphysaddress(nmsPerfIftable.getIfphysaddress());
            nmsperfIftableVO.setIfspecific(nmsPerfIftable.getIfspecific());
            nmsperfIftableVO.setIfspeed(nmsPerfIftable.getIfspeed());
            nmsperfIftableVO.setIftype(nmsPerfIftable.getIftype());
            nmsperfIftableVO.setNekey(nmsPerfIftable.getNmsNeDetail().getNekey());
            nmsperfIftableVO.setPortno(nmsPerfIftable.getPortno());
            nmsperfIftableVO.setPortoccupied(nmsPerfIftable.getPortoccupied());
            nmsperfIftableVO.setSlotno(nmsPerfIftable.getSlotno());
            if (nmsPerfIftable.getUpdatedon() != null) {
                nmsperfIftableVO.setUpdatedon(nmsPerfIftable.getUpdatedon().toString());
            }
            returnData.add(nmsperfIftableVO);
        }
        return returnData;
    }

    public List<InterfaceDetail> getSNMPDetailType() {

        List<InterfaceDetail> lst = new ArrayList<>();
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_ADMIN_STATUS, SnmpConstant.IF_ADMIN_STATUS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_OPER_STATUS, SnmpConstant.IF_OPER_STATUS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_IN_OCTETS, SnmpConstant.IF_IN_OCTETS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_IN_U_CAST_PKTS, SnmpConstant.IF_IN_U_CAST_PKTS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_IN_NU_CAST_PKTS, SnmpConstant.IF_IN_NU_CAST_PKTS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_IN_DISCARDS, SnmpConstant.IF_IN_DISCARDS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_IN_ERRORS, SnmpConstant.IF_IN_ERRORS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_OUT_OCTETS, SnmpConstant.IF_OUT_OCTETS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_OUT_U_CAST_PKTS, SnmpConstant.IF_OUT_U_CAST_PKTS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_OUT_NU_CAST_PKTS, SnmpConstant.IF_OUT_NU_CAST_PKTS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_OUT_DISCARDS, SnmpConstant.IF_OUT_DISCARDS));
        lst.add(new InterfaceDetail(SnmpConstant.KEY_IF_OUT_ERRORS, SnmpConstant.IF_OUT_ERRORS));
        return lst;
    }

    public LineChartVO getCPULineChartBetweenDate(DateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = cpuRepo.findOldestDateByNeKey(message.getNekey());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> averageCpuData = cpuRepo.findAverageCpuPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : averageCpuData) {
                BigDecimal averageCpuPercent = (BigDecimal) row[1];
                BigDecimal formattedCpuPercent = averageCpuPercent.setScale(2, RoundingMode.HALF_UP);
                dataListY.add(formattedCpuPercent.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> averageCpuData = cpuRepo.findAverageCpuPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : averageCpuData) {
                BigDecimal averageCpuPercent = (BigDecimal) row[2];
                BigDecimal formattedCpuPercent = averageCpuPercent.setScale(2, RoundingMode.HALF_UP);
                dataListY.add(formattedCpuPercent.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> averageCpuData = cpuRepo.findAverageCpuPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : averageCpuData) {
                BigDecimal averageCpuPercent = (BigDecimal) row[3];
                BigDecimal formattedCpuPercent = averageCpuPercent.setScale(2, RoundingMode.HALF_UP);
                dataListY.add(formattedCpuPercent.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = cpuRepo.findAverageCpuPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageCpuPercent = (BigDecimal) row[3];
                BigDecimal formattedCpuPercent = averageCpuPercent.setScale(2, RoundingMode.HALF_UP);
                dataListY.add(formattedCpuPercent.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getRAMLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<NmsNeRam> lst = ramRepo.findByNmsNeRamPKNekeyAndNmsNeRamPKUpdatetimeBetweenOrderByNmsNeRamPKUpdatetimeDesc(message.getNekey(), startDate, endDate);
        for (NmsNeRam ramNeCpu : lst) {
            BigDecimal cpuPercent = ramNeCpu.getRamPercentusage();
            dataListY.add(cpuPercent.toString());
            timeListX.add(formatter.format(ramNeCpu.getNmsNeRamPK().getUpdatetime()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getRAMLineChartBetweenDate(DateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = ramRepo.findOldestDateByNeKey(message.getNekey());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> averageCpuData = ramRepo.findAverageRamPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : averageCpuData) {
                BigDecimal averageRamPercent = (BigDecimal) row[1];
                BigDecimal formattedRamPercent = averageRamPercent.setScale(2, RoundingMode.HALF_UP);
                dataListY.add(formattedRamPercent.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> averageCpuData = ramRepo.findAverageRamPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : averageCpuData) {
                BigDecimal averageRamPercent = (BigDecimal) row[2];
                BigDecimal formattedRamPercent = averageRamPercent.setScale(2, RoundingMode.HALF_UP);
                dataListY.add(formattedRamPercent.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> averageCpuData = ramRepo.findAverageRamPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : averageCpuData) {
                BigDecimal averageRamPercent = (BigDecimal) row[3];
                BigDecimal formattedRamPercent = averageRamPercent.setScale(2, RoundingMode.HALF_UP);
                dataListY.add(formattedRamPercent.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = ramRepo.findAverageRamPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageRamPercent = (BigDecimal) row[3];
                BigDecimal formattedRamPercent = averageRamPercent.setScale(2, RoundingMode.HALF_UP);
                dataListY.add(formattedRamPercent.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public SwitchCpuAndRamModel getCpuUtilSwitchInfo(String neKey) {

        List<NmsNeCpu> nmsNeCpuList = cpuRepo.findByNekeyNekeyOrderByNmsNeCpuPKUpdatetimeDesc(neKey);
        SwitchCpuAndRamModel switchCpuAndRamModel = new SwitchCpuAndRamModel();
        if (!nmsNeCpuList.isEmpty()) {
            switchCpuAndRamModel.setNekey(neKey);
            switchCpuAndRamModel.setPercentage(nmsNeCpuList.get(0).getCpuPercentusage().toString());
        }
        return switchCpuAndRamModel;
    }

    public SwitchCpuAndRamModel getRamUtilSwitchInfo(String neKey) {

        List<NmsNeRam> nmsNeRamList = ramRepo.findByNmsNeRamPKNekeyOrderByNmsNeRamPKUpdatetimeDesc(neKey);
        SwitchCpuAndRamModel switchCpuAndRamModel = new SwitchCpuAndRamModel();
        if (!nmsNeRamList.isEmpty()) {
            switchCpuAndRamModel.setNekey(neKey);
            switchCpuAndRamModel.setPercentage(nmsNeRamList.get(0).getRamPercentusage().toString());
        }
        return switchCpuAndRamModel;
    }

    public List<SnmpTypeModel> getPortDetail(String neKey) {

        List<NmsPerfIftable> perfIftableList = nmsPerfIftableRepo.findByNmsPerfIftablePKNekey(neKey);
        Map<String, List<SnmpStatus>> stringListMap = new HashMap<>();
        List<SnmpStatus> snmpStatusList;
        for (NmsPerfIftable perfIfTable : perfIftableList) {
            SnmpStatus snmpStatus = new SnmpStatus();
            snmpStatus.setIfIndex(perfIfTable.getNmsPerfIftablePK().getIfindex());
            snmpStatus.setIfAdminStatus(perfIfTable.getIfadminstatus() != null ? perfIfTable.getIfadminstatus() : "NA");
            snmpStatus.setIfDescr(perfIfTable.getIfdescr() != null ? perfIfTable.getIfdescr() : "NA");
            snmpStatus.setIfInDiscards(perfIfTable.getIfindiscards() != null ? perfIfTable.getIfindiscards() : "NA");
            snmpStatus.setIfInError(perfIfTable.getIfinerrors() != null ? perfIfTable.getIfinerrors() : "NA");
            snmpStatus.setIfInNUCastPackets(perfIfTable.getIfinnucastpkts() != null ? perfIfTable.getIfinnucastpkts() : "NA");
            snmpStatus.setIfInOctets(perfIfTable.getIfinoctets() != null ? perfIfTable.getIfinoctets() : "NA");
            snmpStatus.setIfInUCastPackets(perfIfTable.getIfinucastpkts() != null ? perfIfTable.getIfinucastpkts() : "NA");
            snmpStatus.setIfInUnknownProtos(perfIfTable.getIfinunknownprotos() != null ? perfIfTable.getIfinunknownprotos() : "NA");
            snmpStatus.setIfLastChange(perfIfTable.getIflastchange() != null ? perfIfTable.getIflastchange() : "NA");
            snmpStatus.setIfMTU(perfIfTable.getIfmtu() != null ? perfIfTable.getIfmtu() : "NA");
            snmpStatus.setIfOperStatus(perfIfTable.getIfoperstatus() != null ? perfIfTable.getIfoperstatus() : "NA");
            snmpStatus.setIfOutDiscards(perfIfTable.getIfoutdiscards() != null ? perfIfTable.getIfoutdiscards() : "NA");
            snmpStatus.setIfOutError(perfIfTable.getIfouterrors() != null ? perfIfTable.getIfouterrors() : "NA");
            snmpStatus.setIfOutNUCastPackets(perfIfTable.getIfoutnucastpkts() != null ? perfIfTable.getIfoutnucastpkts() : "NA");
            snmpStatus.setIfOutOctet(perfIfTable.getIfoutoctets() != null ? perfIfTable.getIfoutoctets() : "NA");
            snmpStatus.setIfOutQLen(perfIfTable.getIfoutqlen() != null ? perfIfTable.getIfoutqlen() : "NA");
            snmpStatus.setIfOutUCastPackets(perfIfTable.getIfoutucastpkts() != null ? perfIfTable.getIfoutucastpkts() : "NA");
            snmpStatus.setIfPhysicalAddress(perfIfTable.getIfphysaddress() != null ? perfIfTable.getIfphysaddress() : "NA");
            snmpStatus.setIfSpecific(perfIfTable.getIfspecific() != null ? perfIfTable.getIfspecific() : "NA");
            snmpStatus.setIfSpeed(perfIfTable.getIfspeed() != null ? perfIfTable.getIfspeed() : "NA");
            snmpStatus.setIfType(perfIfTable.getIftype() != null ? perfIfTable.getIftype() : "NA");
            snmpStatus.setUpdatedOn(perfIfTable.getUpdatedon() != null ? perfIfTable.getUpdatedon().toString() : "NA");
            if (stringListMap.containsKey(perfIfTable.getIftype())) {
                snmpStatusList = stringListMap.get(perfIfTable.getIftype());
            } else {
                snmpStatusList = new ArrayList<>();
            }
            snmpStatusList.add(snmpStatus);
            stringListMap.put(perfIfTable.getIftype(), snmpStatusList);
        }
        List<SnmpTypeModel> snmpTypeModelList = new ArrayList<>();
        for (Map.Entry<String, List<SnmpStatus>> entry : stringListMap.entrySet()) {
            List<SnmpStatus> sortedSnmpStatusList = entry.getValue().stream()
                    .sorted(Comparator.comparingInt(SnmpStatus::getIfIndex))
                    .collect(Collectors.toList());
            SnmpTypeModel snmpTypeModel = new SnmpTypeModel(entry.getKey(), sortedSnmpStatusList);
            snmpTypeModelList.add(snmpTypeModel);
        }
        return snmpTypeModelList;
    }

    public CPUDataVO getCpuUtilInfo(String neKey) {

        CPUDataVO cpuObjList = new CPUDataVO();
        List<CPUInfoVO> cpuList = new ArrayList<>();
        List<NmsNeCpu> dbList = cpuRepo.findByNekeyNekeyOrderByNmsNeCpuPKUpdatetimeDesc(neKey);
        for (int i = 0; i < dbList.size(); i++) {
            NmsNeCpu dbObj = dbList.get(i);
            CPUInfoVO cpuObj = new CPUInfoVO();
            String d = dbObj.getNmsNeCpuPK().getUpdatetime() + "";
            String[] newDate = d.split("\\.");
            String finalDate = newDate[0];
            cpuObj.setSno((i + 1) + "");
            cpuObj.setCpuPercent(dbObj.getCpuPercentusage() + "");
            cpuObj.setDatetime(finalDate);
            cpuObj.setNice(dbObj.getNice());
            cpuObj.setWait(dbObj.getWait());
            cpuObj.setHwInteruppt(dbObj.getHwInterrupt());
            cpuObj.setSwInteruppt(dbObj.getSwInterrupt());
            cpuObj.setSystem(dbObj.getSystem());
            cpuObj.setSteal(dbObj.getSteal());
            cpuObj.setUserSpace(dbObj.getUserspace());
            cpuObj.setIdle(dbObj.getIdle());
            cpuList.add(cpuObj);
        }
        cpuObjList.setData(cpuList);
        return cpuObjList;
    }

    public CPUDataVO getCpuUtilInfoPage(String neKey, PageRequest pageRequest) {

        CPUDataVO cpuObjList = new CPUDataVO();
        List<CPUInfoVO> cpuList = new ArrayList<>();
        Page<NmsNeCpu> dbList = cpuRepo.findByNekeyNekeyOrderByNmsNeCpuPKUpdatetimeDesc(neKey, pageRequest);
        int count = 0;
        for (NmsNeCpu dbObj : dbList.getContent()) {
            CPUInfoVO cpuObj = new CPUInfoVO();
            String d = dbObj.getNmsNeCpuPK().getUpdatetime() + "";
            String[] newDate = d.split("\\.");
            String finalDate = newDate[0];
            cpuObj.setSno((count + 1) + "");
            cpuObj.setCpuPercent(dbObj.getCpuPercentusage() + "");
            cpuObj.setDatetime(finalDate);
            cpuObj.setNice(dbObj.getNice());
            cpuObj.setWait(dbObj.getWait());
            cpuObj.setHwInteruppt(dbObj.getHwInterrupt());
            cpuObj.setSwInteruppt(dbObj.getSwInterrupt());
            cpuObj.setSystem(dbObj.getSystem());
            cpuObj.setSteal(dbObj.getSteal());
            cpuObj.setUserSpace(dbObj.getUserspace());
            cpuObj.setIdle(dbObj.getIdle());
            cpuList.add(cpuObj);
            count++;
        }
        cpuObjList.setData(cpuList);
        return cpuObjList;
    }

    public CPUDataVO getCpuUtilInfo10Elements() {

        CPUDataVO cpuObjList = new CPUDataVO();
        List<CPUInfoVO> cpuList = new ArrayList<>();
        List<NmsNeCpu> dbList = cpuRepo.findTop10Elements();
        int count = 0;
        for (NmsNeCpu dbObj : dbList) {
            CPUInfoVO cpuObj = new CPUInfoVO();
            String d = dbObj.getNmsNeCpuPK().getUpdatetime() + "";
            String[] newDate = d.split("\\.");
            String finalDate = newDate[0];
            cpuObj.setSno((count + 1) + "");
            cpuObj.setCpuPercent(dbObj.getCpuPercentusage() + "");
            cpuObj.setDatetime(finalDate);
            cpuObj.setNice(dbObj.getNice());
            cpuObj.setWait(dbObj.getWait());
            cpuObj.setHwInteruppt(dbObj.getHwInterrupt());
            cpuObj.setSwInteruppt(dbObj.getSwInterrupt());
            cpuObj.setSystem(dbObj.getSystem());
            cpuObj.setSteal(dbObj.getSteal());
            cpuObj.setUserSpace(dbObj.getUserspace());
            cpuObj.setIdle(dbObj.getIdle());
            cpuList.add(cpuObj);
            count++;
        }
        cpuObjList.setData(cpuList);
        return cpuObjList;
    }

    public RamDataVO getRamUtilInfo(String neKey) {

        RamDataVO ramObjList = new RamDataVO();
        List<RamInfoVO> ramList = new ArrayList<>();
        List<NmsNeRam> lst = ramRepo.findByNmsNeRamPKNekeyOrderByNmsNeRamPKUpdatetimeDesc(neKey);
        for (int i = 0; i < lst.size(); i++) {
            RamInfoVO ramObj = new RamInfoVO();
            String d = lst.get(i).getNmsNeRamPK().getUpdatetime() + "";
            String[] newDate = d.split("\\.");
            String finalDate = newDate[0];
            ramObj.setSno((1 + i) + "");
            ramObj.setRamUsgPercent(lst.get(i).getRamPercentusage() + "");
            ramObj.setRamUsgMB(lst.get(i).getRamusage() + "");
            ramObj.setDateTime(finalDate);
            ramList.add(ramObj);
        }
        ramObjList.setData(ramList);
        return ramObjList;
    }

    public ResponseEntity<?> getProcessInstalledListByDevice(String neKey) {

        NmsServiceInstallResponsePOJO nmsServiceInstalledPOJO = new NmsServiceInstallResponsePOJO();
        try {
            List<NmsServicePOJO> nmsServicePOJOList = new ArrayList<>();
            List<NmsNeProcesses> lst = nmsNeProcessesRepo.findByNmsNeProcessesPKNekey(neKey);
            for (NmsNeProcesses nmsNeProcesses : lst) {
                try {
                    NmsServicePOJO nmsServicePOJO = new NmsServicePOJO();
                    nmsServicePOJO.setServiceName(nmsNeProcesses.getNmsNeProcessesPK().getProcname());
                    nmsServicePOJO.setServiceStatus(getProcessStatusFromStatusID(nmsNeProcesses.getProcstatus()));
                    nmsServicePOJOList.add(nmsServicePOJO);
                } catch (Exception ex) {
                    logger.error("[getProcessInstalledListByDevice]: Inappropriate Data " + ex.getMessage());
                }
            }
            nmsServiceInstalledPOJO.setData(nmsServicePOJOList);
            nmsServiceInstalledPOJO.setType(MessageStringConstants.SUCCESS);
            nmsServiceInstalledPOJO.setRemarks(MessageStringConstants.DATA_FETCHED);
            return ResponseEntity.ok(nmsServiceInstalledPOJO);
        } catch (Exception ex) {
            nmsServiceInstalledPOJO.setType(MessageStringConstants.FAILED);
            nmsServiceInstalledPOJO.setRemarks(MessageStringConstants.ERROR_OCCURRED + ex.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(nmsServiceInstalledPOJO);
        }
    }

    public Map<String, Object> getAlarmPieChartDataByDevice(String neKey) {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            List<AlarmSideBarPieModel> alarmSideBarPieModelList = new ArrayList<>();
            Map<String, Object> severityMap = new HashMap<>();
            List<Object[]> severityCountList = alarmRepo.getSeverityCountByNekey(neKey);
            for (String mapKey : Global.id_alarmSeverityMap.keySet()) {
                severityMap.put(mapKey, null);
            }
            for (Object[] severityCount : severityCountList) {
                if (severityMap.containsKey(severityCount[0].toString())) {
                    AlarmSideBarPieModel alarmSideBarPieModel = new AlarmSideBarPieModel();
                    alarmSideBarPieModel.setSeverity(Global.id_alarmSeverityMap.get(severityCount[0].toString()).getDescription());
                    alarmSideBarPieModel.setCount(severityCount[1].toString());
                    severityMap.replace(severityCount[0].toString(), alarmSideBarPieModel);
                    alarmSideBarPieModelList.add(alarmSideBarPieModel);
                }
            }
            for (Map.Entry<String, Object> entry : severityMap.entrySet()) {
                if (entry.getValue() == null) {
                    AlarmSideBarPieModel alarmSideBarPieModel = new AlarmSideBarPieModel();
                    alarmSideBarPieModel.setSeverity(Global.id_alarmSeverityMap.get(entry.getKey()).getDescription());
                    alarmSideBarPieModel.setCount("0");
                    alarmSideBarPieModelList.add(alarmSideBarPieModel);
                }
            }
            returnMap.put(MessageStringConstants.DATA, alarmSideBarPieModelList);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch (Exception ex) {
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex);
            return returnMap;
        }
    }

    public String getProcessStatusFromStatusID(Short status) {

        if (status != null) {
            switch (status) {
                case 1:
                    return MessageStringConstants.UP;
                case 2:
                    return MessageStringConstants.DOWN;
            }
        }
        return MessageStringConstants.DOWN;
    }

    public Map<String, Object> getCurrentRamUtilization(String neKey) {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            List<NmsNeRam> lst = ramRepo.findByNmsNeRamPKNekeyOrderByNmsNeRamPKUpdatetimeDesc(neKey);
            if (lst.isEmpty()) {
                returnMap.put(MessageStringConstants.DATA, null);
                returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_NOT_FOUND);
            } else {
                returnMap.put(MessageStringConstants.DATA, lst.get(0).getRamPercentusage());
                returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_FETCHED);
            }
            return returnMap;
        } catch (Exception ex) {
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex.getMessage());
            return returnMap;
        }
    }

    public Map<String, Object> getCurrentCpuUtilization(String neKey) {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            List<NmsNeCpu> lst = cpuRepo.findByNekeyNekeyOrderByNmsNeCpuPKUpdatetimeDesc(neKey);
            if (lst.isEmpty()) {
                returnMap.put(MessageStringConstants.DATA, null);
                returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_NOT_FOUND);
            } else {
                returnMap.put(MessageStringConstants.DATA, lst.get(0).getCpuPercentusage());
                returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_FETCHED);
            }
            return returnMap;
        } catch (Exception ex) {
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex.getMessage());
            return returnMap;
        }
    }

    public RamDataVO getRamUtilInfoPage(String neKey, PageRequest pageRequest) {

        RamDataVO ramObjList = new RamDataVO();
        List<RamInfoVO> ramList = new ArrayList<>();
        Page<NmsNeRam> lst = ramRepo.findByNmsNeRamPKNekeyOrderByNmsNeRamPKUpdatetimeDesc(neKey, pageRequest);
        int count = 0;
        for (NmsNeRam obj : lst.getContent()) {
            RamInfoVO ramObj = new RamInfoVO();
            String d = obj.getNmsNeRamPK().getUpdatetime() + "";
            String[] newDate = d.split("\\.");
            String finalDate = newDate[0];
            ramObj.setSno((1 + count) + "");
            ramObj.setRamUsgPercent(obj.getRamPercentusage() + "");
            ramObj.setRamUsgMB(obj.getRamusage() + "");
            ramObj.setDateTime(finalDate);
            ramList.add(ramObj);
            count++;
        }
        ramObjList.setData(ramList);
        return ramObjList;
    }

    public RamDataVO getRamUtilInfo10Elements() {

        RamDataVO ramObjList = new RamDataVO();
        List<RamInfoVO> ramList = new ArrayList<>();
        List<NmsNeRam> lst = ramRepo.findTop10Elements();
        int count = 0;
        for (NmsNeRam obj : lst) {
            RamInfoVO ramObj = new RamInfoVO();
            String d = obj.getNmsNeRamPK().getUpdatetime() + "";
            String[] newDate = d.split("\\.");
            String finalDate = newDate[0];
            ramObj.setSno((1 + count) + "");
            ramObj.setRamUsgPercent(obj.getRamPercentusage() + "");
            ramObj.setRamUsgMB(obj.getRamusage() + "");
            ramObj.setDateTime(finalDate);
            ramList.add(ramObj);
            count++;
        }
        ramObjList.setData(ramList);
        return ramObjList;
    }

    public HddUtilInfoVO getHddUtilInfo(String neKey) {

        HddUtilInfoVO hddObjList = new HddUtilInfoVO();
        List<HddInfoVO> infoHdd = new ArrayList<>();
        List<NmsNeHdd> lst = hddRepo.findBynekeyNekey(neKey);
        for (NmsNeHdd nmsNeHdd : lst) {
            HddInfoVO hddInfo = new HddInfoVO();
            hddInfo.setHddNo(nmsNeHdd.getHddno() + "");
            hddInfo.setFileSys(nmsNeHdd.getFilesysname());
            hddInfo.setHddUtil(nmsNeHdd.getDiskutil());
            hddInfo.setMountPath(nmsNeHdd.getMounton());
            hddInfo.setUsage(nmsNeHdd.getUsagePercent());
            hddInfo.setSize(nmsNeHdd.getTotalsize());
            hddInfo.setUpdate_time(nmsNeHdd.getNmsNeHddPK().getUpdatetime().toString());
            infoHdd.add(hddInfo);
        }
        hddObjList.setData(infoHdd);
        return hddObjList;
    }

    public HddUtilInfoVO getHddUtilInfoPage(String neKey, PageRequest pageRequest) {

        HddUtilInfoVO hddObjList = new HddUtilInfoVO();
        List<HddInfoVO> infoHdd = new ArrayList<>();
        Page<NmsNeHdd> lst = hddRepo.findBynekeyNekeyOrderByNmsNeHddPKUpdatetimeDesc(neKey, pageRequest);
        for (NmsNeHdd nmsNeHdd : lst.getContent()) {
            HddInfoVO hddInfo = new HddInfoVO();
            hddInfo.setHddNo(nmsNeHdd.getHddno() + "");
            hddInfo.setFileSys(nmsNeHdd.getFilesysname());
            hddInfo.setHddUtil(nmsNeHdd.getDiskutil());
            hddInfo.setMountPath(nmsNeHdd.getMounton());
            hddInfo.setUsage(nmsNeHdd.getUsagePercent());
            hddInfo.setSize(nmsNeHdd.getTotalsize());
            hddInfo.setUpdate_time(nmsNeHdd.getNmsNeHddPK().getUpdatetime().toString());
            infoHdd.add(hddInfo);
        }
        hddObjList.setData(infoHdd);
        return hddObjList;
    }

    public HddUtilInfoVO getHddUtilInfo10Elements() {

        HddUtilInfoVO hddObjList = new HddUtilInfoVO();
        List<HddInfoVO> infoHdd = new ArrayList<>();
        List<NmsNeHdd> lst = hddRepo.findTop10Elements();
        for (NmsNeHdd nmsNeHdd : lst) {
            HddInfoVO hddInfo = new HddInfoVO();
            hddInfo.setHddNo(nmsNeHdd.getHddno() + "");
            hddInfo.setFileSys(nmsNeHdd.getFilesysname());
            hddInfo.setHddUtil(nmsNeHdd.getDiskutil());
            hddInfo.setMountPath(nmsNeHdd.getMounton());
            hddInfo.setUsage(nmsNeHdd.getUsagePercent());
            hddInfo.setSize(nmsNeHdd.getTotalsize());
            hddInfo.setUpdate_time(nmsNeHdd.getNmsNeHddPK().getUpdatetime().toString());
            infoHdd.add(hddInfo);
        }
        hddObjList.setData(infoHdd);
        return hddObjList;
    }

    public LineChartVO getInterfaceChartDetail(InterfaceChart message) throws ParseException {

        logger.info("INTERFACE CHART DETAIL OPERATION STARTED !!");
        short ifTableType = Short.parseShort(message.getIfTableType());
        LineChartVO chartData = new LineChartVO();
        switch (ifTableType) {
            case SnmpConstant.KEY_IF_INDEX:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfIndexLineChartBetweenDate(message);
                } else {
                    chartData = getIfIndexLineChartOfSpecificIfIndexBetweenDate(message);
                }
                break;
            case SnmpConstant.KEY_IF_TYPE:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfTypeLineChartBetweenDate(message);
                } else {
                    chartData = getIfTypeLineChartOfSpecificIfIndexBetweenDate(message);
                }
                break;
            case SnmpConstant.KEY_IF_MTU:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfMtuLineChartBetweenDate(message);
                } else {
                    chartData = getIfMtuLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_SPEED:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfSpeedLineChartBetweenDate(message);
                } else {
                    chartData = getIfSpeedLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_ADMIN_STATUS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfAdminStatusLineChartBetweenDate(message);
                } else {
                    chartData = getIfAdminStatusLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_OPER_STATUS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfOperStatusLineChartBetweenDate(message);
                } else {
                    chartData = getIfOperStatusLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_LAST_CHANGE:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfLastChangeLineChartBetweenDate(message);
                } else {
                    chartData = getIfLastChangeLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_IN_OCTETS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfInOctetsLineChartBetweenDate(message);
                } else {
                    chartData = getIfInOctetsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_IN_U_CAST_PKTS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfInUcastPktsLineChartBetweenDate(message);
                } else {
                    chartData = getIfInUcastPktsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_IN_NU_CAST_PKTS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfInNUcastPktsLineChartBetweenDate(message);
                } else {
                    chartData = getIfInNUcastPktsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_IN_DISCARDS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfInDiscardsLineChartBetweenDate(message);
                } else {
                    chartData = getIfInDiscardsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_IN_ERRORS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfInErrorsLineChartBetweenDate(message);
                } else {
                    chartData = getIfInErrorsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_IN_UNKNOWN_PROTOS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfInUnknownProtosLineChartBetweenDate(message);
                } else {
                    chartData = getIfInUnknownProtosLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_OUT_OCTETS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfOutOctetsLineChartBetweenDate(message);
                } else {
                    chartData = getIfOutOctetsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_OUT_U_CAST_PKTS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfOutUcastPktsLineChartBetweenDate(message);
                } else {
                    chartData = getIfOutUcastPktsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_OUT_NU_CAST_PKTS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfOutNUcastPktsLineChartBetweenDate(message);
                } else {
                    chartData = getIfOutNUcastPktsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_OUT_DISCARDS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfOutDiscardsLineChartBetweenDate(message);
                } else {
                    chartData = getIfOutDiscardsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_OUT_ERRORS:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfOutErrorsLineChartBetweenDate(message);
                } else {
                    chartData = getIfOutErrorsLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            case SnmpConstant.KEY_IF_OUT_Q_LEN:
                if (message.getIfIndex().isEmpty()) {
                    chartData = getIfOutQlenLineChartBetweenDate(message);
                } else {
                    chartData = getIfOutQlenLineChartOfSpecificIfIndexBetweenDate(message);
                }

                break;
            default:
                logger.info("The Chart info(ifSpecific, ifPhysAddress, ifDescr) cannot be displayed!!!");
        }
        logger.info("INTERFACE CHART DETAIL OPERATION ENDED : " + chartData);
        return chartData;
    }

    private Date calculateStartDate(InterfaceChart message, DateFormat formatter) throws ParseException {
        Date startDate;
        if (!Objects.equals(message.getFromDate(), "") && !Objects.equals(message.getToDate(), "")) {
            Date fromDate = formatter.parse(message.getFromDate());
            Date toDate = formatter.parse(message.getToDate());
            long differenceInDaysToCheck = getDateDifferenceInDays(fromDate, toDate);
            if (differenceInDaysToCheck > 7) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(fromDate);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                startDate = calendar.getTime();
            } else {
                startDate = fromDate;
            }
        } else if (Objects.equals(message.getFromDate(), "") && !Objects.equals(message.getToDate(), "")) { // fromDate is null
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.YEAR, -1);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            startDate = calendar.getTime();
        } else if (!Objects.equals(message.getFromDate(), "") && Objects.equals(message.getToDate(), "")) { // toDate is null
            Date fromDate = formatter.parse(message.getFromDate());
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(fromDate);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            startDate = calendar.getTime();
        } else { // fromDate and toDate is null
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.YEAR, -1);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            startDate = calendar.getTime();
        }
        return startDate;
    }

    private Date calculateEndDate(InterfaceChart message, DateFormat formatter) throws ParseException {
        Date endDate;
        if (!Objects.equals(message.getFromDate(), "") && !Objects.equals(message.getToDate(), "")) {
            Date fromDate = formatter.parse(message.getFromDate());
            Date toDate = formatter.parse(message.getToDate());
            long differenceInDaysToCheck = getDateDifferenceInDays(fromDate, toDate);
            if (differenceInDaysToCheck > 7) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(toDate);
                calendar.set(Calendar.HOUR_OF_DAY, 23);
                calendar.set(Calendar.MINUTE, 59);
                calendar.set(Calendar.SECOND, 59);
                calendar.set(Calendar.MILLISECOND, 999);
                endDate = calendar.getTime();
            } else {
                endDate = toDate;
            }
        } else if (Objects.equals(message.getFromDate(), "") && !Objects.equals(message.getToDate(), "")) { // fromDate is null
            Date toDate = formatter.parse(message.getToDate());
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(toDate);
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            calendar.set(Calendar.MILLISECOND, 999);
            endDate = calendar.getTime();
        } else { // toDate is null or both fromDate and toDate are null
            endDate = new Date();
        }
        return endDate;
    }

    public LineChartVO getIfAdminStatusLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfAdminStatus> lst = adminStatusRepo.findByIfAdminStatusPKNeKeyAndIfAdminStatusPKUpdatedOnBetweenOrderByIfAdminStatusPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfAdminStatus ifAdminStatus : lst) {
            dataListY.add(ifAdminStatus.getParamValue());
            timeListX.add(formatter.format(ifAdminStatus.getIfAdminStatusPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfAdminStatusLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = adminStatusRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = adminStatusRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = adminStatusRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = adminStatusRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = adminStatusRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfAdminStatusLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = adminStatusRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = adminStatusRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = adminStatusRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = adminStatusRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = adminStatusRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfIndexLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfIndex> lst = indexRepo.findByIfIndexPKNeKeyAndIfIndexPKUpdatedOnBetweenOrderByIfIndexPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfIndex ifIndex : lst) {
            dataListY.add(ifIndex.getParamValue());
            timeListX.add(formatter.format(ifIndex.getIfIndexPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfIndexLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = indexRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = indexRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = indexRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = indexRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = indexRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfIndexLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = indexRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = indexRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = indexRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = indexRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = indexRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInDiscardsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfInDiscards> lst = inDiscardsRepo.findByIfInDiscardsPKNeKeyAndIfInDiscardsPKUpdatedOnBetweenOrderByIfInDiscardsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfInDiscards ifInDiscards : lst) {
            dataListY.add(ifInDiscards.getParamValue());
            timeListX.add(formatter.format(ifInDiscards.getIfInDiscardsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInDiscardsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inDiscardsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inDiscardsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inDiscardsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inDiscardsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inDiscardsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInDiscardsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inDiscardsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inDiscardsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inDiscardsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inDiscardsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inDiscardsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInErrorsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfInErrors> lst = inErrorsRepo.findByIfInErrorsPKNeKeyAndIfInErrorsPKUpdatedOnBetweenOrderByIfInErrorsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfInErrors ifInErrors : lst) {
            dataListY.add(ifInErrors.getParamValue());
            timeListX.add(formatter.format(ifInErrors.getIfInErrorsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInErrorsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inErrorsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inErrorsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inErrorsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inErrorsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inErrorsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInErrorsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inErrorsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inErrorsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inErrorsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inErrorsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inErrorsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInNUcastPktsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfInNUcastPkts> lst = inNUcastPktsRepo.findByIfInNUcastPktsPKNeKeyAndIfInNUcastPktsPKUpdatedOnBetweenOrderByIfInNUcastPktsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfInNUcastPkts ifInNUcastPkts : lst) {
            dataListY.add(ifInNUcastPkts.getParamValue());
            timeListX.add(formatter.format(ifInNUcastPkts.getIfInNUcastPktsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInNUcastPktsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inNUcastPktsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inNUcastPktsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inNUcastPktsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inNUcastPktsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inNUcastPktsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInNUcastPktsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inNUcastPktsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inNUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inNUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inNUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inNUcastPktsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInOctetsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfInOctets> lst = inOctetsRepo.findByIfInOctetsPKNeKeyAndIfInOctetsPKUpdatedOnBetweenOrderByIfInOctetsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfInOctets ifInOctets : lst) {
            dataListY.add(ifInOctets.getParamValue());
            timeListX.add(formatter.format(ifInOctets.getIfInOctetsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInOctetsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inOctetsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inOctetsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inOctetsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inOctetsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inOctetsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInOctetsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inOctetsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inOctetsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inOctetsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inOctetsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inOctetsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInUcastPktsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfInUcastPkts> lst = inUcastPktsRepo.findByIfInUcastPktsPKNeKeyAndIfInUcastPktsPKUpdatedOnBetweenOrderByIfInUcastPktsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfInUcastPkts ifInUcastPkts : lst) {
            dataListY.add(ifInUcastPkts.getParamValue());
            timeListX.add(formatter.format(ifInUcastPkts.getIfInUcastPktsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInUcastPktsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inUcastPktsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inUcastPktsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inUcastPktsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inUcastPktsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inUcastPktsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInUcastPktsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inUcastPktsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inUcastPktsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInUnknownProtosLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfInUnknownProtos> lst = inUnknownProtosRepo.findByIfInUnknownProtosPKNeKeyAndIfInUnknownProtosPKUpdatedOnBetweenOrderByIfInUnknownProtosPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfInUnknownProtos ifInUnknownProtos : lst) {
            dataListY.add(ifInUnknownProtos.getParamValue());
            timeListX.add(formatter.format(ifInUnknownProtos.getIfInUnknownProtosPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInUnknownProtosLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inUnknownProtosRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inUnknownProtosRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inUnknownProtosRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inUnknownProtosRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inUnknownProtosRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfInUnknownProtosLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = inUnknownProtosRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = inUnknownProtosRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = inUnknownProtosRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = inUnknownProtosRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = inUnknownProtosRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }


    public LineChartVO getIfLastChangeLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfLastChange> lst = lastChangeRepo.findByIfLastChangePKNeKeyAndIfLastChangePKUpdatedOnBetweenOrderByIfLastChangePKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfLastChange ifInUnknownProtos : lst) {
            dataListY.add(ifInUnknownProtos.getParamValue());
            timeListX.add(formatter.format(ifInUnknownProtos.getIfLastChangePK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfLastChangeLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = lastChangeRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = lastChangeRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = lastChangeRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = lastChangeRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = lastChangeRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfLastChangeLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = lastChangeRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = lastChangeRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = lastChangeRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = lastChangeRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = lastChangeRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }


    public LineChartVO getIfMtuLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfMtu> lst = mtuRepo.findByIfMtuPKNeKeyAndIfMtuPKUpdatedOnBetweenOrderByIfMtuPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfMtu ifMtu : lst) {
            dataListY.add(ifMtu.getParamValue());
            timeListX.add(formatter.format(ifMtu.getIfMtuPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfMtuLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = mtuRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = mtuRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = mtuRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = mtuRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = mtuRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }


    public LineChartVO getIfMtuLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = mtuRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = mtuRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = mtuRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = mtuRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = mtuRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }


    public LineChartVO getIfOperStatusLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfOperStatus> lst = operStatusRepo.findByIfOperStatusPKNeKeyAndIfOperStatusPKUpdatedOnBetweenOrderByIfOperStatusPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfOperStatus ifOperStatus : lst) {
            dataListY.add(ifOperStatus.getParamValue());
            timeListX.add(formatter.format(ifOperStatus.getIfOperStatusPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOperStatusLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = operStatusRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = operStatusRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = operStatusRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = operStatusRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = operStatusRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOperStatusLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = operStatusRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = operStatusRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = operStatusRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = operStatusRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = operStatusRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutDiscardsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfOutDiscards> lst = outDiscardsRepo.findByIfOutDiscardsPKNeKeyAndIfOutDiscardsPKUpdatedOnBetweenOrderByIfOutDiscardsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfOutDiscards ifOutDiscards : lst) {
            dataListY.add(ifOutDiscards.getParamValue());
            timeListX.add(formatter.format(ifOutDiscards.getIfOutDiscardsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutDiscardsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outDiscardsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outDiscardsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outDiscardsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outDiscardsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outDiscardsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutDiscardsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outDiscardsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outDiscardsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outDiscardsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outDiscardsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outDiscardsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutErrorsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfOutErrors> lst = outErrorsRepo.findByIfOutErrorsPKNeKeyAndIfOutErrorsPKUpdatedOnBetweenOrderByIfOutErrorsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfOutErrors ifOutErrors : lst) {
            dataListY.add(ifOutErrors.getParamValue());
            timeListX.add(formatter.format(ifOutErrors.getIfOutErrorsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutErrorsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outErrorsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outErrorsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outErrorsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outErrorsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outErrorsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutErrorsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outErrorsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outErrorsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outErrorsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outErrorsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outErrorsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }


    public LineChartVO getIfOutNUcastPktsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfOutNUcastPkts> lst = outNUcastPktsRepo.findByIfOutNUcastPktsPKNeKeyAndIfOutNUcastPktsPKUpdatedOnBetweenOrderByIfOutNUcastPktsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfOutNUcastPkts ifOutDiscards : lst) {
            dataListY.add(ifOutDiscards.getParamValue());
            timeListX.add(formatter.format(ifOutDiscards.getIfOutNUcastPktsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutNUcastPktsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outNUcastPktsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outNUcastPktsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outNUcastPktsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outNUcastPktsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outNUcastPktsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutNUcastPktsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outNUcastPktsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outNUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outNUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outNUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outNUcastPktsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutOctetsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfOutOctets> lst = outOctetsRepo.findByIfOutOctetsPKNeKeyAndIfOutOctetsPKUpdatedOnBetweenOrderByIfOutOctetsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfOutOctets ifOutOctets : lst) {
            dataListY.add(ifOutOctets.getParamValue());
            timeListX.add(formatter.format(ifOutOctets.getIfOutOctetsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutOctetsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outOctetsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outOctetsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outOctetsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outOctetsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outOctetsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutOctetsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outOctetsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outOctetsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outOctetsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outOctetsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outOctetsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutQlenLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfOutQlen> lst = outQlenRepo.findByIfOutQlenPKNeKeyAndIfOutQlenPKUpdatedOnBetweenOrderByIfOutQlenPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfOutQlen ifOutQlen : lst) {
            dataListY.add(ifOutQlen.getParamValue());
            timeListX.add(formatter.format(ifOutQlen.getIfOutQlenPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutQlenLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outQlenRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outQlenRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outQlenRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outQlenRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outQlenRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutQlenLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outQlenRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outQlenRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outQlenRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outQlenRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outQlenRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutUcastPktsLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfOutUcastPkts> lst = outUcastPktsRepo.findByIfOutUcastPktsPKNeKeyAndIfOutUcastPktsPKUpdatedOnBetweenOrderByIfOutUcastPktsPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfOutUcastPkts ifOutQlen : lst) {
            dataListY.add(ifOutQlen.getParamValue());
            timeListX.add(formatter.format(ifOutQlen.getIfOutUcastPktsPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutUcastPktsLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outUcastPktsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outUcastPktsRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outUcastPktsRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outUcastPktsRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outUcastPktsRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfOutUcastPktsLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = outUcastPktsRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = outUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = outUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = outUcastPktsRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = outUcastPktsRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfSpeedLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfSpeed> lst = speedRepo.findByIfSpeedPKNeKeyAndIfSpeedPKUpdatedOnBetweenOrderByIfSpeedPKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfSpeed ifSpeed : lst) {
            dataListY.add(ifSpeed.getParamValue());
            timeListX.add(formatter.format(ifSpeed.getIfSpeedPK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfSpeedLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = speedRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = speedRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = speedRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = speedRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = speedRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfSpeedLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = speedRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = speedRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = speedRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = speedRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = speedRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfTypeLineChartSpecificDate(SpecificDateModel message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd");
        Date date = formatter1.parse(message.getDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();
        List<IfType> lst = typeRepo.findByIfTypePKNeKeyAndIfTypePKUpdatedOnBetweenOrderByIfTypePKUpdatedOnDesc(message.getNekey(), startDate, endDate);
        for (IfType ifType : lst) {
            dataListY.add(ifType.getParamValue());
            timeListX.add(formatter.format(ifType.getIfTypePK().getUpdatedOn()));
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfTypeLineChartBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = typeRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = typeRepo.findAverageSwitchPercentageByDay(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = typeRepo.findAverageSwitchPercentageByHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = typeRepo.findAverageSwitchPercentageByHalfHour(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = typeRepo.findAverageSwitchPercentageByMinute(message.getNekey(), startDate, endDate);
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public LineChartVO getIfTypeLineChartOfSpecificIfIndexBetweenDate(InterfaceChart message) throws ParseException {

        LineChartVO chartData = new LineChartVO();
        List<String> dataListY = new ArrayList<>();
        List<String> timeListX = new ArrayList<>();
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate, endDate;
        if (message.getFromDate() == null || message.getFromDate().isEmpty()) {
            startDate = typeRepo.findOldestDateByNeKey(message.getNekey(), message.getIfIndex());
            if (startDate != null) {
                message.setFromDate(formatter.format(startDate));
            }
        }
        startDate = calculateStartDate(message, formatter);
        endDate = calculateEndDate(message, formatter);
        long differenceInDays = getDateDifferenceInDays(startDate, endDate);
        if (differenceInDays >= 365) { // 1 Year and more
            List<Object[]> lst = typeRepo.findAverageSwitchPercentageSpecificToIfIndexByDay(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " 00:00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 30) { // 1 Month and more
            List<Object[]> lst = typeRepo.findAverageSwitchPercentageSpecificToIfIndexByHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[2];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":00:00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays >= 1) { // 1 Day and more
            List<Object[]> lst = typeRepo.findAverageSwitchPercentageSpecificToIfIndexByHalfHour(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[3];
                dataListY.add(averageValue.toString());
                String dateResult = row[0] + " " + row[1] + ":" + row[2] + ":00";
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        } else if (differenceInDays == 0) { // 0 Day
            List<Object[]> lst = typeRepo.findSwitchPercentageSpecificToIfIndexBySpecificDate(message.getNekey(), startDate, endDate, message.getIfIndex());
            for (Object[] row : lst) {
                BigDecimal averageValue = (BigDecimal) row[1];
                dataListY.add(averageValue.toString());
                String dateResult = row[0].toString();
                timeListX.add(formatter.format(formatter.parse(dateResult)));
            }
        }
        chartData.setDataListY(dataListY);
        chartData.setTimeListX(timeListX);
        return chartData;
    }

    public GenericResponse<?> getDetailedCurrentHddUtilization(String neKey) {
        try {
            var responseFromDB = nmsNeDeviceStatsRepo.findByNmsNeDetailNekey(neKey);
            if (responseFromDB.isEmpty() || responseFromDB.getFirst() == null) {
                throw new Exception(MessageStringConstants.DATA_NOT_FOUND);
            }
            return new GenericResponse<>(MessageStringConstants.SUCCESS, MessageStringConstants.DATA_FETCHED, responseFromDB.getFirst().getHddUsagePercent());
        } catch (Exception ex) {
            return new GenericResponse<>(MessageStringConstants.FAILED, ex.getMessage(), null);
        }
    }

    public Map<String, Object> getDeviceSidebarPieData() {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            List<DeviceSidebarPieModel> deviceSidebarPieModelList = new ArrayList<>();
            Map<String, Object> statusMap = new HashMap<>();
            List<Object[]> statusCountList = nmsNeDetailRepo.countByStatus();
            for (String mapKey : Global.id_deviceStatusMap.keySet()) {
                statusMap.put(mapKey, null);
            }
            for (Object[] statusCount : statusCountList) {
                if (statusMap.containsKey(statusCount[0].toString())) {
                    DeviceSidebarPieModel deviceSidebarPieModel = new DeviceSidebarPieModel();
                    deviceSidebarPieModel.setStatus(Global.id_deviceStatusMap.get(statusCount[0].toString()).getDescription());
                    deviceSidebarPieModel.setCount(statusCount[1].toString());
                    statusMap.replace(statusCount[0].toString(), deviceSidebarPieModel);
                    deviceSidebarPieModelList.add(deviceSidebarPieModel);
                }
            }
            for (Map.Entry<String, Object> entry : statusMap.entrySet()) {
                if (entry.getValue() == null) {
                    DeviceSidebarPieModel deviceSidebarPieModel = new DeviceSidebarPieModel();
                    deviceSidebarPieModel.setStatus(Global.id_deviceStatusMap.get(entry.getKey()).getDescription());
                    deviceSidebarPieModel.setCount("0");
                    deviceSidebarPieModelList.add(deviceSidebarPieModel);
                }
            }
            returnMap.put(MessageStringConstants.DATA, deviceSidebarPieModelList);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch (Exception ex) {
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex);
            return returnMap;
        }
    }

    public Map<String, Object> getDeviceSidebarHorizontalData() {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            List<Object[]> typeStatusCountList = nmsNeDetailRepo.countByTypeAndItsStatus();
            List<DeviceSidebarHorizontalResponseModel> deviceSidebarHorizontalResponseModelList = new ArrayList<>();
            for (Map.Entry<String, NmsNeTypes> entry : Global.neType_NmsNeType_map.entrySet()) {
                List<DeviceSidebarHorizontalModel> deviceSidebarHorizontalModelList = new ArrayList<>();

                DeviceSidebarHorizontalResponseModel deviceSidebarHorizontalResponseModel = new DeviceSidebarHorizontalResponseModel();
                deviceSidebarHorizontalResponseModel.setDeviceTypeStr(entry.getValue().getNeDesc());
                deviceSidebarHorizontalResponseModel.setDeviceType(entry.getValue().getNeType().toString());
                Map<String, Object> statusMap = new HashMap<>();
                for (String mapKey : Global.id_deviceStatusMap.keySet()) {
                    statusMap.put(mapKey,
                            new DeviceSidebarHorizontalModel(Global.id_deviceStatusMap.get(mapKey).getDescription(), "0",
                                    Global.id_deviceStatusMap.get(mapKey).getColor()));
                }
                logger.info("ID -> DEVICE STATUS map : " + statusMap);
                for (Object[] statusCount : typeStatusCountList) {
                    logger.info("STATUS Count : " + statusCount[0]);
                    logger.info("DEVICE TYPE : " + entry.getValue().getNeType());
                    String status = statusCount[1].toString();
                    if (entry.getValue().getNeType() == statusCount[0]) {
                        if (statusMap.containsKey(statusCount[1].toString())) {
                            DeviceSidebarHorizontalModel model = (DeviceSidebarHorizontalModel) statusMap.get(status);
                            model.setStatus(Global.id_deviceStatusMap.get(status).getDescription());
                            model.setPercentage(Long.toString(((Long) statusCount[2] * 100) / (Long) statusCount[3]));
                            model.setColor(Global.id_deviceStatusMap.get(status).getColor());
                        }
                    }
                }
                for (String mapKey : Global.id_deviceStatusMap.keySet()) {
                    deviceSidebarHorizontalModelList.add((DeviceSidebarHorizontalModel) statusMap.get(mapKey));
                }
                deviceSidebarHorizontalResponseModel.setData(deviceSidebarHorizontalModelList);
                deviceSidebarHorizontalResponseModelList.add(deviceSidebarHorizontalResponseModel);
            }
            returnMap.put(MessageStringConstants.DATA, deviceSidebarHorizontalResponseModelList);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch (Exception ex) {
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex.getMessage());
            return returnMap;
        }
    }

}
