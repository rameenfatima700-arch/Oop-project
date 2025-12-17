package model;

import java.io.Serializable;


public class JobRequest implements Serializable {

    // Serialization ke liye zaroori
   // private static final long serialVersionUID = 1L;

    private Client client;
    private Worker worker;
    private ServiceCategory serviceCategory; // <-- Yeh field zaroori hai
    private RequestStatus status;
    private RatingScore ratingScore; // Null ho sakta hai agar rating nahi di gayi

    public JobRequest(Client client, Worker worker, ServiceCategory serviceCategory) {
        this.client = client;
        this.worker = worker;
        this.serviceCategory = serviceCategory;
        this.status = RequestStatus.PENDING; // Default status
    }

    // --- GETTERS ---
    public Client getClient() {
        return client;
    }

    public Worker getWorker() {
        return worker;
    }


    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public RatingScore getRatingScore() {
        return ratingScore;
    }

    // --- SETTERS ---

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public void setRatingScore(RatingScore ratingScore) {
        this.ratingScore = ratingScore;
    }

    // --- toString ---
    @Override
    public String toString() {
        // ServiceCategory aur Location use karta hai
        return String.format(
                "Service: %s | Location: %s",
                this.serviceCategory.getName(),
                this.worker.getLocation()
        );
    }
}