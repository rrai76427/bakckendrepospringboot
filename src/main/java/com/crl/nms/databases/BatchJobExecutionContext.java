package com.crl.nms.databases;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "batch_job_execution_context")
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchJobExecutionContext {

    @Id
    @Column(name = "job_execution_id", nullable = false)
    private Long jobExecutionId;

    @Column(name = "short_context", nullable = false, length = 2500)
    private String shortContext;

    @Column(name = "serialized_context")
    private String serializedContext;

    @JoinColumn(name = "job_execution_id", referencedColumnName = "job_execution_id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private BatchJobExecution batchJobExecution;

}