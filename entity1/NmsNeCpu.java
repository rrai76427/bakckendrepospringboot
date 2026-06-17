package  com.crl.nms.databases;
import java.io.Serializable;
import java.math.BigDecimal;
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
@Table(name = "NMS_NE_CPU")
@XmlRootElement

public class NmsNeCpu implements Serializable {

    private static final long serialVersionUID = 1L;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @Column(name = "CPU_PERCENTUSAGE")
    private BigDecimal cpuPercentusage;
    @Column(name = "USERSPACE")
    private String userspace;
    @Column(name = "SYSTEM")
    private String system;
    @Column(name = "NICE")
    private String nice;
    @Column(name = "WAIT")
    private String wait;
    @Column(name = "HW_INTERRUPT")
    private String hwInterrupt;
    @Column(name = "SW_INTERRUPT")
    private String swInterrupt;
    @Column(name = "STEAL")
    private String steal;
    @Column(name = "IDLE")
    private String idle;
    @Basic(optional = false)
    @Column(name = "UPDATETIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatetime;
    @Basic(optional = false)
    @Column(name = "TRENDCOUNT")
    private short trendcount;
    @Id
    @Basic(optional = false)
    @Column(name = "TRENDKEY")
    private String trendkey;
    @JoinColumn(name = "NEKEY", referencedColumnName = "NEKEY")
    @ManyToOne(optional = false)
    private NmsNeDetail nekey;
    @JoinColumn(name = "NODE_KEY", referencedColumnName = "NODE_KEY")
    @ManyToOne
    private NodeDefinition nodeKey;

    public NmsNeCpu() {
    }

    public NmsNeCpu(String trendkey) {
        this.trendkey = trendkey;
    }

    public NmsNeCpu(String trendkey, BigDecimal cpuPercentusage, Date updatetime, short trendcount) {
        this.trendkey = trendkey;
        this.cpuPercentusage = cpuPercentusage;
        this.updatetime = updatetime;
        this.trendcount = trendcount;
    }

    public BigDecimal getCpuPercentusage() {
        return cpuPercentusage;
    }

    public void setCpuPercentusage(BigDecimal cpuPercentusage) {
        this.cpuPercentusage = cpuPercentusage;
    }

    public String getUserspace() {
        return userspace;
    }

    public void setUserspace(String userspace) {
        this.userspace = userspace;
    }

    public String getSystem() {
        return system;
    }

    public void setSystem(String system) {
        this.system = system;
    }

    public String getNice() {
        return nice;
    }

    public void setNice(String nice) {
        this.nice = nice;
    }

    public String getWait() {
        return wait;
    }

    public void setWait(String wait) {
        this.wait = wait;
    }

    public String getHwInterrupt() {
        return hwInterrupt;
    }

    public void setHwInterrupt(String hwInterrupt) {
        this.hwInterrupt = hwInterrupt;
    }

    public String getSwInterrupt() {
        return swInterrupt;
    }

    public void setSwInterrupt(String swInterrupt) {
        this.swInterrupt = swInterrupt;
    }

    public String getSteal() {
        return steal;
    }

    public void setSteal(String steal) {
        this.steal = steal;
    }

    public String getIdle() {
        return idle;
    }

    public void setIdle(String idle) {
        this.idle = idle;
    }

    public Date getUpdatetime() {
        return updatetime;
    }

    public void setUpdatetime(Date updatetime) {
        this.updatetime = updatetime;
    }

    public short getTrendcount() {
        return trendcount;
    }

    public void setTrendcount(short trendcount) {
        this.trendcount = trendcount;
    }

    public String getTrendkey() {
        return trendkey;
    }

    public void setTrendkey(String trendkey) {
        this.trendkey = trendkey;
    }

    public NmsNeDetail getNekey() {
        return nekey;
    }

    public void setNekey(NmsNeDetail nekey) {
        this.nekey = nekey;
    }

    public NodeDefinition getNodeKey() {
        return nodeKey;
    }

    public void setNodeKey(NodeDefinition nodeKey) {
        this.nodeKey = nodeKey;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (trendkey != null ? trendkey.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof NmsNeCpu)) {
            return false;
        }
        NmsNeCpu other = (NmsNeCpu) object;
        if ((this.trendkey == null && other.trendkey != null) || (this.trendkey != null && !this.trendkey.equals(other.trendkey))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "shm_bo.NmsNeCpu[ trendkey=" + trendkey + " ]";
    }
    
}
