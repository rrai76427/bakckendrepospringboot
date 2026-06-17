package com.crl.nms.messages;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;

/**
 *
 * @author satwikan
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PatchInfoResponse implements Serializable {

    private static final long serialVersionUID = 134L;

    private Long patchId;

    private String patchName;

    private String checksum;

    private String patchSize;

    private String versionNo;

    private String updatedOn;
}
