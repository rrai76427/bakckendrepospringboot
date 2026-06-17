package com.crl.nms.model;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SnmpStatus {

    int ifIndex;

    String ifAdminStatus;

    String ifDescr;

    String ifInDiscards;

    String ifInError;

    String ifInNUCastPackets;

    String ifInOctets;

    String ifInUCastPackets;

    String ifInUnknownProtos;

    String ifLastChange;

    String ifMTU;

    String ifOperStatus;

    String ifOutDiscards;

    String ifOutError;

    String ifOutNUCastPackets;

    String ifOutOctet;

    String ifOutQLen;

    String ifOutUCastPackets;

    String ifPhysicalAddress;

    String ifSpecific;

    String ifSpeed;

    String ifType;

    String updatedOn;
}
