package com.example.cdcconsumer.service;

import com.example.cdcconsumer.entities.Employee;
import com.example.cdcconsumer.entities.ProcessedEvent;
import com.example.cdcconsumer.repository.EmployeeRepository;
import com.example.cdcconsumer.repository.ProcessedEventRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class CdcConsumerService {
    private final EmployeeRepository employeeRepo;
    private final ProcessedEventRepository processedRepo;
    private final ObjectMapper mapper = new ObjectMapper();

    public CdcConsumerService(EmployeeRepository employeeRepo, ProcessedEventRepository processedRepo) {
        this.employeeRepo = employeeRepo;
        this.processedRepo = processedRepo;
    }

    @KafkaListener(topics="sqlserver.dbo.Employee")
    @Transactional
    public void consume(ConsumerRecord<String, String> record) throws Exception {
        long offset = record.offset();
        int partition = record.partition();
        System.out.println("Consumed message offset=" + offset + ", partition=" + partition);

        if (record.value() == null) {
            System.out.println("Skipping null record at offset " + offset);
            return;
        }

        JsonNode root = mapper.readTree(record.value());
        String op = root.get("op").asText();
        JsonNode source = root.get("source");
        String commitLsn = source.get("commit_lsn").asText();
        int serialNo = source.get("event_serial_no").asInt();
        String eventId = commitLsn + ":" + serialNo;

        JsonNode after = root.get("after");
        JsonNode before = root.get("before");

        System.out.println("op -> " + op);
//        if (after != null) {
//            System.out.println("after EmployeeID -> " + after.get("EmployeeID").asText());
//        }
//        if (before != null) {
//            System.out.println("before EmployeeID -> " + before.get("EmployeeID").asText());
//        }

        ProcessedEvent pe = processedRepo.findById(eventId)
                .orElse(new ProcessedEvent(
                        eventId,
                        source.get("db").asText(),
                        source.get("table").asText(),
                        commitLsn,
                        op,
                        null,
                        0,
                        false
                ));

        if (pe.isFullyProcessed()) return;

        try {
            if(offset ==5) {
                throw new Exception("retry");
            }
            switch (op) {
                case "c", "u" -> {
                    if (after != null) {
                        Employee emp = new Employee();
                        emp.setEmployeeId(after.get("EmployeeID").asInt());
                        emp.setFirstName(after.get("FirstName").asText());
                        emp.setLastName(after.get("LastName").asText());
                        emp.setEmail(after.get("Email").asText());
                        emp.setHireDate(LocalDate.ofEpochDay(after.get("HireDate").asLong()));
                        emp.setJobTitle(after.get("JobTitle").asText());
                        emp.setSalary(after.get("Salary").asText());
                        emp.setDepartment(after.has("Department") ? after.get("Department").asText() : null);
                        System.out.println("saving.... " + emp.getEmployeeId() + " offset: " + offset + " op: " + op);
                        employeeRepo.save(emp);
                    } else {
                        System.out.println("Skipping 'c/u' event with null 'after' at offset " + offset);
                    }
                }
                case "d" -> {
                    if (before != null) {
                        employeeRepo.deleteById(before.get("EmployeeID").asInt());
                    } else {
                        System.out.println("Skipping 'd' event with null 'before' at offset " + offset);
                    }
                }
                default -> System.out.println("Unknown op: " + op);
            }

            pe.setFullyProcessed(true);
            pe.setProcessedAt(LocalDateTime.now());
            processedRepo.save(pe);

        } catch (Exception e) {
            pe.setRetryCount(pe.getRetryCount() + 1);
            processedRepo.save(pe);
            throw e;
        }
    }

}
