package com.example.platform.modules.etl.domain.repositories;

import com.example.platform.modules.etl.domain.entities.RawEtlPayload;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface RawEtlPayloadRepository extends MongoRepository<RawEtlPayload, String> {
    List<RawEtlPayload> findByJobExecutionId(String jobExecutionId);
}
