package  com.crl.nms.databases;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import lombok.*;

/**
 *
 * @author ashwinimehta
 */
@Entity
@Table(name = "NMS_NE_DETAIL")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NmsNeDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Basic(optional = false)
    @Column(name = "NEKEY")
    private String nekey;

    @Basic(optional = false)
    @Column(name = "NODE_ID")
    private int nodeId;

    @Basic(optional = false)
    @Column(name = "NE_ID")
    private short neId;

    @Column(name = "NE_IP")
    private String neIp;

    @Column(name = "NE_GROUP")
    private String neGroup;

    @Column(name = "NE_DESC")
    private String neDesc;

    @Column(name = "NE_HOSTNAME")
    private String neHostname;

    @Column(name = "NE_STATUS")
    private Short neStatus;

    @Column(name = "NE_UPTIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date neUptime;

    @Column(name = "NE_DOWNTIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date neDowntime;

    @Column(name = "SNMP_VERSION")
    private Short snmpVersion;

    @Column(name = "SNMP_PROFILE_STATUS")
    private Short snmpProfileStatus;

    @Basic(optional = false)
    @Column(name = "HARDWARE_ID")
    private long hardwareId;

    @Column(name = "RAM_LIMIT")
    private Short ramLimit;

    @Column(name = "CPU_LIMIT")
    private Short cpuLimit;

    @Column(name = "HDD_LIMIT")
    private Short hddLimit;

    @Column(name = "CSCI_ID")
    private Short csciId;

    @Column(name = "X_POS")
    private String xPos;

    @Column(name = "Y_POS")
    private String yPos;

    @Column(name = "IS_CRITICAL_SERVER")
    private short isCriticalServer;

    @Column(name = "URL")
    private String URL;

    @Column(name = "UPDATED_BY")
    private String updatedBy;

    @Column(name = "locationCode")
    private String locationCode;

    @Column(name = "lineId")
    private Integer lineId;

    @Column(name = "SYSTEM_ID")
    private Integer systemId;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "nmsNeDetail")
    private List<NmsPerfIftable> nmsPerfIftableList;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "nekey")
    private List<NmsNeHdd> nmsNeHddList;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "nekey")
    private List<NmsNeCpu> nmsNeCpuList;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "nmsNeDetail")
    private List<NmsNeRam> nmsNeRam;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "nmsNeDetail")
    private List<NmsNeProcesses> nmsNeProcessesList;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "nmsNeDetail")
    private List<NmsNeDeviceStats> nmsNeDeviceStats;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "nmsNeDetail")
    private List<NmsNeDeviceInterfaceDetail> nmsNeDeviceInterfaceDetail;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "nmsNeDetail")
    private List<NmsAlarms> nmsAlarms;

    @JoinColumn(name = "NE_TYPE", referencedColumnName = "NE_TYPE")
    @ManyToOne(optional = false)
    private NmsNeTypes neType;

//    @JoinColumn(name = "NODE_KEY", referencedColumnName = "NODE_KEY")
//    @ManyToOne
//    private NodeDefinition nodeKey;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "nmsNeDetail")
    private List<NmsTrapConfiguration> nmsTrapConfigurationList;

    public NmsNeDetail(String nekey) {
        this.nekey = nekey;
    }

    public NmsNeDetail(String nekey, int nodeId, short neId, long hardwareId,short isCriticalServer) {

        this.nekey = nekey;
        this.nodeId = nodeId;
        this.neId = neId;
        this.hardwareId = hardwareId;
        this.isCriticalServer = isCriticalServer;
    }
}
