package com.crl.nms.messages;

import java.util.Date;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
public class TopologyDetailsPojo {
    
    private Integer nodeId;
    
    private Short nodeLevel;
    
    private String nodeName;
    
    private String location;
    
    private String locCode;
    
    private Short reserve1;
    
    private String lat;
    
    private String latDir;
    
    private String longitude;
    
    private String longDir;
    
    private Integer parentNodeId;
    
    private Short reserve2;
    
    private Short noOfChild;
    
    private String locUi;
    
    private String nmsIp;
    
    private Short nodeStatus;
    
    private Short linkStatus;
    
    private Long pollInterval;
    
    private String updatedBy;
    
    private Date updatedOn;
    
    private String dbIp;
    
    private String xPos;
    
    private String yPos;
    
    private Short nodeState;
    
    private List<TopologyDetailsPojo> children;

    public TopologyDetailsPojo() {
    }

    public TopologyDetailsPojo(Integer nodeId) {
        this.nodeId = nodeId;
    }

    public Integer getNodeId() {
        return nodeId;
    }

    public void setNodeId(Integer nodeId) {
        this.nodeId = nodeId;
    }

    public Short getNodeLevel() {
        return nodeLevel;
    }

    public void setNodeLevel(Short nodeLevel) {
        this.nodeLevel = nodeLevel;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocCode() {
        return locCode;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public Short getReserve1() {
        return reserve1;
    }

    public void setReserve1(Short reserve1) {
        this.reserve1 = reserve1;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getLatDir() {
        return latDir;
    }

    public void setLatDir(String latDir) {
        this.latDir = latDir;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLongDir() {
        return longDir;
    }

    public void setLongDir(String longDir) {
        this.longDir = longDir;
    }

    public Integer getParentNodeId() {
        return parentNodeId;
    }

    public void setParentNodeId(Integer parentNodeId) {
        this.parentNodeId = parentNodeId;
    }

    public Short getReserve2() {
        return reserve2;
    }

    public void setReserve2(Short reserve2) {
        this.reserve2 = reserve2;
    }

    public Short getNoOfChild() {
        return noOfChild;
    }

    public void setNoOfChild(Short noOfChild) {
        this.noOfChild = noOfChild;
    }

    public String getLocUi() {
        return locUi;
    }

    public void setLocUi(String locUi) {
        this.locUi = locUi;
    }

    public String getNmsIp() {
        return nmsIp;
    }

    public void setNmsIp(String nmsIp) {
        this.nmsIp = nmsIp;
    }

    public Short getNodeStatus() {
        return nodeStatus;
    }

    public void setNodeStatus(Short nodeStatus) {
        this.nodeStatus = nodeStatus;
    }

    public Short getLinkStatus() {
        return linkStatus;
    }

    public void setLinkStatus(Short linkStatus) {
        this.linkStatus = linkStatus;
    }

    public Long getPollInterval() {
        return pollInterval;
    }

    public void setPollInterval(Long pollInterval) {
        this.pollInterval = pollInterval;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Date getUpdatedOn() {
        return updatedOn;
    }

    public void setUpdatedOn(Date updatedOn) {
        this.updatedOn = updatedOn;
    }

    public String getDbIp() {
        return dbIp;
    }

    public void setDbIp(String dbIp) {
        this.dbIp = dbIp;
    }

    public String getXPos() {
        return xPos;
    }

    public void setXPos(String xPos) {
        this.xPos = xPos;
    }

    public String getYPos() {
        return yPos;
    }

    public void setYPos(String yPos) {
        this.yPos = yPos;
    }

    public Short getNodeState() {
        return nodeState;
    }

    public void setNodeState(Short nodeState) {
        this.nodeState = nodeState;
    }    
    
     public List<TopologyDetailsPojo> getChildren() {
        return children;
    }

    public void setChildren(List<TopologyDetailsPojo> children) {
        this.children = children;
    } 
}


