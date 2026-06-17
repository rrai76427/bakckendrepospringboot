/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package  com.crl.nms.databases;

import java.io.Serializable;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author meenuchhindra
 */
@Entity
@Table(name = "ENTERPRISE_REPOSITORY")
@XmlRootElement


public class EnterpriseRepository implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected EnterpriseRepositoryPK enterpriseRepositoryPK;
    @Column(name = "PARAM_NAME")
    private String paramName;
    @Column(name = "THRESHOLD")
    private Short threshold;
    @Column(name = "MIB_DATA_TYPE")
    private String mibDataType;
    @Column(name = "CONFIGURABLE")
    private Short configurable;
    @Column(name = "NE_TYPE")
    private Short neType;
    @Column(name = "DISPLAY_FLAG")
    private Short displayFlag;
    @Column(name = "TRIGGER1_VALUE")
    private String trigger1Value;
    @Column(name = "TRIGGER2_VALUE")
    private String trigger2Value;
    @Column(name = "TRIGGER3_VALUE")
    private String trigger3Value;
    @Column(name = "TRIGGER1_DESCRIPTION")
    private String trigger1Description;
    @Column(name = "TRIGGER2_DESCRIPTION")
    private String trigger2Description;
    @Column(name = "TRIGGER3_DESCRIPTION")
    private String trigger3Description;
    @Basic(optional = false)
    @Column(name = "TEMPLATE_ID")
    private short templateId;
    @Column(name = "NEKEY")
    private String nekey;

    public EnterpriseRepository() {
    }

    public EnterpriseRepository(EnterpriseRepositoryPK enterpriseRepositoryPK) {
        this.enterpriseRepositoryPK = enterpriseRepositoryPK;
    }

    public EnterpriseRepository(EnterpriseRepositoryPK enterpriseRepositoryPK, short templateId) {
        this.enterpriseRepositoryPK = enterpriseRepositoryPK;
        this.templateId = templateId;
    }

    public EnterpriseRepository(String trapOid, String templateName) {
        this.enterpriseRepositoryPK = new EnterpriseRepositoryPK(trapOid, templateName);
    }

    public EnterpriseRepositoryPK getEnterpriseRepositoryPK() {
        return enterpriseRepositoryPK;
    }

    public void setEnterpriseRepositoryPK(EnterpriseRepositoryPK enterpriseRepositoryPK) {
        this.enterpriseRepositoryPK = enterpriseRepositoryPK;
    }

    public String getParamName() {
        return paramName;
    }

    public void setParamName(String paramName) {
        this.paramName = paramName;
    }

    public Short getThreshold() {
        return threshold;
    }

    public void setThreshold(Short threshold) {
        this.threshold = threshold;
    }

    public String getMibDataType() {
        return mibDataType;
    }

    public void setMibDataType(String mibDataType) {
        this.mibDataType = mibDataType;
    }

    public Short getConfigurable() {
        return configurable;
    }

    public void setConfigurable(Short configurable) {
        this.configurable = configurable;
    }

    public Short getNeType() {
        return neType;
    }

    public void setNeType(Short neType) {
        this.neType = neType;
    }

    public Short getDisplayFlag() {
        return displayFlag;
    }

    public void setDisplayFlag(Short displayFlag) {
        this.displayFlag = displayFlag;
    }

    public String getTrigger1Value() {
        return trigger1Value;
    }

    public void setTrigger1Value(String trigger1Value) {
        this.trigger1Value = trigger1Value;
    }

    public String getTrigger2Value() {
        return trigger2Value;
    }

    public void setTrigger2Value(String trigger2Value) {
        this.trigger2Value = trigger2Value;
    }

    public String getTrigger3Value() {
        return trigger3Value;
    }

    public void setTrigger3Value(String trigger3Value) {
        this.trigger3Value = trigger3Value;
    }

    public String getTrigger1Description() {
        return trigger1Description;
    }

    public void setTrigger1Description(String trigger1Description) {
        this.trigger1Description = trigger1Description;
    }

    public String getTrigger2Description() {
        return trigger2Description;
    }

    public void setTrigger2Description(String trigger2Description) {
        this.trigger2Description = trigger2Description;
    }

    public String getTrigger3Description() {
        return trigger3Description;
    }

    public void setTrigger3Description(String trigger3Description) {
        this.trigger3Description = trigger3Description;
    }

    public short getTemplateId() {
        return templateId;
    }

    public void setTemplateId(short templateId) {
        this.templateId = templateId;
    }

    public String getNekey() {
        return nekey;
    }

    public void setNekey(String nekey) {
        this.nekey = nekey;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (enterpriseRepositoryPK != null ? enterpriseRepositoryPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof EnterpriseRepository)) {
            return false;
        }
        EnterpriseRepository other = (EnterpriseRepository) object;
        if ((this.enterpriseRepositoryPK == null && other.enterpriseRepositoryPK != null) || (this.enterpriseRepositoryPK != null && !this.enterpriseRepositoryPK.equals(other.enterpriseRepositoryPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.crl.nms.bo.EnterpriseRepository[ enterpriseRepositoryPK=" + enterpriseRepositoryPK + " ]";
    }
    
}
