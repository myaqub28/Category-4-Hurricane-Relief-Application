package com.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Stores information about a request for hurricane relief.
 *
 * @author Myra Walker
 */
public class ReliefRequest {

    private UUID requestId;
    private RequestType requestType;
    private Urgency urgency;
    private boolean animalAssistanceNeeded;
    private RequestStatus status;
    private LocalDateTime createdAt;
    private User user;
    private LocalDateTime estimatedArrival;
    private Location location;
    private ArrayList<VictimProfile> victims;
    private String contactPhone;
    private String medicalNotes;
    private String petName;
    private String petType;
    private ArrayList<PetProfile> pets = new ArrayList<>();

    /**
     * Recreates a relief request from saved data.
     *
     * @param requestId the saved request ID
     * @param requestType the type of assistance requested
     * @param urgency the urgency of the request
     * @param animalAssistanceNeeded whether animal assistance is needed
     * @param status the saved request status
     * @param createdAt when the request was created
     * @param user the existing user who submitted the request
     * @param estimatedArrival when assistance is expected, or null if unknown
     * @param location the location of the request
     */
    public ReliefRequest(UUID requestId, RequestType requestType,
            Urgency urgency, boolean animalAssistanceNeeded,
            RequestStatus status, LocalDateTime createdAt,
            User user, LocalDateTime estimatedArrival, Location location) {
        this.requestId = requestId;
        this.requestType = requestType;
        this.urgency = urgency;
        this.animalAssistanceNeeded = animalAssistanceNeeded;
        this.status = status;
        this.createdAt = createdAt;
        this.user = user;
        this.estimatedArrival = estimatedArrival;
        this.location = location;
        this.victims = new ArrayList<>();
        if (user != null) {
            this.victims.addAll(user.getVictims());
        }
    }

    /**
     * Creates a new relief request with an ID, creation time, and initial status.
     *
     * @param requestType the type of assistance requested
     * @param urgency the urgency of the request
     * @param animalAssistanceNeeded whether animal assistance is needed
     * @param user the user submitting the request
     * @param location the location of the request
     */
    public ReliefRequest(RequestType requestType, Urgency urgency,
            boolean animalAssistanceNeeded, User user, Location location) {
        this(UUID.randomUUID(), requestType, urgency, animalAssistanceNeeded,
                RequestStatus.SUBMITTED, LocalDateTime.now(), user, null, location);
    }

    /**
     * Updates the request status when a valid status is provided.
     *
     * @param status the new request status
     */
    public void updateStatus(RequestStatus status) {
        if (status != null) {
            this.status = status;
        }
    }

    /**
     * Returns victims associated with the user who made this request.
     *
     * @return the user's victims, or an empty list if no user is associated
     */
    public ArrayList<VictimProfile> getVictims() {
        return new ArrayList<>(victims);
    }

    /**
     * Sets the family members when a request is loaded from JSON.
     *
     * @param victims the people included in the request
     */
    public void setVictims(ArrayList<VictimProfile> victims) {
        if (victims != null) {
            this.victims = new ArrayList<>(victims);
        }
    }

    /**
     * Records the contact, medical, and pet details for this request.
     *
     * @param contactPhone a phone number for the family
     * @param medicalNotes any medical needs affecting transportation
     * @param petName the accompanying pet's name
     * @param petType the type of animal accompanying the family
     */
    public void setRequestDetails(String contactPhone, String medicalNotes,
            String petName, String petType) {
        this.contactPhone = contactPhone;
        this.medicalNotes = medicalNotes;
        this.petName = petName;
        this.petType = petType;

        // Support existing requests containing a single pet.
        pets.clear();

        if (petName != null && !petName.isBlank()) {
        pets.add(new PetProfile(petName, petType, false));
        }
    }

    /**
     * Sets the pets included in this relief request.
     *
     * @param pets the accompanying pets
     */
    public void setPets(ArrayList<PetProfile> pets) {
        this.pets = new ArrayList<>(pets);

        if (!this.pets.isEmpty()) {
            animalAssistanceNeeded = true;
        }

        // Maintain compatibility with the original pet fields.
        if (!this.pets.isEmpty()) {
            petName = this.pets.get(0).getName();
            petType = this.pets.get(0).getType();
        } else {
            petName = null;
            petType = null;
        }
    }

    /**
     * Returns the pets included in this relief request.
     *
     * @return the accompanying pets
     */
    public ArrayList<PetProfile> getPets() {
        return new ArrayList<>(pets);
    }

    /** @return the family's contact number */
    public String getContactPhone() {
        return contactPhone;
    }

    /** @return any special medical needs */
    public String getMedicalNotes() {
        return medicalNotes;
    }

    /** @return the name of the accompanying pet */
    public String getPetName() {
        return petName;
    }

    /** @return the type of accompanying animal */
    public String getPetType() {
        return petType;
    }

    /** @return the request ID */
    public UUID getRequestId() {
        return requestId;
    }

    /** @return the type of assistance requested */
    public RequestType getRequestType() {
        return requestType;
    }

    /** @return the urgency of the request */
    public Urgency getUrgency() {
        return urgency;
    }

    /** @return whether animal assistance is needed */
    public boolean isAnimalAssistanceNeeded() {
        return animalAssistanceNeeded;
    }

    /** @return the current request status */
    public RequestStatus getStatus() {
        return status;
    }

    /** @return when the request was created */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @return the user who submitted this request */
    public User getUser() {
        return user;
    }

    /** @return the estimated arrival time, or null if unknown */
    public LocalDateTime getEstimatedArrival() {
        return estimatedArrival;
    }

    /** @return the location of the request */
    public Location getLocation() {
        return location;
    }

    /**
     * Duplicate detection will be implemented when requests are checked
     * against the shared ReliefRequestList.
     *
     * @return false until duplicate detection is implemented
     */
    private boolean isDuplicate() {
        return false;
    }
}
