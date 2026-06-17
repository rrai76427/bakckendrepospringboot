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
@Table(name = "NMS_ALARM_CLASSIFICATION")
@XmlRootElement

public class NmsAlarmClassification implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "ALARM_ID")
    private Short alarmId;
    @Column(name = "SEVERITY")
    private Short severity;
    @Column(name = "DESCRIPTION")
    private String description;
    @Column(name = "INFO_EVENT_FLG")
    private Short infoEventFlg;
    @Column(name = "NOTIFICATION")
    private Short notification;
    @Column(name = "CORRECTIVE_ACTION")
    private String correctiveAction;
    @OneToMany(mappedBy = "alarmId")
    private List<NmsAlarms> nmsAlarmsList;

    public NmsAlarmClassification() {
    }

    public NmsAlarmClassification(Short alarmId) {
        this.alarmId = alarmId;
    }

    public Short getAlarmId() {
        return alarmId;
    }

    public void setAlarmId(Short alarmId) {
        this.alarmId = alarmId;
    }

    public Short getSeverity() {
        return severity;
    }

    public void setSeverity(Short severity) {
        this.severity = severity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Short getInfoEventFlg() {
        return infoEventFlg;
    }

    public void setInfoEventFlg(Short infoEventFlg) {
        this.infoEventFlg = infoEventFlg;
    }

    public Short getNotification() {
        return notification;
    }

    public void setNotification(Short notification) {
        this.notification = notification;
    }

    public String getCorrectiveAction() {
        return correctiveAction;
    }

    public void setCorrectiveAction(String correctiveAction) {
        this.correctiveAction = correctiveAction;
    }

    @XmlTransient
    public List<NmsAlarms> getNmsAlarmsList() {
        return nmsAlarmsList;
    }

    public void setNmsAlarmsList(List<NmsAlarms> nmsAlarmsList) {
        this.nmsAlarmsList = nmsAlarmsList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (alarmId != null ? alarmId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof NmsAlarmClassification)) {
            return false;
        }
        NmsAlarmClassification other = (NmsAlarmClassification) object;
        if ((this.alarmId == null && other.alarmId != null) || (this.alarmId != null && !this.alarmId.equals(other.alarmId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "shm_bo.NmsAlarmClassification[ alarmId=" + alarmId + " ]";
    }
    
}
