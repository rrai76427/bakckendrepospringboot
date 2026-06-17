package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddProcess {

    public String deviceName;

    public String deviceType;

    public String processName;

    public String processPath;

    public String userName;

    public String neKey;

    public String deviceLink;
}
