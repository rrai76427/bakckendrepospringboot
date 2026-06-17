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
 * @author crl
 */
@Embeddable
public class CsciVersionStatusPK implements Serializable {

    @Basic(optional = false)
    @Column(name = "CSCI_MODULE_ID")
    private String csciModuleId;
    @Basic(optional = false)
    @Column(name = "NODE_ID")
    private int nodeId;

    public CsciVersionStatusPK() {
    }

    public CsciVersionStatusPK(String csciModuleId, int nodeId) {
        this.csciModuleId = csciModuleId;
        this.nodeId = nodeId;
    }

    public String getCsciModuleId() {
        return csciModuleId;
    }

    public void setCsciModuleId(String csciModuleId) {
        this.csciModuleId = csciModuleId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (csciModuleId != null ? csciModuleId.hashCode() : 0);
        hash += (int) nodeId;
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof CsciVersionStatusPK)) {
            return false;
        }
        CsciVersionStatusPK other = (CsciVersionStatusPK) object;
        if ((this.csciModuleId == null && other.csciModuleId != null) || (this.csciModuleId != null && !this.csciModuleId.equals(other.csciModuleId))) {
            return false;
        }
        if (this.nodeId != other.nodeId) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "bos.CsciVersionStatusPK[ csciModuleId=" + csciModuleId + ", nodeId=" + nodeId + " ]";
    }
    
}
