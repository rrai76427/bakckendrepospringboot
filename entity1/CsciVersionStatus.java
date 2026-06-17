/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package  com.crl.nms.databases;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author crl
 */
@Entity
@Table(name = "CSCI_VERSION_STATUS")
@XmlRootElement


public class CsciVersionStatus implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected CsciVersionStatusPK csciVersionStatusPK;
    @Column(name = "CSCI_NAME")
    private String csciName;
    @Column(name = "VERSION_NO")
    private Long versionNo;
    @Column(name = "RELEASE_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date releaseDateTime;
    @Column(name = "BUILD_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date buildDateTime;
    @Column(name = "CHECKSUM")
    private BigInteger checksum;
    @Column(name = "CSCI_SIZE")
    private Long csciSize;
    @Column(name = "REMARK")
    private String remark;
    @Column(name = "UPDATED_ON")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedOn;

    public CsciVersionStatus() {
    }

    public CsciVersionStatus(CsciVersionStatusPK csciVersionStatusPK) {
        this.csciVersionStatusPK = csciVersionStatusPK;
    }

    public CsciVersionStatus(String csciModuleId, int nodeId) {
        this.csciVersionStatusPK = new CsciVersionStatusPK(csciModuleId, nodeId);
    }

    public CsciVersionStatusPK getCsciVersionStatusPK() {
        return csciVersionStatusPK;
    }

    public void setCsciVersionStatusPK(CsciVersionStatusPK csciVersionStatusPK) {
        this.csciVersionStatusPK = csciVersionStatusPK;
    }

    public String getCsciName() {
        return csciName;
    }

    public void setCsciName(String csciName) {
        this.csciName = csciName;
    }

    public Long getVersionNo() {
        return versionNo;
    }

    public void setVersionNo(Long versionNo) {
        this.versionNo = versionNo;
    }

    public Date getReleaseDateTime() {
        return releaseDateTime;
    }

    public void setReleaseDateTime(Date releaseDateTime) {
        this.releaseDateTime = releaseDateTime;
    }

    public Date getBuildDateTime() {
        return buildDateTime;
    }

    public void setBuildDateTime(Date buildDateTime) {
        this.buildDateTime = buildDateTime;
    }

    public BigInteger getChecksum() {
        return checksum;
    }

    public void setChecksum(BigInteger checksum) {
        this.checksum = checksum;
    }

    public Long getCsciSize() {
        return csciSize;
    }

    public void setCsciSize(Long csciSize) {
        this.csciSize = csciSize;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getUpdatedOn() {
        return updatedOn;
    }

    public void setUpdatedOn(Date updatedOn) {
        this.updatedOn = updatedOn;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (csciVersionStatusPK != null ? csciVersionStatusPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof CsciVersionStatus)) {
            return false;
        }
        CsciVersionStatus other = (CsciVersionStatus) object;
        if ((this.csciVersionStatusPK == null && other.csciVersionStatusPK != null) || (this.csciVersionStatusPK != null && !this.csciVersionStatusPK.equals(other.csciVersionStatusPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "bos.CsciVersionStatus[ csciVersionStatusPK=" + csciVersionStatusPK + " ]";
    }
    
}
