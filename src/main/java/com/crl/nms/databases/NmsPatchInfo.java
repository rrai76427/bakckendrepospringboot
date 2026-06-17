package com.crl.nms.databases;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;

/**
 * @author satwik
 */
@Entity
@Table(
    name = "NMS_PATCH_INFO",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"PATCH_NAME", "NODE_ID", "VERSION_NO"})
    }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NmsPatchInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PATCH_ID")
    private Long patchId;

    @Column(name = "NODE_ID")
    private Integer nodeId;

    @Column(name = "PATCH_NAME")
    private String patchName;

    @Column(name = "VERSION_NO")
    private String versionNo;

    @Column(name = "RELEASE_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date releaseDateTime;

    @Column(name = "BUILD_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date buildDateTime;

    @Column(name = "CHECKSUM")
    private String checksum;

    @Column(name = "PATCH_SIZE")
    private String patchSize;

    @Column(name = "REMARK")
    private String remark;

    @Column(name = "UPDATED_ON")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedOn;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "UPLOAD_START_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date uploadStartDate;

    @Column(name = "UPLOAD_END_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date uploadEndDate;
}
