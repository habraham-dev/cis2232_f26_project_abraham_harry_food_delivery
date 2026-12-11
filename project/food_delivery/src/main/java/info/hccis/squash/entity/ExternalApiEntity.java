package info.hccis.squash.entity;

import java.util.ArrayList;

/**
 * Entity class to hold the input and the results of the external API call
 * (Assignment 4). Based on the class example ExternalApiEntity (weather).
 *
 * input:   the meal name the user typed
 * meals:   the meals found by the external API
 * message: a message for the user (example: nothing was found)
 *
 * @author Harry Abraham
 * @since 20261211
 * Assignment 4
 */
public class ExternalApiEntity {

    private String input;
    private ArrayList<Meal> meals = new ArrayList<>();
    private String message;

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public ArrayList<Meal> getMeals() {
        return meals;
    }

    public void setMeals(ArrayList<Meal> meals) {
        this.meals = meals;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
