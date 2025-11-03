package com.toolrental.controller;

import com.toolrental.entity.Log;
import com.toolrental.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/logs")
@CrossOrigin(origins = "*")
@Tag(name = "Logs", description = "System Logs and Audit Trail (Read-only)")
public class LogController {

    private final LogService logService;

    @Autowired
    public LogController(LogService logService) {
        this.logService = logService;
    }

    @GetMapping
    @Operation(summary = "Get all logs", description = "Retrieve paginated system logs with advanced filtering options")
    @ApiResponse(responseCode = "200", description = "Successful retrieval of logs")
    public ResponseEntity<Page<Log>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Log.EventLevel level,
            @RequestParam(required = false) Log.EventSource source,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String workerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Log> logs;
        
        if (startDate != null && endDate != null) {
            logs = logService.findByDateRange(startDate, endDate, pageable);
        } else if (workerId != null && !workerId.trim().isEmpty()) {
            logs = logService.findByWorkerId(workerId.trim(), pageable);
        } else if (category != null && !category.trim().isEmpty()) {
            logs = logService.findByEventCategory(category.trim(), pageable);
        } else if (source != null) {
            logs = logService.findByEventSource(source, pageable);
        } else if (level != null) {
            logs = logService.findByEventLevel(level, pageable);
        } else if (search != null && !search.trim().isEmpty()) {
            logs = logService.search(search.trim(), pageable);
        } else {
            logs = logService.findAll(pageable);
        }
        
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Log> getLogById(@PathVariable Long id) {
        return logService.findById(id)
            .map(log -> ResponseEntity.ok(log))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getEventCategories() {
        List<String> categories = logService.findDistinctEventCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/{category}/actions")
    public ResponseEntity<List<String>> getEventActions(@PathVariable String category) {
        List<String> actions = logService.findDistinctEventActionsByCategory(category);
        return ResponseEntity.ok(actions);
    }

    @GetMapping("/stats/errors")
    public ResponseEntity<Map<String, Long>> getErrorStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("lastHour", logService.countErrorsLastHour());
        stats.put("last24Hours", logService.countErrorsLast24Hours());
        stats.put("lastWeek", logService.countErrorsLastWeek());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/levels")
    public ResponseEntity<Log.EventLevel[]> getEventLevels() {
        return ResponseEntity.ok(Log.EventLevel.values());
    }

    @GetMapping("/sources")
    public ResponseEntity<Log.EventSource[]> getEventSources() {
        return ResponseEntity.ok(Log.EventSource.values());
    }

    @PostMapping("/create")
    public ResponseEntity<?> createLog(@RequestBody LogCreationRequest request) {
        try {
            Log log;
            if (request.getWorkerId() != null && !request.getWorkerId().trim().isEmpty()) {
                log = logService.createWorkerLog(
                    request.getWorkerId(),
                    request.getLevel(),
                    request.getSource(),
                    request.getCategory(),
                    request.getAction(),
                    request.getMessage(),
                    request.getIpAddress()
                );
            } else if (request.getCustomerId() != null && !request.getCustomerId().trim().isEmpty()) {
                log = logService.createCustomerLog(
                    request.getCustomerId(),
                    request.getLevel(),
                    request.getSource(),
                    request.getCategory(),
                    request.getAction(),
                    request.getMessage(),
                    request.getIpAddress()
                );
            } else {
                log = logService.createLog(
                    request.getLevel(),
                    request.getSource(),
                    request.getCategory(),
                    request.getAction(),
                    request.getMessage(),
                    request.getIpAddress()
                );
            }
            return ResponseEntity.ok(log);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    public static class LogCreationRequest {
        private String workerId;
        private String customerId;
        private Log.EventLevel level;
        private Log.EventSource source;
        private String category;
        private String action;
        private String message;
        private String ipAddress;
        
        public LogCreationRequest() {}

        public String getWorkerId() {
            return workerId;
        }

        public void setWorkerId(String workerId) {
            this.workerId = workerId;
        }

        public String getCustomerId() {
            return customerId;
        }

        public void setCustomerId(String customerId) {
            this.customerId = customerId;
        }

        public Log.EventLevel getLevel() {
            return level;
        }

        public void setLevel(Log.EventLevel level) {
            this.level = level;
        }

        public Log.EventSource getSource() {
            return source;
        }

        public void setSource(Log.EventSource source) {
            this.source = source;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getIpAddress() {
            return ipAddress;
        }

        public void setIpAddress(String ipAddress) {
            this.ipAddress = ipAddress;
        }
    }
}