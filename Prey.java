import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import javafx.scene.paint.Color; 

/**
 * A simple model of a prey.
 * 
 * Preys age, move, breed, type, and die.
 * @author Yingtao Zheng(Kevin)
 * @time 2025.02.21
 * @version 1.0
 */

public class Prey extends Animal {
    private static final int MAX_FOOD_LEVEL = 20;
    private static final int PLANT_FOOD_VALUE = 3;
    private static final Random rand = Randomizer.getRandom();
    
    private int age;
    private double foodLevel;
    
    // record animals have already bred in this round
    private static List<Animal> alreadyBred = new ArrayList<>();

    /**
     * Create a new prey. A prey may be created as a new born (age zero
     * and not hungry) or with a random age and food level.
     * 
     * @param isFirstGeneration If true, the prey will have random age and hunger level.
     * @param field The field currently occupied.
     * @param location The location within the field.
     * @param col The color of the prey.
     * @param type The type of the prey.
     * @param isFirstGeneration If true, the prey is the first generation.
     */
    public Prey(Field field, Location location, Color col, Type type, boolean isFirstGeneration) {
        super(field, location, col, type, isFirstGeneration);
        
        if(isFirstGeneration) {
            setAge(rand.nextInt(getMaxAge()));
            foodLevel = rand.nextInt(MAX_FOOD_LEVEL);
        }
        else {
            setAge(0);
            foodLevel = MAX_FOOD_LEVEL;
        }
    }
    
    
    
    /**
     * This is what the prey does most of the time - it runs 
     * around. Sometimes it will breed, die of hunger,
     * or die of old age.
     * @param newPreys A list to return newly born preys.
     */
    public void act(List<Animal> newPreys) {
        super.incrementAge();
        metabolism();
        checkSick();
        if(isAlive()) {
            Breeding.giveBirth(this, newPreys);            
            // Try to move into a free location.
            Location newLocation = getField().getFreeAdjacentLocation(getLocation());
            if(newLocation != null) {
                setLocation(newLocation);
                // if new location exists plant, eat it!
                Plant plant = getField().getPlantAt(newLocation);
                if (plant!=null)
                {
                    plant.die();
                    foodLevel += PLANT_FOOD_VALUE;
                    if (foodLevel > MAX_FOOD_LEVEL) foodLevel = MAX_FOOD_LEVEL;
                }
            }
            else {
                // Overcrowding.
                setDead(DeathReason.OUT_OF_BOUNDS);
            }
        }
    }
    
    /**
     * Natural metabolism. This could result in the prey's death.
     */
    private void metabolism() {
        foodLevel -= getMetabolism();
        if(foodLevel <= 0) {
            setDead(DeathReason.HUNGER);
        }
    }
    
    public double getFoodLevel() {
        return this.foodLevel;
    }
}