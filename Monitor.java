import java.util.List;
import java.util.ArrayList;

/**
 * Monitor mainly has two functions:
 * 1. trackAnimal(Location location) -> select one animal and start tracking
 * 2. getTrackedAnimalInfo() -> get info of selected animal
 * 
 * @author Kexin Wang
 * @time 2025.03.03
 * @version 2.0
 */

public class Monitor {
    private Field field;
    private Animal trackedAnimal; // current selected animal

    public Monitor(Field field) {
        this.field = field;
    }

    /**
     * track one animal
     * @param selected location by hand
     */
    public void trackAnimal(Location location) {
        Animal target = field.getObjectAt(location);
        if (target != null && target.isAlive()) {
            trackedAnimal = target;
            System.out.println("Tracking " + target.getType() + " at " + location);
        } else {
            System.out.println("No living animal at " + location);
            trackedAnimal = null;
        }
    }

    /**
     * get info of selected animal
     * @return info of selected animal
     */
    public String getTrackedAnimalInfo() {
        if (trackedAnimal == null) {
            return "No animal being tracked.";
        } else if (!trackedAnimal.isAlive()) {
            return trackedAnimal.getType() + " died at age " + trackedAnimal.getAge() +
                   " due to " + trackedAnimal.getDeathReason();
        } else {
            return trackedAnimal.getType() + " at " + trackedAnimal.getLocation() +
                   ", Age: " + trackedAnimal.getAge() +
                   ", Sick: " + trackedAnimal.isSick() +
                   ", Food Level: " + String.format("%.2f",trackedAnimal.getFoodLevel()) + 
                   ", Gene: " + trackedAnimal.getGene();
        }
    }

    /**
     * get tracked animal
     * @return the tracked animal object
     */
    public Animal getTrackedAnimal() {
        return trackedAnimal;
    }
}
