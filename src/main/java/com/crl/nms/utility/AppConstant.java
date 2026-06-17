package com.crl.nms.utility;

/**
 * @author Sneha Prajapati
 */
public interface AppConstant {

    short SEEN = 1;

    short UNSEEN = 2;

    short UVDS_DIDS_FFT = 7;

    short ESPF = 3;

    short CAMERA = 9;

    short PTZCAMERA = 10;

    short WORKSTATION = 31;

    short SERVER = 32;

    short ROUTER = 33;

    short SWITCH = 34;

    short UPS = 35;

    short VM = 36;

    short GPS = 37;

    short VHF = 38;

    short NTP = 39;

    short RIU = 41;

    short SCRAMBLE = 42;

    short EatonUPS = 43;

    short DGSET = 44;

    short HybridPowerPlant = 45;

    short RCPDU = 46;

    short IP_PHONE = 47;

    short TAPE_SERVER = 48;

    short RACK_SERVER = 49;

    short ENCODER = 51;

    short CONTROLLER = 52;

    short FIREWALL = 53;

    short TIME_SRVER = 54;

    short MOBILE = 55;

    short CAMERA_MANAGER = 56;

    short TRANSFORMER = 57;

    short CONVERTER = 58;

    short COPD = 59;

    short RADAR = 80;

    short NON_IP_NE = 2;

    short IP_NE = 1;

    short SNMP_VER_DEFAULT = 0;

    short MAX_NEID = 500;

    short ACTIVE_USER = 1;

    short DEACTIVATED_USER = 0;

    short RADIO=100;

    /**
     * Device STATUS.
     */
     short UNKNOWN = 0;

     short HEALTHY = 1;

     short PARTIALLY_HEALTHY = 2;

     short NOT_HEALTHY = 3;

     String HEALTHY_STR = "HEALTHY";

     String PARTIALLY_HEALTHY_STR = "PARTIALLY HEALTHY";

     String NOT_HEALTHY_STR = "DOWN";

    /**
     *PROCESS State
     */
    short ACTIVE = 1;

    short PASSIVE = 2;

    short RUNNING = 1;

    short DOWN = 2;

    String NMS_CLIENT = "shm_client";

    short ALARM_ID = 27;

    /**
     * FAULT STATUS.
     */

    short FAULT_ALL = 0;


    short FAULT_OPEN = 1;


    short FAULT_AUTO_ESCLATION = 2;


    short FAULT_MANUAL_ESCLATION = 3;


    short FAULT_AUTO_CLOSE = 4;


    short FAULT_MANUAL_CLOSE = 5;

    short RAM = 1;

    short CPU = 2;

    short HDD = 3;

    short SHUTDOWN = 1;

    short REBOOT = 2;

    short NMS = 1;

    short NO_NMS = 2;

    short SWITCHPORT = 1;

    String CRIMSON_RED_COLOR = "#DC143C";

    String DARK_GREEN_COLOR = "#006400";

    String RED_COLOR = "#FF0000";

    String YELLOW_COLOR = "#FFFF00";

    String BLUE_COLOR = "#0000FF";

    String MAGENTA_COLOR = "#9400D3";

    String ORANGE_COLOR = "#FF7F00";

    String LIGHT_MAGENTA_COLOR = "#FF00FF";

    String BLACK_COLOR = "#000000";

    String BROWN_COLOR = "#996666";

    String CYAN_COLOR = "#00FFFF";

    String PINK_COLOR = "#FF8080";

    String GREY_COLOR = "#666699";

    String PALE_COLOR = "#CC9900";

    short SNMP_STATUS_SET = 1;

    short SNMP_STATUS_NOTSET = 2;

    short SNMP_STATUS_DEFAULT = 3;

     String UP = "up";

     String DOWN_SWITCH = "down";

     String TETSING = "testing";

     String UNKNOWN_SWITCH = "unknown";

     String DORMANT = "dormant";

     String NOTPRESENT = "notPresent";

     String LOWERLAYERDOWN = "lowerLayerDown";

     short SNMP_VER1 = 1;

     short SNMP_VER2 = 2;

     short SNMP_VER3 = 3;

     String MIB_DATA_TYPE_LEAF = "leaf";

     String MIB_DATA_TYPE_TABLE = "table";

     short DISCONNECTED = 0;

     short CONNECTED = 1;

     short PROCESS_DOWN = 2;

     short PROCESS_UP = 1;

     short NOAUTH_NOPRIV = 0;

     short AUTH_NOPRIV = 1;

     short AUTH_PRIV = 2;

   short MAJOR = 1;

   short MINOR = 2;

   short CRITICAL = 3;

   short INFORMATIVE = 4;

}
