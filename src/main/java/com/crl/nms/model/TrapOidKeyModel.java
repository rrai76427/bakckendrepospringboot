package com.crl.nms.model;

import com.crl.nms.databases.NmsTrapRepositoryPK;
import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrapOidKeyModel {

    NmsTrapRepositoryPK trapOidKey;

    String trapOid;
}
