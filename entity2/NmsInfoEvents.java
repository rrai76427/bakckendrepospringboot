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
@Table(name = "NMS_INFO_EVENTS")
@XmlRootElement


public class NmsInfoEvents implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected NmsInfoEventsPK nmsInfoEventsPK;
    @Column(name = "NEKEY")
    private String nekey;
    @Column(name = "ACTIVITY_DESC")
    private String activityDesc;
    @Column(name = "ACK_FLAG")
    private Short ackFlag;

    public NmsInfoEvents() {
    }

    public NmsInfoEvents(NmsInfoEventsPK nmsInfoEventsPK) {
        this.nmsInfoEventsPK = nmsInfoEventsPK;
    }

    public NmsInfoEvents(Date recvDatetime, String username) {
        this.nmsInfoEventsPK = new NmsInfoEventsPK(recvDatetime, username);
    }

    public NmsInfoEventsPK getNmsInfoEventsPK() {
        return nmsInfoEventsPK;
    }

    public void setNmsInfoEventsPK(NmsInfoEventsPK nmsInfoEventsPK) {
        this.nmsInfoEventsPK = nmsInfoEventsPK;
    }

    public String getNekey() {
        return nekey;
    }

    public void setNekey(String nekey) {
        this.nekey = nekey;
    }

    public String getActivityDesc() {
        return activityDesc;
    }

    public void setActivityDesc(String activityDesc) {
        this.activityDesc = activityDesc;
    }

    public Short getAckFlag() {
        return ackFlag;
    }

    public void setAckFlag(Short ackFlag) {
        this.ackFlag = ackFlag;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (nmsInfoEventsPK != null ? nmsInfoEventsPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof NmsInfoEvents)) {
            return false;
        }
        NmsInfoEvents other = (NmsInfoEvents) object;
        if ((this.nmsInfoEventsPK == null && other.nmsInfoEventsPK != null) || (this.nmsInfoEventsPK != null && !this.nmsInfoEventsPK.equals(other.nmsInfoEventsPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "shm_bo.NmsInfoEvents[ nmsInfoEventsPK=" + nmsInfoEventsPK + " ]";
    }
    
}
