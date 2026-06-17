package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NmsperfIftableVO {

    private String ifdescr;

    private String iftype;

    private String ifmtu;

    private String ifspeed;

    private String ifphysaddress;

    private String ifadminstatus;

    private String ifoperstatus;

    private String iflastchange;

    private String ifinoctets;

    private String ifinucastpkts;

    private String ifinnucastpkts;

    private String ifindiscards;

    private String ifinerrors;

    private String ifinunknownprotos;

    private String ifoutoctets;

    private String ifoutucastpkts;

    private String ifoutnucastpkts;

    private String ifoutdiscards;

    private String ifouterrors;

    private String ifoutqlen;

    private String ifspecific;

    private String portoccupied;

    private String slotno;

    private String portno;

    private String updatedon;

    private String ifindex;

    private String nekey;

    private String switchAdminstatusClr;

    private String switchOperstatusClr;
}
