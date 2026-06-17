package com.crl.nms.databases;

import jakarta.persistence.*;
import java.util.Date;

/**
 *
 * @author Sneha Prajapati
 */
@Entity
@Table(name = "CPUCONFIG")
public class CPUConfig {

    @Id
    @Basic(optional = false)
    @Column(name = "NEKEY")
    private String nekey;

    @Column(name = "THRESHOLD")
    private int threshold;

    @Column(name = "CURRENTVALUE")
    private int currentValue;

    @Column(name = "UPDATINGTIME")
    private Date updatingTime;

    public CPUConfig() {
    }

    public String getNekey() {
        return nekey;
    }

    public void setNekey(String nekey) {
        this.nekey = nekey;
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    public int getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(int currentValue) {
        this.currentValue = currentValue;
    }

    public Date getUpdatingTime() {
        return updatingTime;
    }

    public void setUpdatingTime(Date updatingTime) {
        this.updatingTime = updatingTime;
    }
}
