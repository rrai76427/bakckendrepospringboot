package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AddLink {

    public String deviceName;

    public String deviceType;

    public String deviceStatus;

    public String deviceport;

    public String srcnekey;

    public String srcIp;

    public String destNeKey;

    public String destPort;

    public String userName;

    public List<String> neList;

    public String profileId;

    public String profileName;
}
