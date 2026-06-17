package com.crl.nms.databases;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import jakarta.persistence.*;

@Entity
@Table(name = "batch_job_execution_params")
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BatchJobExecutionParams {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_execution_id", nullable = false)
    private Long jobExecutionId;

    @NotNull
    @Column(name = "parameter_name", length = 100, nullable = false)
    private String parameterName;

    @NotNull
    @Column(name = "parameter_type", length = 100, nullable = false)
    private String parameterType;

    @Column(name = "parameter_value", length = 2500)
    private String parameterValue;

    @NotNull
    @Column(name = "identifying", length = 1, nullable = false)
    private Character identifying;

    @JoinColumn(name = "job_execution_id", referencedColumnName = "job_execution_id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private BatchJobExecution batchJobExecution;

}
