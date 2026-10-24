package com.model;

/**
 * Represents a person affected by a disaster.
 * A victim does not need to have an account.
 * @author paterson
 */
public class VictimProfile {

    private String firstName;
    private String lastName;
    private int age;
    private boolean hasPet;
    private boolean hasServiceAnimal;

    /**
     * Create a victim
     * @param firstName the victim's first name
     * @param lastName the victim's last name
     * @param age the victim's age
     * @param hasPet whether victim has a pet
     * @param hasServiceAnimal whether victim has a service animal
     */
    public VictimProfile(
        String firstName,
        String lastName,
        int age,
        boolean hasPet,
        boolean hasServiceAnimal
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.hasPet = hasPet;
        this.hasServiceAnimal = hasServiceAnimal;
    }
    /**
     * Accessors
     * @return
     */
    public String getFirstName(){
        return firstName;
    }

    public String getLastName(){
        return lastName;
    }

    public int getAge(){
        return age;
    }

    public boolean gethasPet(){
        return hasPet;
    }

    public boolean gethasServiceAnimal(){
        return hasServiceAnimal;
    }

    /**
     * Sets it so you can choose whether victim has a pet
     * @param hasPet
     */
    public void setPet(boolean hasPet){
        this.hasPet = hasPet;
    }
}