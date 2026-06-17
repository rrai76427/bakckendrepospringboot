package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class KafkaIPModel {

    private String kafkaIp;

    private String clientIp;

    private String messageType;

}
