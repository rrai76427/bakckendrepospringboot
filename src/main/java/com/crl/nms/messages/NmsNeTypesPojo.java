package com.crl.nms.messages;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class NmsNeTypesPojo {
    
    private Short neType;
    
    private String neDesc;
    
    private String neIcon;
    
    private Short specificHw;
    
    private Short pollType;
    
    private Short ipFlg;
    
    private Short pollingInterval;
    
    private Short groupNo;
    
    private int snmpPort;
    
    private Short isSnmpDevice;

    private Short isRamApplicable;

    private Short isCpuApplicable;

    private Short isHddApplicable;

    private Short isPortApplicable;

    private Short isConnectivityApplicable;

}
