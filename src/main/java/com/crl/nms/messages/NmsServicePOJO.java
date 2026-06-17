package com.crl.nms.messages;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NmsServicePOJO {

    public String serviceName="";

    public String serviceStatus="";
}
