package com.crl.nms.databases;

import java.util.Date;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author satwik
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Setter
@Getter
@Embeddable
public class NmsPatchDeploymentInfoPK {

  @Column(name = "nekey")
  private String neKey;

  @Column(name = "PATCH_ID")
  private Long patchId;
}
