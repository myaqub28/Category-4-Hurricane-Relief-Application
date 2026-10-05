package com.model;

/**
 * Represents a person affected by a disaster.
 * A victim does not need to have an account.
 * @author paterson
 */
public class Victim {

    private String firstName;
    private String lastName;
    private int age;
    private boolean hasPetOrServiceAnimal;

    /**
     * Create a victim
     * @param firstName the victim's first name
     * @param lastName the victim's last name
     * @param age the victim's age
     * @param hasPetOrServiceAnimal whether victim has a pet or service animal or not
     */
    public Victim(
        String firstName,
        String lastName,
        int age,
        boolean hasPetOrServiceAnimal
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.hasPetOrServiceAnimal = hasPetOrServiceAnimal;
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

    public boolean gethasPetOrServiceAnimal(){
        return hasPetOrServiceAnimal;
    }
}