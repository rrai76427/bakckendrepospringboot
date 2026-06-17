package  com.crl.nms.databases;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
/**
 *
 * @author Administrator
 */
@Entity
@Table(name = "SNMP_PROFILE_TEMPLATE")
@XmlRootElement

public class SnmpProfileTemplate implements Serializable {

    private static final long serialVersionUID = 1L;
    @Column(name = "SNMP_VERSION")
    private Short snmpVersion;
    @Column(name = "SNMP_PORT")
    private Integer snmpPort;
    @Column(name = "SNMP_RETRIES")
    private Short snmpRetries;
    @Column(name = "SNMP_TIMEOUT")
    private Short snmpTimeout;
    @Column(name = "SNMP_COMMUNITY")
    private String snmpCommunity;
    @Column(name = "SNMP_V3_USER")
    private String snmpV3User;
    @Column(name = "SNMP_V3_PASS")
    private String snmpV3Pass;
    @Column(name = "SNMP_V3_PRIVACYPASS")
    private String snmpV3Privacypass;
    @Column(name = "SNMP_V3_AUTHPROTOCOL")
    private String snmpV3Authprotocol;
    @Column(name = "SNMP_V3_PRIVACYPROTOCOL")
    private String snmpV3Privacyprotocol;
    @Column(name = "SNMP_V3_SECURITY")
    private Short snmpV3Security;
    @Column(name = "UPDATED_ON")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedOn;
    @Column(name = "UPDATED_BY")
    private String updatedBy;
    @Column(name = "CONTEXT_NAME")
    private String contextName;
    @Column(name = "PROFILE_NAME")
    private String profileName;
    

    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "NMS_SNM_PROFILE_ID_SEQ_NO_P")
       @SequenceGenerator(sequenceName = "NMS_SNM_PROFILE_ID_SEQ_NO_P", initialValue = 1, allocationSize = 1, name = "NMS_SNM_PROFILE_ID_SEQ_NO_P")
    @Id
    @Basic(optional = false)
    @Column(name = "PROFILE_ID")
    private Short profileId;

    public SnmpProfileTemplate() {
    }

    public SnmpProfileTemplate(Short profileId) {
        this.profileId = profileId;
    }

    public Short getSnmpVersion() {
        return snmpVersion;
    }

    public void setSnmpVersion(Short snmpVersion) {
        this.snmpVersion = snmpVersion;
    }

    public Integer getSnmpPort() {
        return snmpPort;
    }

    public void setSnmpPort(Integer snmpPort) {
        this.snmpPort = snmpPort;
    }

    public Short getSnmpRetries() {
        return snmpRetries;
    }

    public void setSnmpRetries(Short snmpRetries) {
        this.snmpRetries = snmpRetries;
    }

    public Short getSnmpTimeout() {
        return snmpTimeout;
    }

    public void setSnmpTimeout(Short snmpTimeout) {
        this.snmpTimeout = snmpTimeout;
    }

    public String getSnmpCommunity() {
        return snmpCommunity;
    }

    public void setSnmpCommunity(String snmpCommunity) {
        this.snmpCommunity = snmpCommunity;
    }

    public String getSnmpV3User() {
        return snmpV3User;
    }

    public void setSnmpV3User(String snmpV3User) {
        this.snmpV3User = snmpV3User;
    }

    public String getSnmpV3Pass() {
        return snmpV3Pass;
    }

    public void setSnmpV3Pass(String snmpV3Pass) {
        this.snmpV3Pass = snmpV3Pass;
    }

    public String getSnmpV3Privacypass() {
        return snmpV3Privacypass;
    }

    public void setSnmpV3Privacypass(String snmpV3Privacypass) {
        this.snmpV3Privacypass = snmpV3Privacypass;
    }

    public String getSnmpV3Authprotocol() {
        return snmpV3Authprotocol;
    }

    public void setSnmpV3Authprotocol(String snmpV3Authprotocol) {
        this.snmpV3Authprotocol = snmpV3Authprotocol;
    }

    public String getSnmpV3Privacyprotocol() {
        return snmpV3Privacyprotocol;
    }

    public void setSnmpV3Privacyprotocol(String snmpV3Privacyprotocol) {
        this.snmpV3Privacyprotocol = snmpV3Privacyprotocol;
    }

    public Short getSnmpV3Security() {
        return snmpV3Security;
    }

    public void setSnmpV3Security(Short snmpV3Security) {
        this.snmpV3Security = snmpV3Security;
    }

    public Date getUpdatedOn() {
        return updatedOn;
    }

    public void setUpdatedOn(Date updatedOn) {
        this.updatedOn = updatedOn;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getContextName() {
        return contextName;
    }

    public void setContextName(String contextName) {
        this.contextName = contextName;
    }

    public String getProfileName() {
        return profileName;
    }

    public void setProfileName(String profileName) {
        this.profileName = profileName;
    }

    public Short getProfileId() {
        return profileId;
    }

    public void setProfileId(Short profileId) {
        this.profileId = profileId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (profileId != null ? profileId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SnmpProfileTemplate)) {
            return false;
        }
        SnmpProfileTemplate other = (SnmpProfileTemplate) object;
        if ((this.profileId == null && other.profileId != null) || (this.profileId != null && !this.profileId.equals(other.profileId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.crl.nms.bo.SnmpProfileTemplate[ profileId=" + profileId + " ]";
    }
    
}
