
package com.model;

/**
 * Represents a pet accompanying a person or family
 * requesting hurricane relief.
 *
 * @author Myra Walker
 */
public class PetProfile {

    private final String name;
    private final String type;
    private final boolean serviceAnimal;

    /**
     * Creates a pet profile.
     *
     * @param name the pet's name
     * @param type the type of animal
     * @param serviceAnimal whether the pet is a service animal
     */
    public PetProfile(String name, String type, boolean serviceAnimal) {
        this.name = name;
        this.type = type;
        this.serviceAnimal = serviceAnimal;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public boolean isServiceAnimal() {
        return serviceAnimal;
    }
}
