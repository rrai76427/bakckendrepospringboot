package com.crl.nms.databases;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "batch_job_instance")
@SequenceGenerator(name = "batch_job_seq", sequenceName = "batch_job_seq", allocationSize = 1)
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchJobInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "batch_job_seq")
    private Long jobInstanceId;

    @Version
    private Long version;

    @Column(name = "job_name", nullable = false, length = 100)
    private String jobName;

    @Column(name = "job_key", nullable = false, length = 32)
    private String jobKey;
}

