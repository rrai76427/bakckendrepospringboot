package com.crl.nms.databases;

import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import lombok.*;

/**
 *
 * @author Satwik Anmol
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "NMS_NE_DEVICE_INTERFACE_DETAIL_LOG")
@Entity
@Transactional
public class NmsNeDeviceInterfaceDetailLog {

    @EmbeddedId
    NmsNeDeviceInterfaceDetailLogPK nmsNeDeviceInterfaceDetailPK;

    @Column(name = "MAC")
    private String mac;

    @Column(name = "STATUS")
    private Short status;

    @Column(name = "TX")
    private String tx;

    @Column(name = "RX")
    private String rx;

    @JoinColumn(name = "NEKEY", referencedColumnName = "NEKEY", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private NmsNeDetail nmsNeDetail;
}
