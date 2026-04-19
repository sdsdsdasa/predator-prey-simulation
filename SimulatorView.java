import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.scene.Group; 
import javafx.scene.layout.BorderPane; 
import javafx.scene.layout.HBox; 
import javafx.scene.paint.Color; 
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import java.util.List;
import java.util.ArrayList;
import javafx.scene.control.Button;

/**
 * A graphical view of the simulation grid. The view displays a rectangle for
 * each location.
 *
 * @author Yingtao Zheng(Kevin) and Kexin Wang
 * @time 2025.02.21
 * @version 1.0
 */

public class SimulatorView extends Application {
    public static final int GRID_WIDTH = 100;
    public static final int GRID_HEIGHT = 80;    
    public static final int WIN_WIDTH = 650;
    public static final int WIN_HEIGHT = 650;
    
    private static final Color EMPTY_COLOR = Color.WHITE;

    private final Text GENERATION_PREFIX = new Text("Generation: ");
    private final Text POPULATION_PREFIX = new Text("Population:  ");

    private TextFlow genLabel = new TextFlow();
    private TextFlow population = new TextFlow();
    private TextFlow infoLabel = new TextFlow();


    private FieldCanvas fieldCanvas;
    private FieldStats stats;
    private Simulator simulator;
    
    /** new added */
    private Monitor monitor;
    private Label trackedAnimalLabel;
    private Field field;

    /**
     * Create a view of the given width and height.
     * @param height The simulation's height.
     * @param width  The simulation's width.
     */
    @Override
    public void start(Stage stage) {
        this.field = field;
        stats = new FieldStats();
        fieldCanvas = new FieldCanvas(WIN_WIDTH - 50, WIN_HEIGHT - 50);
        fieldCanvas.setScale(GRID_HEIGHT, GRID_WIDTH); 
        simulator = new Simulator(GRID_HEIGHT, GRID_WIDTH); 
        monitor = new Monitor(simulator.getField()); 

        Group root = new Group();

        genLabel.getChildren().addAll(GENERATION_PREFIX);
        Text emptySpace = new Text("  ");
        infoLabel.getChildren().addAll(emptySpace);
        population.getChildren().addAll(POPULATION_PREFIX);
        trackedAnimalLabel = new Label("No animal being tracked.");

        BorderPane bPane = new BorderPane(); 
        HBox infoPane = new HBox();
        HBox popPane = new HBox();
        VBox bottomBox = new VBox();

        infoPane.setSpacing(10);
        infoPane.getChildren().addAll(genLabel, infoLabel);
        popPane.getChildren().addAll(population);

        bPane.setTop(infoPane);
        bPane.setCenter(fieldCanvas);

        bottomBox.getChildren().addAll(population, trackedAnimalLabel);
        bPane.setBottom(bottomBox);

        root.getChildren().add(bPane);
        Scene scene = new Scene(root, WIN_WIDTH, WIN_HEIGHT); 
    
        stage.setScene(scene);          
        stage.setTitle("Predator/Prey Simulation");
        updateCanvas(simulator.getStep(), simulator.getField());

        stage.show();     
    }


    /**
     * Display a short information label at the top of the window.
     */
    public void setInfoText(Text text) {
        infoLabel.getChildren().clear();
        infoLabel.getChildren().add(text);
    }

    /**
     * Show the current status of the field.
     * @param generation The current generation.
     * @param field The field whose status is to be displayed.
     */
    public void updateCanvas(int generation, Field field) {
        genLabel.getChildren().clear();
        Text generationText = new Text(String.valueOf(generation));
        genLabel.getChildren().addAll(GENERATION_PREFIX, generationText);
        stats.reset();
        
        /** new added: get selected animal */
        Animal tracked = monitor.getTrackedAnimal();
        
        for (int row = 0; row < field.getDepth(); row++) {
            for (int col = 0; col < field.getWidth(); col++) {
                Animal animal = field.getObjectAt(row, col);
                Plant plant = field.getPlantAt(row, col);
        
                if (animal != null && animal.isAlive()) {
                    stats.incrementCount(animal);
                    if (animal == tracked) {
                        /** turns selected animal's color to black */
                        fieldCanvas.drawMark(col, row, Color.BLACK);
                    } else {
                        fieldCanvas.drawMark(col, row, animal.getColor());
                    }
                }
                else if (plant != null && plant.isAlive())
                {
                    fieldCanvas.drawMark(col, row, plant.getColor());
                }
                else {
                    fieldCanvas.drawMark(col, row, EMPTY_COLOR);
                }
            }
        }
        
        stats.countFinished();
        population.getChildren().clear();
        population.getChildren().addAll(POPULATION_PREFIX, stats.getPopulationDetails(field));
        
        /** new added: update tracking info*/
        trackedAnimalLabel.setText(monitor.getTrackedAnimalInfo());
    }

    /**
     * Determine whether the simulation should continue to run.
     * @return true If there is more than one species alive.
     */
    public boolean isViable(Field field) {
        return stats.isViable(field);
    }

    /**
     * Run the simulation from its current state for the given number of
     * generations.  Stop before the given number of generations if the
     * simulation ceases to be viable.
     * @param numGenerations The number of generations to run for.
     */
    public void simulate(int numStep) {
        new Thread(() -> {
            for (int gen = 1; gen <= numStep; gen++) {
                simulator.simulateOneStep();
                int step = simulator.getStep();
                Platform.runLater(() -> updateCanvas(simulator.getStep(), simulator.getField()));
                simulator.delay(500);
            }
        }).start();
    }

    /** 
     * Run the simulation from its current step to the next step. 
     * (just for convenience)
     */
    public void simulateOneStep() {
        simulate(1);
    }
    
    /**
     * Reset the simulation to a starting position.
     */
    public void reset() {
        simulator.reset();
        updateCanvas(simulator.getStep(), simulator.getField());
    }
    
    /**
     * Application main that loads and initializes the specified Application class 
     * on the JavaFX Application Thread.
     */
    public static void main(String args[]){           
        launch(args);      
    } 
   
    /** new added: select animal by hand */
    public void trackAnimalAt(int row, int col) {
        Location location = new Location(row, col);
        monitor.trackAnimal(location);
        updateCanvas(simulator.getStep(), simulator.getField());
    }
   
    /**
     * get currrent all animals type and location
     * @return animal info list
     */
    public void getAnimalList() {
        List<String> animalInfo = new ArrayList<>();
        Field field = simulator.getField();
        for (int row = 0; row < field.getDepth(); row++) {
            for (int col = 0; col < field.getWidth(); col++) {
                Animal animal = field.getObjectAt(row, col);
                if (animal != null) {
                    animalInfo.add(animal.getType() + " at " + row + "," + col);
                }
            }
        }
        System.out.println(animalInfo);
    }
}