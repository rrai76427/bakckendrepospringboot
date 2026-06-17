package com.crl.nms.databases;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "batch_step_execution_context")
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchStepExecutionContext {

    @Id
    @Column(name = "step_execution_id", nullable = false)
    private Long stepExecutionId;

    @Column(name = "short_context", nullable = false, length = 2500)
    private String shortContext;

    @Column(name = "serialized_context")
    private String serializedContext;

    @JoinColumn(name = "step_execution_id", referencedColumnName = "step_execution_id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private BatchStepExecution batchStepExecution;
}

