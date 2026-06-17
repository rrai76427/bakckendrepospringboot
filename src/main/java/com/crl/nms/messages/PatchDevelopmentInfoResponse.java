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
public class PatchDevelopmentInfoResponse implements Serializable {

    private static final long serialVersionUID = 13434L;

    private String patchId;

    private String deviceName;

    private String patchName;

    private String patchUploadPercentage;

    private String patchCurrentStatus;

    private String updatedOn;
}
