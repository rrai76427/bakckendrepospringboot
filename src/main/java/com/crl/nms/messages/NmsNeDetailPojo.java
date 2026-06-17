package com.crl.nms.messages;

import lombok.*;
import java.util.Date;

/**
 * @author Sneha Prajapati
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Data
public class NmsNeDetailPojo{

    private String nekey;

    private int nodeId;

    private short neId;

    private String neIp;

    private String neDesc;

    private String neHostname;

    private Short neStatus;

    private Date neUptime;

    private Date neDowntime;

    private Short snmpVersion;

    private Short snmpProfileStatus;

    private long hardwareId;

    private Short ramLimit;

    private Short cpuLimit;

    private Short hddLimit;

    private Short csciId;

    private String xPos;

    private String yPos;

    private short isCriticalServer;

    public NmsNeDetailPojo(String nekey, int nodeId, short neId, long hardwareId, short isCriticalServer, String neDesc) {
        this.nekey = nekey;
        this.nodeId = nodeId;
        this.neId = neId;
        this.hardwareId = hardwareId;
        this.isCriticalServer = isCriticalServer;
        this.neDesc = neDesc;
    }

    public void setIsCriticalServer(short isCriticalServer) {
        this.isCriticalServer = isCriticalServer;
    }
}
