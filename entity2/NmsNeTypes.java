package  com.crl.nms.databases;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
/**
 *
 * @author ashwinimehta
 */
@Entity
@Table(name = "NMS_NE_TYPES")
@XmlRootElement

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
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "neType")
    private List<NmsNeDetail> nmsNeDetailList;

    public NmsNeTypes() {
    }

    public NmsNeTypes(Short neType) {
        this.neType = neType;
    }

    public NmsNeTypes(Short neType, String neDesc, String neIcon, int snmpPort) {
        this.neType = neType;
        this.neDesc = neDesc;
        this.neIcon = neIcon;
        this.snmpPort = snmpPort;
    }

    public Short getNeType() {
        return neType;
    }

    public void setNeType(Short neType) {
        this.neType = neType;
    }

    public String getNeDesc() {
        return neDesc;
    }

    public void setNeDesc(String neDesc) {
        this.neDesc = neDesc;
    }

    public String getNeIcon() {
        return neIcon;
    }

    public void setNeIcon(String neIcon) {
        this.neIcon = neIcon;
    }

    public Short getSpecificHw() {
        return specificHw;
    }

    public void setSpecificHw(Short specificHw) {
        this.specificHw = specificHw;
    }

    public Short getPollType() {
        return pollType;
    }

    public void setPollType(Short pollType) {
        this.pollType = pollType;
    }

    public Short getIpFlg() {
        return ipFlg;
    }

    public void setIpFlg(Short ipFlg) {
        this.ipFlg = ipFlg;
    }

    public Short getPollingInterval() {
        return pollingInterval;
    }

    public void setPollingInterval(Short pollingInterval) {
        this.pollingInterval = pollingInterval;
    }

    public Short getGroupNo() {
        return groupNo;
    }

    public void setGroupNo(Short groupNo) {
        this.groupNo = groupNo;
    }

    public int getSnmpPort() {
        return snmpPort;
    }

    public void setSnmpPort(int snmpPort) {
        this.snmpPort = snmpPort;
    }

    public Short getIsSnmpDevice() {
        return isSnmpDevice;
    }

    public void setIsSnmpDevice(Short isSnmpDevice) {
        this.isSnmpDevice = isSnmpDevice;
    }

    @XmlTransient
    public List<NmsNeDetail> getNmsNeDetailList() {
        return nmsNeDetailList;
    }

    public void setNmsNeDetailList(List<NmsNeDetail> nmsNeDetailList) {
        this.nmsNeDetailList = nmsNeDetailList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (neType != null ? neType.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof NmsNeTypes)) {
            return false;
        }
        NmsNeTypes other = (NmsNeTypes) object;
        if ((this.neType == null && other.neType != null) || (this.neType != null && !this.neType.equals(other.neType))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "shm_bo.NmsNeTypes[ neType=" + neType + " ]";
    }
    
}
