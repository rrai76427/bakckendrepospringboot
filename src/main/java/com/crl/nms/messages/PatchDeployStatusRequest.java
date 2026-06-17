package com.crl.nms.messages;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;
import java.util.Date;

  /**
 *
 * @author satwikan
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PatchDeployStatusRequest implements Serializable {

    private static final long serialVersionUID = 142L;

    private String patchName;
    private String versionNo;
    private Date buildDate;
    private String nekey;
    private String status;
    private Date updatedOn;
}
