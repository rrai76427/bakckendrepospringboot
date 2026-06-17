package com.crl.nms.utility;

import com.crl.nms.global.Global;
import java.util.Date;

/**
 *
 * @author Sneha Prajapati
 */
public class AppNmsUtility {

    static String[] faultStatusStr = new String[]{"ALL", "OPEN", "AUTO ESCLATION", "MANUAL ESCALATE", "AUTO CLOSE", "MANUAL CLOSE"};

    public static String getStatusColor(short status) {

        return switch (status) {
            case AppConstant.HEALTHY -> "green";
            case AppConstant.PARTIALLY_HEALTHY -> "coral";
            case AppConstant.NOT_HEALTHY -> "red";
            default -> "";
        };
    }

    public static String getStatusStr(short status) {

        return switch (status) {
            case AppConstant.HEALTHY -> "HEALTHY";
            case AppConstant.PARTIALLY_HEALTHY -> "PARTIALLY HEALTHY";
            case AppConstant.NOT_HEALTHY -> "NOT HEALTHY";
            default -> "";
        };
    }

    public static String getDeviceTypeStr(short deviceType) {

        return switch (deviceType) {
            case AppConstant.UVDS_DIDS_FFT -> "UVDS-DIDS";
            case AppConstant.RADAR -> "RADAR";
            case AppConstant.ESPF -> "ESPF";
            case AppConstant.CAMERA -> "FIXED CAMERA";
            case AppConstant.WORKSTATION -> "WORKSTATION";
            case AppConstant.SERVER -> "SERVER";
            case AppConstant.PTZCAMERA -> "PTZ CAMERA";
            case AppConstant.UPS -> "UPS";
            case AppConstant.ROUTER -> "ROUTER";
            case AppConstant.SWITCH -> "SWITCH";
            case AppConstant.VM -> "VIRTUAL MACHINE";
            case AppConstant.VHF -> "VHF";
            case AppConstant.GPS -> "GPS";
            case AppConstant.NTP -> "NTP";
            case AppConstant.RIU -> "RIU";
            case AppConstant.SCRAMBLE -> "SCRAMBLE";
            case AppConstant.EatonUPS -> "EatonUPS";
            case AppConstant.DGSET -> "DGSET";
            case AppConstant.HybridPowerPlant -> "HybridPowerPlant";
            case AppConstant.RCPDU -> "RCPDU";
            case AppConstant.IP_PHONE -> "IP_PHONE";
            case AppConstant.TAPE_SERVER -> "TAPE_SERVER";
            case AppConstant.RACK_SERVER -> "RACK_SERVER";
            case AppConstant.ENCODER -> "ENCODER";
            case AppConstant.CONTROLLER -> "CONTROLLER";
            case AppConstant.TIME_SRVER -> "TIME_SRVER";
            case AppConstant.MOBILE -> "MOBILE";
            case AppConstant.CAMERA_MANAGER -> "CAMERA_MANAGER";
            case AppConstant.TRANSFORMER -> "TRANSFORMER";
            case AppConstant.CONVERTER -> "CONVERTER";
            case AppConstant.COPD -> "COPD";
            case AppConstant.RADIO -> "RADIO";
            default -> "";
        };
    }

    public static java.util.Date returnCurrUtilDate_Sec() {

        return new Date();
    }

    public static String getprocStateStr(short status) {

        return switch (status) {
            case AppConstant.ACTIVE -> "RUNNING";
            case AppConstant.PASSIVE -> "PASSIVE";
            case AppConstant.UNKNOWN -> "UNKNOWN";
            case AppConstant.NOT_HEALTHY -> "NOT-RUNNING";
            default -> "";
        };
    }

    public static String getProcStateColor(short status) {

        return switch (status) {
            case AppConstant.ACTIVE -> "green";
            case AppConstant.PASSIVE -> "red";
            case AppConstant.UNKNOWN -> "black";
            default -> "";
        };
    }

    public static String getSecurityString(short security) {

        return switch (security) {
            case AppConstant.NOAUTH_NOPRIV -> "noAuthNoPriv";
            case AppConstant.AUTH_NOPRIV -> "authNoPriv";
            case AppConstant.AUTH_PRIV -> "authPriv";
            default -> "";
        };
    }

    public static String getProcStatusColor(short status) {

        return switch (status) {
            case AppConstant.RUNNING -> "green";
            case AppConstant.DOWN -> "red";
            default -> "";
        };
    }

    public static String getprocStatusStr(short status) {

        return switch (status) {
            case AppConstant.RUNNING -> "RUNNING";
            case AppConstant.DOWN -> "DOWN";
            default -> "";
        };
    }

    public static void initNeTypeList() {

        Global.NeTypeList.clear();
        Global.NeTypeList.add(AppConstant.WORKSTATION);
        Global.NeTypeList.add(AppConstant.SERVER);
        Global.NeTypeList.add(AppConstant.UPS);
        Global.NeTypeList.add(AppConstant.ROUTER);
        Global.NeTypeList.add(AppConstant.SWITCH);
        Global.NeTypeList.add(AppConstant.VM);
        Global.NeTypeList.add(AppConstant.VHF);
        Global.NeTypeList.add(AppConstant.GPS);
    }

    public static void initFaultOpenCloseList() {

        Global.faultOpenList.add(AppConstant.FAULT_OPEN);
        Global.faultOpenList.add(AppConstant.FAULT_AUTO_ESCLATION);
        Global.faultOpenList.add(AppConstant.FAULT_MANUAL_ESCLATION);
    }

    public static short getStatusInt(String status) {

        return switch (status) {
            case "HEALTHY" -> AppConstant.HEALTHY;
            case "PARTIALLY_HEALTHY", "PARTIALLY HEALTHY" -> AppConstant.PARTIALLY_HEALTHY;
            case "DOWN" -> AppConstant.NOT_HEALTHY;
            default -> 1000;
        };
    }

    public static String getFaultStatusStr(short status) {

        if (status == -1) {
            return "";
        }
        return faultStatusStr[status];
    }
}
