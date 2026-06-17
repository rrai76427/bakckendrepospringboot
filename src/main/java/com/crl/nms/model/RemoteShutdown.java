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
public class RemoteShutdown {

    String devicetype;

    String devicename;

    String operationtype;

    String username;

    String remoteuser;

    String remotepassword;
}
