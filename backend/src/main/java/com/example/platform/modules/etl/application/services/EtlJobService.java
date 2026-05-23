package com.example.platform.modules.etl.application.services;

import com.example.platform.modules.etl.application.events.EtlJobCompletedEvent;
import com.example.platform.modules.etl.application.events.EtlJobStartedEvent;
import com.example.platform.modules.etl.domain.entities.*;
import com.example.platform.modules.etl.domain.enums.EtlJobStatus;
import com.example.platform.modules.etl.domain.repositories.*;
import com.example.platform.shared.exceptions.EntityNotFoundException;
import com.example.platform.shared.messaging.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
@RequiredArgsConstructor
public class EtlJobService {

    private final EtlJobDefinitionRepository jobDefinitionRepository;
    private final EtlJobExecutionRepository executionRepository;
    private final EtlInvalidRecordRepository invalidRecordRepository;
    private final RawEtlPayloadRepository rawEtlPayloadRepository;
    private final WeatherRecordRepository weatherRecordRepository;
    private final FinanceRecordRepository financeRecordRepository;
    private final ExternalProductRecordRepository externalProductRecordRepository;
    private final HolidayRecordRepository holidayRecordRepository;
    private final EventPublisher eventPublisher;

    public EtlJobDefinition createJobDefinition(EtlJobDefinition def) {
        return jobDefinitionRepository.save(def);
    }

    @Transactional(readOnly = true)
    public List<EtlJobDefinition> listJobDefinitions() {
        return jobDefinitionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public EtlJobDefinition getJobDefinition(UUID id) {
        return jobDefinitionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("EtlJobDefinition not found with id: " + id));
    }

    public EtlJobDefinition updateJobDefinition(UUID id, EtlJobDefinition update) {
        EtlJobDefinition existing = jobDefinitionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("EtlJobDefinition not found with id: " + id));
        existing.setName(update.getName());
        existing.setDescription(update.getDescription());
        existing.setSourceType(update.getSourceType());
        existing.setSourceUrl(update.getSourceUrl());
        existing.setCronExpression(update.getCronExpression());
        existing.setEnabled(update.isEnabled());
        return jobDefinitionRepository.save(existing);
    }

    public void deleteJobDefinition(UUID id) {
        if (!jobDefinitionRepository.existsById(id)) {
            throw new EntityNotFoundException("EtlJobDefinition not found with id: " + id);
        }
        jobDefinitionRepository.deleteById(id);
    }

    public EtlJobExecution executeJob(UUID jobDefinitionId, String triggeredBy) {
        EtlJobDefinition def = getJobDefinition(jobDefinitionId);

        EtlJobExecution execution = EtlJobExecution.builder()
                .jobDefinitionId(def.getId())
                .jobName(def.getName())
                .status(EtlJobStatus.STARTED)
                .startedAt(LocalDateTime.now())
                .triggeredBy(triggeredBy)
                .rawPayloadDb("MONGO")
                .build();
        execution = executionRepository.save(execution);

        eventPublisher.publish(new EtlJobStartedEvent(execution.getId(), execution.getJobName()));

        try {
            execution.setStatus(EtlJobStatus.PROCESSING);
            executionRepository.save(execution);

            switch (def.getSourceType()) {
                case "WEATHER" -> executeWeatherEtl(execution);
                case "FINANCE" -> executeFinanceEtl(execution);
                case "PRODUCTS" -> executeProductsEtl(execution);
                case "HOLIDAYS" -> executeHolidaysEtl(execution);
                default -> throw new IllegalArgumentException("Unknown source type: " + def.getSourceType());
            }

            execution.setStatus(EtlJobStatus.COMPLETED);
            execution.setCompletedAt(LocalDateTime.now());
            execution.setDurationMs(java.time.Duration.between(execution.getStartedAt(), execution.getCompletedAt()).toMillis());
        } catch (Exception e) {
            execution.setStatus(EtlJobStatus.FAILED);
            execution.setCompletedAt(LocalDateTime.now());
            execution.setDurationMs(java.time.Duration.between(execution.getStartedAt(), execution.getCompletedAt()).toMillis());
            execution.setErrorMessage(e.getMessage());
        }

        execution = executionRepository.save(execution);

        eventPublisher.publish(new EtlJobCompletedEvent(
                execution.getId(), execution.getJobName(),
                execution.getStatus().name(), execution.getRecordsProcessed()));

        return execution;
    }

    private void executeWeatherEtl(EtlJobExecution execution) {
        List<Map<String, Object>> mockData = generateMockWeatherData();
        String rawJson = mockData.toString();

        RawEtlPayload rawPayload = RawEtlPayload.builder()
                .jobExecutionId(execution.getId().toString())
                .jobName(execution.getJobName())
                .sourceType("WEATHER")
                .rawData(rawJson)
                .receivedAt(Instant.now())
                .build();
        rawEtlPayloadRepository.save(rawPayload);

        int processed = 0;
        int failed = 0;

        for (Map<String, Object> record : mockData) {
            try {
                String city = (String) record.get("city");
                Double temperature = (Double) record.get("temperature");
                Integer humidity = (Integer) record.get("humidity");
                String description = (String) record.get("description");

                if (city == null || city.isBlank()) {
                    throw new IllegalArgumentException("City is required");
                }

                WeatherRecord weatherRecord = WeatherRecord.builder()
                        .executionId(execution.getId())
                        .city(city)
                        .temperature(temperature)
                        .humidity(humidity)
                        .description(description)
                        .recordedAt(LocalDateTime.now())
                        .build();
                weatherRecordRepository.save(weatherRecord);
                processed++;
            } catch (Exception e) {
                failed++;
                EtlInvalidRecord invalidRecord = EtlInvalidRecord.builder()
                        .executionId(execution.getId())
                        .recordData(record.toString())
                        .validationErrors(e.getMessage())
                        .build();
                invalidRecordRepository.save(invalidRecord);
            }
        }

        execution.setRecordsProcessed(processed);
        execution.setRecordsFailed(failed);
    }

    private void executeFinanceEtl(EtlJobExecution execution) {
        List<Map<String, Object>> mockData = generateMockFinanceData();
        String rawJson = mockData.toString();

        RawEtlPayload rawPayload = RawEtlPayload.builder()
                .jobExecutionId(execution.getId().toString())
                .jobName(execution.getJobName())
                .sourceType("FINANCE")
                .rawData(rawJson)
                .receivedAt(Instant.now())
                .build();
        rawEtlPayloadRepository.save(rawPayload);

        int processed = 0;
        int failed = 0;

        for (Map<String, Object> record : mockData) {
            try {
                String symbol = (String) record.get("symbol");
                BigDecimal price = new BigDecimal(record.get("price").toString());
                Double change = (Double) record.get("change");
                Long volume = ((Number) record.get("volume")).longValue();

                if (symbol == null || symbol.isBlank()) {
                    throw new IllegalArgumentException("Symbol is required");
                }

                FinanceRecord financeRecord = FinanceRecord.builder()
                        .executionId(execution.getId())
                        .symbol(symbol)
                        .price(price)
                        .change(change)
                        .volume(volume)
                        .recordedAt(LocalDateTime.now())
                        .build();
                financeRecordRepository.save(financeRecord);
                processed++;
            } catch (Exception e) {
                failed++;
                EtlInvalidRecord invalidRecord = EtlInvalidRecord.builder()
                        .executionId(execution.getId())
                        .recordData(record.toString())
                        .validationErrors(e.getMessage())
                        .build();
                invalidRecordRepository.save(invalidRecord);
            }
        }

        execution.setRecordsProcessed(processed);
        execution.setRecordsFailed(failed);
    }

    private void executeProductsEtl(EtlJobExecution execution) {
        List<Map<String, Object>> mockData = generateMockProductData();
        String rawJson = mockData.toString();

        RawEtlPayload rawPayload = RawEtlPayload.builder()
                .jobExecutionId(execution.getId().toString())
                .jobName(execution.getJobName())
                .sourceType("PRODUCTS")
                .rawData(rawJson)
                .receivedAt(Instant.now())
                .build();
        rawEtlPayloadRepository.save(rawPayload);

        int processed = 0;
        int failed = 0;

        for (Map<String, Object> record : mockData) {
            try {
                String externalId = (String) record.get("externalId");
                String name = (String) record.get("name");
                BigDecimal price = new BigDecimal(record.get("price").toString());
                String category = (String) record.get("category");
                String description = (String) record.get("description");

                if (externalId == null || externalId.isBlank()) {
                    throw new IllegalArgumentException("External ID is required");
                }
                if (name == null || name.isBlank()) {
                    throw new IllegalArgumentException("Product name is required");
                }

                ExternalProductRecord productRecord = ExternalProductRecord.builder()
                        .executionId(execution.getId())
                        .externalId(externalId)
                        .name(name)
                        .price(price)
                        .category(category)
                        .description(description)
                        .build();
                externalProductRecordRepository.save(productRecord);
                processed++;
            } catch (Exception e) {
                failed++;
                EtlInvalidRecord invalidRecord = EtlInvalidRecord.builder()
                        .executionId(execution.getId())
                        .recordData(record.toString())
                        .validationErrors(e.getMessage())
                        .build();
                invalidRecordRepository.save(invalidRecord);
            }
        }

        execution.setRecordsProcessed(processed);
        execution.setRecordsFailed(failed);
    }

    private void executeHolidaysEtl(EtlJobExecution execution) {
        List<Map<String, Object>> mockData = generateMockHolidayData();
        String rawJson = mockData.toString();

        RawEtlPayload rawPayload = RawEtlPayload.builder()
                .jobExecutionId(execution.getId().toString())
                .jobName(execution.getJobName())
                .sourceType("HOLIDAYS")
                .rawData(rawJson)
                .receivedAt(Instant.now())
                .build();
        rawEtlPayloadRepository.save(rawPayload);

        int processed = 0;
        int failed = 0;

        for (Map<String, Object> record : mockData) {
            try {
                String holidayDateStr = (String) record.get("holidayDate");
                String name = (String) record.get("name");
                String country = (String) record.get("country");

                if (name == null || name.isBlank()) {
                    throw new IllegalArgumentException("Holiday name is required");
                }

                LocalDate holidayDate = LocalDate.parse(holidayDateStr);

                HolidayRecord holidayRecord = HolidayRecord.builder()
                        .executionId(execution.getId())
                        .holidayDate(holidayDate)
                        .name(name)
                        .country(country)
                        .build();
                holidayRecordRepository.save(holidayRecord);
                processed++;
            } catch (Exception e) {
                failed++;
                EtlInvalidRecord invalidRecord = EtlInvalidRecord.builder()
                        .executionId(execution.getId())
                        .recordData(record.toString())
                        .validationErrors(e.getMessage())
                        .build();
                invalidRecordRepository.save(invalidRecord);
            }
        }

        execution.setRecordsProcessed(processed);
        execution.setRecordsFailed(failed);
    }

    private List<Map<String, Object>> generateMockWeatherData() {
        Random random = new Random();
        String[] cities = {"New York", "London", "Tokyo", "Paris", "Berlin", "Sydney", "Moscow", "Dubai"};
        String[] descriptions = {"Sunny", "Cloudy", "Rainy", "Snowy", "Windy", "Foggy", "Stormy", "Clear"};
        List<Map<String, Object>> data = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("city", cities[random.nextInt(cities.length)]);
            record.put("temperature", -5.0 + random.nextDouble() * 40.0);
            record.put("humidity", random.nextInt(100));
            record.put("description", descriptions[random.nextInt(descriptions.length)]);
            data.add(record);
        }
        return data;
    }

    private List<Map<String, Object>> generateMockFinanceData() {
        Random random = new Random();
        String[] symbols = {"AAPL", "GOOGL", "MSFT", "AMZN", "TSLA", "META", "NVDA", "JPM"};
        List<Map<String, Object>> data = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("symbol", symbols[random.nextInt(symbols.length)]);
            record.put("price", 50.0 + random.nextDouble() * 500.0);
            record.put("change", -5.0 + random.nextDouble() * 10.0);
            record.put("volume", 100000 + random.nextLong(5000000));
            data.add(record);
        }
        return data;
    }

    private List<Map<String, Object>> generateMockProductData() {
        Random random = new Random();
        String[] names = {"Wireless Mouse", "Mechanical Keyboard", "USB-C Hub", "Noise Canceling Headphones", "Webcam HD"};
        String[] categories = {"Electronics", "Accessories", "Peripherals", "Audio", "Video"};
        List<Map<String, Object>> data = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("externalId", "EXT-" + UUID.randomUUID().toString().substring(0, 8));
            record.put("name", names[random.nextInt(names.length)]);
            record.put("price", 9.99 + random.nextDouble() * 290.0);
            record.put("category", categories[random.nextInt(categories.length)]);
            record.put("description", "Sample product description for ETL testing");
            data.add(record);
        }
        return data;
    }

    private List<Map<String, Object>> generateMockHolidayData() {
        String[][] holidays = {
                {"2026-01-01", "New Year's Day", "US"},
                {"2026-07-04", "Independence Day", "US"},
                {"2026-12-25", "Christmas Day", "US"},
                {"2026-05-25", "Memorial Day", "US"},
                {"2026-11-26", "Thanksgiving", "US"}
        };
        List<Map<String, Object>> data = new ArrayList<>();

        for (String[] holiday : holidays) {
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("holidayDate", holiday[0]);
            record.put("name", holiday[1]);
            record.put("country", holiday[2]);
            data.add(record);
        }
        return data;
    }

    @Transactional(readOnly = true)
    public List<EtlJobExecution> getExecutionHistory(UUID jobDefinitionId) {
        if (jobDefinitionId != null) {
            return executionRepository.findByJobDefinitionIdOrderByStartedAtDesc(jobDefinitionId);
        }
        return executionRepository.findAllByOrderByStartedAtDesc();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getExecutionDetail(UUID executionId) {
        EtlJobExecution execution = executionRepository.findById(executionId)
                .orElseThrow(() -> new EntityNotFoundException("EtlJobExecution not found with id: " + executionId));
        List<EtlInvalidRecord> invalidRecords = invalidRecordRepository.findByExecutionId(executionId);
        List<RawEtlPayload> rawPayloads = rawEtlPayloadRepository.findByJobExecutionId(executionId.toString());

        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("execution", execution);
        detail.put("invalidRecords", invalidRecords);
        detail.put("rawPayloads", rawPayloads);
        return detail;
    }

    public void cancelJob(UUID executionId) {
        EtlJobExecution execution = executionRepository.findById(executionId)
                .orElseThrow(() -> new EntityNotFoundException("EtlJobExecution not found with id: " + executionId));
        if (execution.getStatus() == EtlJobStatus.STARTED || execution.getStatus() == EtlJobStatus.PROCESSING) {
            execution.setStatus(EtlJobStatus.CANCELLED);
            execution.setCompletedAt(LocalDateTime.now());
            execution.setDurationMs(java.time.Duration.between(execution.getStartedAt(), execution.getCompletedAt()).toMillis());
            executionRepository.save(execution);
        }
    }
}
