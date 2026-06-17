package com.crl.nms.utility;

/**
 *
 * @author oracle
 */
public class BeanInfo {

    public static class NETypeInfo {

        public short neType;

        public String neName;

        public String icon;

        public short pollType;

        public short ipFlag;

        public short groupNo;

        public int snmpPort;

        public short isSnmpDevice;
    }

    public static class AgencyInfo {

        public short agencyType;

        public String agencyName;

        public String icon;

        public short nmsLevel;

    }

    public static class DashboardTemplateInfo {

        public short tempId;

        public String tempDesc;

        public String tempOptions;

        public String templateDetail;
    }

    public static class ReportTemplateInfo {

        public short tempId;

        public String tempDesc;

        public String tempOptions;

        public String templateDetail;
    }

    public static class DashboardTemplateOptionInfo {

        public short optionId;

        public String optionDesc;
    }

    public static class ReportTemplateOptionInfo {

        public short optionId;

        public String optionDesc;
    }

    public static class NmsTopoInfo {

        public short addcNwId;

        public short parentAgencyType;

        public short parentAgencyId;

        public short agencyType;

        public short agencyId;

        public String agencyDesc;

        public String agencyLoc;

        public String latitude;

        public String longitude;

        public String nmsIp;

        public short takeOverFlag;
    }
}
