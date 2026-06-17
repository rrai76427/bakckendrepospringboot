package com.crl.nms.databases;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;
import java.util.Date;

/**
* @author satwik
*/
@Entity
@Table(name = "NMS_PATCH_DEPLOYMENT_INFO")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NmsPatchDeploymentInfo implements Serializable {

   private static final long serialVersionUID = 123L;

   @EmbeddedId
   private NmsPatchDeploymentInfoPK nmsPatchDeploymentInfoPK;

   @Column(name = "PATCH_NAME")
   private String patchName;

   @Column(name = "VERSION_NO")
   private String versionNo;

   @Column(name = "PATCH_DEPLOY_PERCENTAGE")
   private String patchDeployPercentage;

   @Column(name = "PATCH_CURRENT_STATUS")
   private String patchCurrentStatus;

   @Column(name = "UPDATED_ON")
   @Temporal(TemporalType.TIMESTAMP)
   private Date updatedOn;
}
