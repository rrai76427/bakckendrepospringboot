package com.crl.nms.databases;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

/**
 *
 * @author Satwik Anmol
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Embeddable
@Builder
public class NmsNeDeviceInterfaceDetailLogPK {

    @Basic(optional = false)
    @Column(name = "NEKEY")
    private String nekey;

    @Basic(optional = false)
    @Column(name = "INTERFACE_ID")
    private String interfaceId;

    @Basic(optional = false)
    @Column(name = "TIMESTAMP")
    @Temporal(TemporalType.TIMESTAMP)
    private Date timestamp;
}
