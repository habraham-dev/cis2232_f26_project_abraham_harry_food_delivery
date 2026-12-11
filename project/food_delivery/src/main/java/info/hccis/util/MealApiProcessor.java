package info.hccis.util;

import info.hccis.squash.entity.Meal;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Calls the external meal API (TheMealDB) and turns the JSON it sends back
 * into Meal objects. Used for Assignment 4.
 *
 * API: https://www.themealdb.com/api/json/v1/1/search.php?s=[meal name]
 * It is free and needs no API key (the "1" in the address is the free test
 * key for learning). If nothing is found, the API sends {"meals":null}.
 *
 * Based on the class example ApiProcessor (pirate translator): URL encode the
 * text, call the API with UtilityRest.getJsonFromRest and read the answer
 * with JSONObject / JSONArray.
 *
 * @author Harry Abraham
 * @since 20261211
 * Assignment 4
 */
public class MealApiProcessor {

    public static final String URL = "https://www.themealdb.com/api/json/v1/1/search.php?s=";

    //The API sends up to 20 ingredients per meal (strIngredient1 to strIngredient20).
    public static final int MAX_INGREDIENTS = 20;

    /**
     * Search the external API for meals by name.
     *
     * @param mealName all or part of a meal name (example: pizza)
     * @return the meals found (empty if none)
     * @throws IOException if the API could not be reached
     * @since 20261211
     * @author Harry Abraham
     */
    public static ArrayList<Meal> searchMeals(String mealName) throws IOException {

        //URL encode the name so spaces and symbols are sent correctly.
        String encoded = URLEncoder.encode(mealName.trim(), "UTF-8");

        String json = UtilityRest.getJsonFromRest(URL + encoded);
        System.out.println("Meal API json returned=" + json);

        return getMealsFromJson(json);
    }

    /**
     * Read the JSON sent back by the API and build a Meal for each meal in it.
     *
     * @param json the JSON text from the API
     * @return the meals in the JSON (empty if there are none)
     * @since 20261211
     * @author Harry Abraham
     */
    public static ArrayList<Meal> getMealsFromJson(String json) {

        ArrayList<Meal> meals = new ArrayList<>();

        JSONObject jsonObjectOuter = new JSONObject(json);

        //No meal found: the API sends "meals": null
        if (jsonObjectOuter.isNull("meals")) {
            return meals;
        }

        JSONArray jsonArray = jsonObjectOuter.getJSONArray("meals");

        for (int currentIndex = 0; currentIndex < jsonArray.length(); currentIndex++) {

            JSONObject jsonMeal = jsonArray.getJSONObject(currentIndex);

            Meal meal = new Meal();
            meal.setIdMeal(jsonMeal.optString("idMeal"));
            meal.setMealName(jsonMeal.optString("strMeal"));
            meal.setCategory(jsonMeal.optString("strCategory"));
            meal.setCuisine(jsonMeal.optString("strArea"));
            meal.setTags(jsonMeal.optString("strTags"));
            meal.setInstructions(jsonMeal.optString("strInstructions"));
            meal.setImageUrl(jsonMeal.optString("strMealThumb"));
            meal.setYoutubeUrl(jsonMeal.optString("strYoutube"));
            meal.setSourceUrl(jsonMeal.optString("strSource"));

            //Each ingredient is in its own attribute, with its amount in strMeasure.
            for (int number = 1; number <= MAX_INGREDIENTS; number++) {
                String ingredient = jsonMeal.optString("strIngredient" + number).trim();
                if (!ingredient.isEmpty()) {
                    String measure = jsonMeal.optString("strMeasure" + number).trim();
                    meal.getIngredients().add((measure + " " + ingredient).trim());
                }
            }

            meals.add(meal);
        }

        return meals;
    }
}
