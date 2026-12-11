package info.hccis.squash.entity;

import java.util.ArrayList;

/**
 * Entity class to hold the attributes of one meal returned by the external
 * meal API (TheMealDB). Used for Assignment 4.
 *
 * @author Harry Abraham
 * @since 20261211
 * Assignment 4
 */
public class Meal {

    private String idMeal;
    private String mealName;
    private String category;
    private String cuisine;
    private String tags;
    private String instructions;
    private String imageUrl;
    private String youtubeUrl;
    private String sourceUrl;
    private ArrayList<String> ingredients = new ArrayList<>();

    public String getIdMeal() {
        return idMeal;
    }

    public void setIdMeal(String idMeal) {
        this.idMeal = idMeal;
    }

    public String getMealName() {
        return mealName;
    }

    public void setMealName(String mealName) {
        this.mealName = mealName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getYoutubeUrl() {
        return youtubeUrl;
    }

    public void setYoutubeUrl(String youtubeUrl) {
        this.youtubeUrl = youtubeUrl;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public ArrayList<String> getIngredients() {
        return ingredients;
    }

    public void setIngredients(ArrayList<String> ingredients) {
        this.ingredients = ingredients;
    }

    @Override
    public String toString() {
        return "Meal{" + "idMeal=" + idMeal + ", mealName=" + mealName + ", category=" + category
                + ", cuisine=" + cuisine + ", ingredients=" + ingredients.size() + "}";
    }
}
