package com.crl.nms.vo;

import com.crl.nms.databases.NmsNeProcessesPK;
import lombok.*;
import java.math.BigDecimal;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NmsNeProcessesVO {

    private Integer procno;

    private Short procstatus;

    private String procpath;

    private String procsize;

    private String proccksum;

    private String runDuration;

    private BigDecimal cpuPercent;

    private BigDecimal memPercent;

    private String ioreadBytes;

    private String iowriteBytes;

    private Short procstate;

    protected NmsNeProcessesPK nmsNeProcessesPK;
}
