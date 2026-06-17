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
public class TerminalSSHConnection {

    String username;

    String password;

    String neIP;
}
