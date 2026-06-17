package com.crl.nms.messages;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NmsServiceInstallResponsePOJO {

    public List<NmsServicePOJO> data = new ArrayList<>();

    public String type = "";

    public String remarks = "";
}
