/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package  com.crl.nms.databases;
import java.io.Serializable;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 *
 * @author ashwinimehta
 */
@Embeddable
public class EnterpriseParamTemplatePK implements Serializable {

    @Basic(optional = false)
    @Column(name = "TEMPLATE_ID")
    private String templateId;
    @Basic(optional = false)
    @Column(name = "NEKEY")
    private String nekey;

    public EnterpriseParamTemplatePK() {
    }

    public EnterpriseParamTemplatePK(String templateId, String nekey) {
        this.templateId = templateId;
        this.nekey = nekey;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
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
        hash += (templateId != null ? templateId.hashCode() : 0);
        hash += (nekey != null ? nekey.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof EnterpriseParamTemplatePK)) {
            return false;
        }
        EnterpriseParamTemplatePK other = (EnterpriseParamTemplatePK) object;
        if ((this.templateId == null && other.templateId != null) || (this.templateId != null && !this.templateId.equals(other.templateId))) {
            return false;
        }
        if ((this.nekey == null && other.nekey != null) || (this.nekey != null && !this.nekey.equals(other.nekey))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.crl.nms.bo.EnterpriseParamTemplatePK[ templateId=" + templateId + ", nekey=" + nekey + " ]";
    }
    
}
