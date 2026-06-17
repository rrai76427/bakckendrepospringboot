package com.crl.nms.messages;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

  /**
 *
 * @author satwikan
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PatchCreationRequest implements Serializable {

    private static final long serialVersionUID = 142L;

    private String nodeId;
    private String patchName;
    private String versionNo;
    private Date buildDate;
}
