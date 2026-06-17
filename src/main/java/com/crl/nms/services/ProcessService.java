package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.model.AddProcess;
import com.crl.nms.model.NmsNeDetailModel;
import com.crl.nms.model.Valid;
import com.crl.nms.repository.NmsInfoEventRepo;
import com.crl.nms.repository.NmsNeProcessesRepo;
import com.crl.nms.utility.AppConstant;
import com.crl.nms.utility.AppNmsUtility;
import com.crl.nms.vo.EmsWebUserVO;
import com.crl.nms.vo.NeProcessDetailsDataVO;
import com.crl.nms.vo.NeProcessDetailsVO;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Sneha Prajapati
 */

@Service
@Transactional
public class ProcessService {

    @Autowired
    NmsNeProcessesRepo nmsNeProcessesRepo;

    @Autowired
    NmsInfoEventRepo nmsInfoEventRepo;

    private static final Logger logger = LoggerFactory.getLogger(ProcessService.class);

    public NeProcessDetailsDataVO getProcessList() {
        List<NeProcessDetailsVO> procList = new ArrayList<>();
        NeProcessDetailsDataVO neObjInfo = new NeProcessDetailsDataVO();
        try{

            List<NmsNeProcesses> neProcessListDB = nmsNeProcessesRepo.findAll();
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
        }catch (Exception e){
            logger.error(e.getMessage());
        }
        return neObjInfo;
    }

    public NmsNeProcesses processMonitoringAdd(AddProcess object) {

        NmsNeProcesses infoObj = new NmsNeProcesses();
        NmsNeProcessesPK key = new NmsNeProcessesPK();
        key.setProcname(object.getProcessName());
        key.setNekey(object.getNeKey());
        infoObj.setProcpath(object.processPath);
        infoObj.setNmsNeProcessesPK(key);
        nmsNeProcessesRepo.save(infoObj);
        return infoObj;
    }

    public NmsNeProcesses processMonitoringEdit(AddProcess object) {

        NmsNeProcessesPK key = new NmsNeProcessesPK();
        key.setProcname(object.getProcessName());
        key.setNekey(object.getNeKey());
        Optional<NmsNeProcesses> neObj = nmsNeProcessesRepo.findById(key);
        if(neObj.isPresent()){
            neObj.get().setProcpath(object.processPath);
            nmsNeProcessesRepo.save(neObj.get());
            return neObj.get();
        }
        return null;
    }

    public NmsNeProcesses processMonitoringDelete(AddProcess object) {

        NmsNeProcessesPK key = new NmsNeProcessesPK();
        key.setProcname(object.getProcessName());
        key.setNekey(object.getNeKey());
        Optional<NmsNeProcesses> neObj = nmsNeProcessesRepo.findById(key);
        if(neObj.isPresent()){
            nmsNeProcessesRepo.deleteById(key);
            return neObj.get();
        } else {
            return null;
        }
    }

    public Valid validateProcessName(String processName, String deviceName) {

        List<NmsNeProcesses> processList = nmsNeProcessesRepo.findAll();
        Valid obj = new Valid();
        for (NmsNeProcesses nmsNeProcesses : processList) {
            obj.setValid(!nmsNeProcesses.getNmsNeProcessesPK().getNekey().equals(deviceName) || !nmsNeProcesses.getNmsNeProcessesPK().getProcname().equals(processName));
        }
        return obj;
    }

    public void userLogNEProcess(EmsWebUserVO user, AddProcess object, String operation) {

        String firstname;
        if(user.getFirstname()==null || user.getFirstname().isEmpty()){
            firstname="NA";
        }else {
            firstname=user.getFirstname();
        }
        String activityDesc = (firstname + " " + operation + " " + object.getProcessName() + " process ").toUpperCase();
        NmsInfoEvents infoObj = new NmsInfoEvents();
        infoObj.setActivityDesc(activityDesc);
        infoObj.setNekey(object.getNeKey());
        infoObj.setAckFlag(AppConstant.UNSEEN);
        NmsInfoEventsPK infoPKObj = new NmsInfoEventsPK();
        infoPKObj.setRecvDatetime(AppNmsUtility.returnCurrUtilDate_Sec());
        infoPKObj.setEmail(user.getEmail());
        infoObj.setNmsInfoEventsPK(infoPKObj);
        infoObj.setFirstname(user.getFirstname());
        infoObj.setLastname(user.getLastname());
        nmsInfoEventRepo.save(infoObj);
    }
}
