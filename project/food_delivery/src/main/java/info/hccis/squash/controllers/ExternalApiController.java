package info.hccis.squash.controllers;

import info.hccis.squash.entity.ExternalApiEntity;
import info.hccis.squash.entity.Meal;
import info.hccis.util.MealApiProcessor;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller for the external API call (Assignment 4). The user types a meal
 * name, the app calls the external meal API (TheMealDB) and shows every
 * attribute of the meals found.
 *
 * Based on the class example ExternalApiController (weather API).
 *
 * @author Harry Abraham
 * @since 20261211
 * Assignment 4
 */
@Controller
@RequestMapping("/meal")
public class ExternalApiController {

    private static final Logger logger = LoggerFactory.getLogger(ExternalApiController.class);

    /**
     * Send the user to the meal lookup page.
     *
     * @param model used to pass an empty search to the view
     * @return meal lookup view
     * @since 20261211
     * @author Harry Abraham
     */
    @RequestMapping("")
    public String home(Model model) {
        model.addAttribute("externalApiEntity", new ExternalApiEntity());
        return "externalapi/meal";
    }

    /**
     * Call the external API with the meal name the user typed and show the
     * meals that come back.
     *
     * @param model used to pass the results to the view
     * @param externalApiEntity holds the meal name the user typed
     * @return meal lookup view showing the results
     * @since 20261211
     * @author Harry Abraham
     */
    @RequestMapping("/submit")
    public String submit(Model model, @ModelAttribute("externalApiEntity") ExternalApiEntity externalApiEntity) {

        String input = externalApiEntity.getInput();

        if (input == null || input.trim().isEmpty()) {
            externalApiEntity.setMessage("Please enter a meal name (example: pizza).");
        } else {
            try {
                ArrayList<Meal> meals = MealApiProcessor.searchMeals(input);
                externalApiEntity.setMeals(meals);
                logger.info("Meal API found " + meals.size() + " meals for " + input);

                if (meals.isEmpty()) {
                    externalApiEntity.setMessage("No meals found for \"" + input.trim() + "\". Try another name.");
                }
            } catch (Exception e) {
                logger.error("Error calling the meal API: " + e.getMessage());
                externalApiEntity.setMessage("Could not reach the meal API. Check the internet connection and try again.");
            }
        }

        model.addAttribute("externalApiEntity", externalApiEntity);
        return "externalapi/meal";
    }
}
