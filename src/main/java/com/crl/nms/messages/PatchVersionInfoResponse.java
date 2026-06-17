package com.crl.nms.messages;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;
import java.util.Map;
/**
 *
 * @author satwikan
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PatchVersionInfoResponse implements Serializable {

    private static final long serialVersionUID = 13432L;

    private Map<String, String> neIpNeDescMap;
    private Object[]            versionList;
}
