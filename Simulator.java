import java.util.Random;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import javafx.scene.paint.Color;
import java.util.HashMap;

/**
 * A simple predator-prey simulator, based on a rectangular field
 * containing preys and predators.
 * 
 * @author Yingtao Zheng(Kevin) and Kexin Wang
 * @time 2025.02.21
 * @version 1.0
 */

public class Simulator {
    
    private static final double LEOPARD_CREATION_PROBABILITY = 0.02;
    private static final double TIGER_CREATION_PROBABILITY = 0.01;
    private static final double FLAMINGO_CREATION_PROBABILITY = 0.09;
    private static final double SHEEP_CREATION_PROBABILITY = 0.07;
    private static final double LION_CREATION_PROBABILITY = 0.01;


    private List<Animal> animals;
    private Field field;
    private int step;
    
    /**
     * Create a simulation field with the given size.
     * @param depth Depth of the field. Must be greater than zero.
     * @param width Width of the field. Must be greater than zero.
     */
    public Simulator(int depth, int width) {
        animals = new ArrayList<>();
        field = new Field(depth, width);
        reset();
    }
    
    /**
     * Run the simulation from its current state for a single step.
     * Iterate over the whole field updating the state of each
     * predator and prey.
     */
    public void simulateOneStep() {
        Breeding.clearBreedingList();
        step++;
        List<Animal> newAnimals = new ArrayList<>();        
        List<Animal> deadAnimals = new ArrayList<>();
        List<Animal> AnimalsPriority = new ArrayList<>();

        //Predators are competing for the food. Stronger predators will act first.
        //Priority is defined in the Animal class (Lion > Tiger > Leopard)
        for (Animal.Type curType: Animal.Type.values()){ //current type of animal that should act
            for(Iterator<Animal> it = animals.iterator(); it.hasNext(); ) {
                Animal animal = it.next();
                if (animal.getType() == curType){
                    animal.act(newAnimals);
                    if(! animal.isAlive()) {
                        deadAnimals.add(animal);
                    }
                }
            }
        }
        animals.removeAll(deadAnimals);       
        animals.addAll(newAnimals);
    }
        
    /**
     * Reset the simulation to a starting position.
     */
    public void reset() {
        step = 0;
        animals.clear();
        populate();
    }
    
    /**
     * Randomly populate the field with predators and preys.
     */
    private void populate() {
        Random rand = Randomizer.getRandom();
        field.clear();
        
        HashMap<Animal.Type, Color> colors = Animal.colors;
        
        if (colors.isEmpty()){
            for (int i=0; i < Animal.Type.values().length; i++){
                Animal.Type animalType = Animal.Type.values()[i];
                Color color = Animal.AnimalColors.get(i);
                colors.put(animalType, color);
            }
        }

        for(int row = 0; row < field.getDepth(); row++) {
            for(int col = 0; col < field.getWidth(); col++) {
                if(rand.nextDouble() <= LEOPARD_CREATION_PROBABILITY) {
                    Location location = new Location(row, col);
                    Predator leopard = new Predator(field, location, colors.get(Animal.Type.LEOPARD), Animal.Type.LEOPARD, true); // first generation
                    animals.add(leopard);
                }
                else if(rand.nextDouble() <= TIGER_CREATION_PROBABILITY) {
                    Location location = new Location(row, col);
                    Predator tiger = new Predator(field, location, colors.get(Animal.Type.TIGER), Animal.Type.TIGER, true); // first generation
                    animals.add(tiger);
                }
                else if(rand.nextDouble() <= FLAMINGO_CREATION_PROBABILITY) {
                    Location location = new Location(row, col);
                    Prey flamingo = new Prey(field, location, colors.get(Animal.Type.FLAMINGO), Animal.Type.FLAMINGO, true); // first generation
                    animals.add(flamingo);
                }
                else if(rand.nextDouble() <= SHEEP_CREATION_PROBABILITY) {
                    Location location = new Location(row, col);
                    Prey sheep = new Prey(field, location, colors.get(Animal.Type.SHEEP), Animal.Type.SHEEP, true); // first generation
                    animals.add(sheep);
                }
                else if(rand.nextDouble() <= LION_CREATION_PROBABILITY) {
                    Location location = new Location(row, col);
                    Predator lion = new Predator(field, location, colors.get(Animal.Type.LION), Animal.Type.LION, true); // first generation
                    animals.add(lion);
                }
                // else leave the location empty.
            }
        }

        for (int row = 0; row < field.getDepth(); row++)
        {
            for (int col = 0; col < field.getWidth(); col++)
            {
                if (field.getObjectAt(row, col) == null)
                {
                    Location loc = new Location(row, col);
                    field.placePlant(new Plant(field, loc), loc);
                }
            }
        }
    }
    
    /**
     * Pause for a given time.
     * @param millisec  The time to pause for, in milliseconds
     */
    public void delay(int millisec) {
        try {
            Thread.sleep(millisec);
        }
        catch (InterruptedException ie) {
            // wake up
        }
    }
    

    public Field getField() {
        return field;
    }

    public int getStep() {
        return step;
    }
}