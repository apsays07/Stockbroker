package com.riseup.monitoring.service;

import com.riseup.monitoring.dto.SlaRecordDTO;
import java.util.List;

public interface SlaService {
    List<SlaRecordDTO> getSlaRecordsByService(String serviceName);
    SlaRecordDTO recalculateSla(String serviceName, String performedBy);
}
