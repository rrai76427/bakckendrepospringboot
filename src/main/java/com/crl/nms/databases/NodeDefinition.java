//package  com.crl.nms.databases;
//
//import java.io.Serializable;
//import java.util.Date;
//import jakarta.persistence.*;
//import jakarta.xml.bind.annotation.XmlRootElement;
//import lombok.*;
//
///**
// *
// * @author Administrator
// */
//@Entity
//@Table(name = "NODE_DEFINITION")
//@XmlRootElement
//@Data
//@Builder
//@Getter
//@Setter
//@AllArgsConstructor
//@NoArgsConstructor
//public class NodeDefinition implements Serializable {
//
//    private static final long serialVersionUID = 1L;
//
//    @Basic(optional = false)
//    @Column(name = "DESCRIPTION")
//    private String description;
//
//    @Basic(optional = false)
//    @Column(name = "LEVEL_ID")
//    private short levelId;
//
//    @Column(name = "TYPE")
//    private String type;
//
//    @Basic(optional = false)
//    @Column(name = "UPDATED_ON")
//    @Temporal(TemporalType.TIMESTAMP)
//    private Date updatedOn;
//
//    @Basic(optional = false)
//    @Column(name = "UPDATED_BY")
//    private String updatedBy;
//
//    @Id
//    @Basic(optional = false)
//    @Column(name = "NODE_KEY")
//    private Integer nodeKey;
//
//    @Basic(optional = false)
//    @Column(name = "NMS_FLAG")
//    private short nmsFlag;
//
//    public NodeDefinition(Integer nodeKey, String description, Short levelId, Date updatedOn, String updatedBy, short nmsFlag) {
//
//        this.nodeKey = nodeKey;
//        this.description = description;
//        this.levelId = levelId;
//        this.updatedOn = updatedOn;
//        this.updatedBy = updatedBy;
//        this.nmsFlag = nmsFlag;
//    }
//}
