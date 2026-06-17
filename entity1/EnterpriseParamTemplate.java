/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package  com.crl.nms.databases;
import java.io.Serializable;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author ashwinimehta
 */
@Entity
@Table(name = "ENTERPRISE_PARAM_TEMPLATE")
@XmlRootElement


public class EnterpriseParamTemplate implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected EnterpriseParamTemplatePK enterpriseParamTemplatePK;
    @Column(name = "NE_TYPE")
    private String neType;
    @Column(name = "TEMPLATE_NAME")
    private String templateName;

    public EnterpriseParamTemplate() {
    }

    public EnterpriseParamTemplate(EnterpriseParamTemplatePK enterpriseParamTemplatePK) {
        this.enterpriseParamTemplatePK = enterpriseParamTemplatePK;
    }

    public EnterpriseParamTemplate(String templateId, String nekey) {
        this.enterpriseParamTemplatePK = new EnterpriseParamTemplatePK(templateId, nekey);
    }

    public EnterpriseParamTemplatePK getEnterpriseParamTemplatePK() {
        return enterpriseParamTemplatePK;
    }

    public void setEnterpriseParamTemplatePK(EnterpriseParamTemplatePK enterpriseParamTemplatePK) {
        this.enterpriseParamTemplatePK = enterpriseParamTemplatePK;
    }

    public String getNeType() {
        return neType;
    }

    public void setNeType(String neType) {
        this.neType = neType;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (enterpriseParamTemplatePK != null ? enterpriseParamTemplatePK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof EnterpriseParamTemplate)) {
            return false;
        }
        EnterpriseParamTemplate other = (EnterpriseParamTemplate) object;
        if ((this.enterpriseParamTemplatePK == null && other.enterpriseParamTemplatePK != null) || (this.enterpriseParamTemplatePK != null && !this.enterpriseParamTemplatePK.equals(other.enterpriseParamTemplatePK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.crl.nms.bo.EnterpriseParamTemplate[ enterpriseParamTemplatePK=" + enterpriseParamTemplatePK + " ]";
    }
    
}
