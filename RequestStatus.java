package model;

// Add REJECTED and IN_PROGRESS statuses
public enum RequestStatus {
    ACCEPTED,      // Initial status when client books a worker (Pending acceptance by worker)
    IN_PROGRESS,   // Status when worker accepts the job
    COMPLETED,     // Status when job is done and ready for rating
    REJECTED,
    PENDING;// Status when worker declines the job
}
