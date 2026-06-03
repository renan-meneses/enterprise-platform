package com.example.platform.modules.etl.application;

import com.example.platform.modules.etl.application.services.EtlJobService;
import com.example.platform.modules.etl.domain.entities.EtlJobDefinition;
import com.example.platform.modules.etl.domain.entities.EtlJobExecution;
import com.example.platform.modules.etl.domain.enums.EtlJobStatus;
import com.example.platform.modules.etl.domain.repositories.EtlJobDefinitionRepository;
import com.example.platform.modules.etl.domain.repositories.EtlJobExecutionRepository;
import com.example.platform.modules.etl.domain.repositories.EtlInvalidRecordRepository;
import com.example.platform.modules.etl.domain.repositories.ExternalProductRecordRepository;
import com.example.platform.modules.etl.domain.repositories.FinanceRecordRepository;
import com.example.platform.modules.etl.domain.repositories.HolidayRecordRepository;
import com.example.platform.modules.etl.domain.repositories.RawEtlPayloadRepository;
import com.example.platform.modules.etl.domain.repositories.WeatherRecordRepository;
import com.example.platform.shared.messaging.EventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EtlJobServiceTest {

    @Mock
    private EtlJobDefinitionRepository jobDefinitionRepository;
    @Mock
    private EtlJobExecutionRepository executionRepository;
    @Mock
    private EtlInvalidRecordRepository invalidRecordRepository;
    @Mock
    private RawEtlPayloadRepository rawEtlPayloadRepository;
    @Mock
    private WeatherRecordRepository weatherRecordRepository;
    @Mock
    private FinanceRecordRepository financeRecordRepository;
    @Mock
    private ExternalProductRecordRepository externalProductRecordRepository;
    @Mock
    private HolidayRecordRepository holidayRecordRepository;
    @Mock
    private EventPublisher eventPublisher;

    private EtlJobService etlJobService;

    private UUID jobDefinitionId;
    private EtlJobDefinition jobDefinition;

    @BeforeEach
    void setUp() {
        etlJobService = new EtlJobService(jobDefinitionRepository, executionRepository,
                invalidRecordRepository, rawEtlPayloadRepository, weatherRecordRepository,
                financeRecordRepository, externalProductRecordRepository, holidayRecordRepository,
                eventPublisher);
        jobDefinitionId = UUID.randomUUID();
        jobDefinition = EtlJobDefinition.builder()
                .id(jobDefinitionId)
                .name("Test ETL Job")
                .sourceType("WEATHER")
                .sourceUrl("https://api.example.com/weather")
                .enabled(true)
                .build();
    }

    @Test
    @DisplayName("executeJob creates execution with STARTED status")
    void executeJob_createsExecutionWithStartedStatus() {
        when(jobDefinitionRepository.findById(jobDefinitionId)).thenReturn(Optional.of(jobDefinition));
        when(executionRepository.save(any(EtlJobExecution.class))).thenAnswer(inv -> {
            EtlJobExecution exec = inv.getArgument(0);
            exec.setId(UUID.randomUUID());
            return EtlJobExecution.builder()
                    .id(exec.getId())
                    .jobDefinitionId(exec.getJobDefinitionId())
                    .jobName(exec.getJobName())
                    .status(exec.getStatus())
                    .startedAt(exec.getStartedAt())
                    .triggeredBy(exec.getTriggeredBy())
                    .rawPayloadDb(exec.getRawPayloadDb())
                    .build();
        });

        etlJobService.executeJob(jobDefinitionId, "admin");

        ArgumentCaptor<EtlJobExecution> captor = ArgumentCaptor.forClass(EtlJobExecution.class);
        verify(executionRepository, times(3)).save(captor.capture());
        EtlJobExecution saved = captor.getAllValues().get(0);
        assertThat(saved.getStatus()).isEqualTo(EtlJobStatus.STARTED);
        assertThat(saved.getTriggeredBy()).isEqualTo("admin");
    }

    @Test
    @DisplayName("executeJob completes and updates status to COMPLETED")
    void executeJob_completesAndSetsCompletedStatus() {
        when(jobDefinitionRepository.findById(jobDefinitionId)).thenReturn(Optional.of(jobDefinition));
        UUID executionId = UUID.randomUUID();
        when(executionRepository.save(any(EtlJobExecution.class))).thenAnswer(inv -> {
            EtlJobExecution exec = inv.getArgument(0);
            if (exec.getId() == null) {
                exec.setId(executionId);
            }
            return exec;
        });

        EtlJobExecution result = etlJobService.executeJob(jobDefinitionId, "admin");

        assertThat(result.getStatus()).isEqualTo(EtlJobStatus.COMPLETED);
        assertThat(result.getCompletedAt()).isNotNull();
        assertThat(result.getDurationMs()).isNotNull();
    }

    @Test
    @DisplayName("executeJob handles errors and sets FAILED status")
    void executeJob_handlesErrorsAndSetsFailedStatus() {
        EtlJobDefinition failingJob = EtlJobDefinition.builder()
                .id(jobDefinitionId)
                .name("Failing ETL Job")
                .sourceType("UNKNOWN")
                .sourceUrl("https://api.example.com/unknown")
                .enabled(true)
                .build();
        when(jobDefinitionRepository.findById(jobDefinitionId)).thenReturn(Optional.of(failingJob));
        UUID executionId = UUID.randomUUID();
        when(executionRepository.save(any(EtlJobExecution.class))).thenAnswer(inv -> {
            EtlJobExecution exec = inv.getArgument(0);
            if (exec.getId() == null) {
                exec.setId(executionId);
            }
            return exec;
        });

        EtlJobExecution result = etlJobService.executeJob(jobDefinitionId, "admin");

        assertThat(result.getStatus()).isEqualTo(EtlJobStatus.FAILED);
        assertThat(result.getErrorMessage()).isNotNull();
    }
}
