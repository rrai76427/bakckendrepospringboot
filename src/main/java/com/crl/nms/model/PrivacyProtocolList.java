package com.crl.nms.model;

import com.crl.nms.databases.PrivacyProtocolEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrivacyProtocolList {

    List<PrivacyProtocolEnum> privacyProtocol;
}
