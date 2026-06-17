package  com.crl.nms.databases;

import java.io.Serializable;
import java.util.List;
import jakarta.persistence.*;
import lombok.*;

/**
 *
 * @author ashwinimehta
 */
@Entity
@Table(name = "NMS_NE_TYPES")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class NmsNeTypes implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Basic(optional = false)
    @Column(name = "NE_TYPE")
    private Short neType;

    @Basic(optional = false)
    @Column(name = "NE_DESC")
    private String neDesc;

    @Basic(optional = false)
    @Column(name = "NE_ICON")
    private String neIcon;

    @Column(name = "SPECIFIC_HW")
    private Short specificHw;

    @Column(name = "POLL_TYPE")
    private Short pollType;

    @Column(name = "IP_FLG")
    private Short ipFlg;

    @Column(name = "POLLING_INTERVAL")
    private Short pollingInterval;

    @Column(name = "GROUP_NO")
    private Short groupNo;

    @Basic(optional = false)
    @Column(name = "SNMP_PORT")
    private int snmpPort;

    @Column(name = "IS_SNMP_DEVICE")
    private Short isSnmpDevice;

    @Column(name = "IS_RAM_APPLICABLE")
    private Short isRamApplicable;

    @Column(name = "IS_CPU_APPLICABLE")
    private Short isCpuApplicable;

    @Column(name = "IS_HDD_APPLICABLE")
    private Short isHddApplicable;

    @Column(name = "IS_PORT_APPLICABLE")
    private Short isPortApplicable;

    @Column(name = "IS_CONNECTIVITY_APPLICABLE")
    private Short isConnectivityApplicable;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "neType")
    private List<NmsNeDetail> nmsNeDetailList;
}
