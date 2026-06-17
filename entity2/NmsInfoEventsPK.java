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
@Embeddable
public class NmsInfoEventsPK implements Serializable {

    @Basic(optional = false)
    @Column(name = "RECV_DATETIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date recvDatetime;
    @Basic(optional = false)
    @Column(name = "USERNAME")
    private String username;

    public NmsInfoEventsPK() {
    }

    public NmsInfoEventsPK(Date recvDatetime, String username) {
        this.recvDatetime = recvDatetime;
        this.username = username;
    }

    public Date getRecvDatetime() {
        return recvDatetime;
    }

    public void setRecvDatetime(Date recvDatetime) {
        this.recvDatetime = recvDatetime;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (recvDatetime != null ? recvDatetime.hashCode() : 0);
        hash += (username != null ? username.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof NmsInfoEventsPK)) {
            return false;
        }
        NmsInfoEventsPK other = (NmsInfoEventsPK) object;
        if ((this.recvDatetime == null && other.recvDatetime != null) || (this.recvDatetime != null && !this.recvDatetime.equals(other.recvDatetime))) {
            return false;
        }
        if ((this.username == null && other.username != null) || (this.username != null && !this.username.equals(other.username))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "shm_bo.NmsInfoEventsPK[ recvDatetime=" + recvDatetime + ", username=" + username + " ]";
    }
    
}
