import java.util.List;
import javafx.scene.paint.Color; 

/**
 * Plant.
 * @author Kexin Wang
 * @time 2025.02.21
 * @version 1.0
 */

public class Plant
{
    private boolean alive;
    private Field field;
    private Location location;
    private static final Color PLANT_COLOR = Color.rgb(77,219,35);
    
    /**
     * Create a new plant at location in field.
     * @param field The field currently occupied.
     * @param location The location within the field.
     */
    
    public Plant(Field field, Location location) {
        this.alive = true;
        this.field = field;
        this.location = location;
        field.placePlant(this, location); // ensure plant is stored in field
    }

    public void die()
    {
        this.alive = false;
        field.placePlant(null, location); // remove plant after being eaten
    }

    public boolean isAlive()
    {
        return alive;
    }

    public Color getColor()
    {
        return PLANT_COLOR;
    }

    public Location getLocation()
    {
        return location;
    }
}
