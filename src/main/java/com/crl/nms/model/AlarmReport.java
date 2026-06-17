package com.crl.nms.model;

import com.crl.nms.databases.NmsNeDetail;
import lombok.*;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlarmReport {

    public String devicename;

    public String alarmdesc;

    public String recvdate;

    public String cleardate;

    public String severity;

    public String neStatus;

    public String remarks;

    public NmsNeDetail neKey;
}
