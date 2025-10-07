//importing javafx input keys
import static javafx.scene.input.KeyCode.BACK_SPACE;
import static javafx.scene.input.KeyCode.ENTER;

//importing java classes
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

//importing java fx classes
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.layout.Region;
import javafx.util.Duration;
import javafx.animation.SequentialTransition;

/**
 * A JavaFX implementation of the Wordle word-guessing game.
 * 
 * Players attempt to guess a five-letter word within six tries, receiving
 * color-coded feedback after each guess. The game loads valid words from
 * a file and can be played using keyboard input or on-screen buttons.
 */
public class Wordle extends Application{
    //creating main variables 
    private VBox mainBox = new VBox();
    private StackPane [][] gameWords = new StackPane[6][5];
    private Rectangle [][] boxes = new Rectangle[6][5];
    private Text[][] letters = new Text[6][5];
    private int currentRow = 0;
    private int currentColumn = 0;
    private String targetWord = "";
    private Scene scene;
    private ArrayList<String> words = new ArrayList<>();
    private VBox keyboard = new VBox();
    private HBox keyboardRow1 = new HBox(10);
    private HBox keyboardRow2 = new HBox(10);
    private HBox keyboardRow3 = new HBox(10);
    private HashMap<String, Button> keyButtons = new HashMap<>();
    private HashMap<String, Integer> keyStates = new HashMap<>();

    /**
     * Initializes the JavaFX application with the welcome screen.
     * 
     * Loads the word list from a file and creates the welcome screen
     * with the "WORDLE" title and start button. The title displays
     * each letter in a separate styled box.
     * 
     * @param stage The primary stage for this application
     */
    @Override
    public void start(Stage stage) {
        String javaVersion = System.getProperty("java.version");
        String javafxVersion = System.getProperty("javafx.version");
        
        // Loading words from the file
        try (BufferedReader reader = new BufferedReader(new FileReader("src/main/resources/words.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                words.add(line.trim().toUpperCase());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        // Setting up the stage and scene
        mainBox.setSpacing(50);
        scene = new Scene(mainBox, 550, 800);
        mainBox.setAlignment(javafx.geometry.Pos.TOP_CENTER);
        mainBox.setPadding(new Insets(250, 0, 0, 0));

        // Setting up the title
        HBox letterBox = new HBox(10);
        letterBox.setAlignment(Pos.CENTER);

        // Creating the title letters
        for (char character: "WORDLE".toCharArray()){
            Text letter = new Text(String.valueOf(character));
            // Styling the letters
            letter.setFill(Color.LIMEGREEN);
            letter.setFont(Font.font("Arial", 70));

            // Creating a rectangle box for each letter
            Rectangle box = new Rectangle(70, 80);
            // Styling the rectangle box
            box.setFill(Color.WHITE);
            box.setStroke(Color.BLACK);
            box.setStrokeWidth(2);

            // Creating a StackPane to hold the letter and the box
            StackPane letterPane = new StackPane();
            letterPane.getChildren().addAll(box, letter);
            letterBox.getChildren().add(letterPane);
        }
        // Adding the title to the main box
        mainBox.getChildren().add(letterBox);

        // Setting up the start button
        Button startButton = new Button("Start Game");
        startButton.setFont(Font.font("Arial", 20));
        startButton.setTextFill(Color.WHITE);
        startButton.setPrefSize(200,60);
        startButton.setOnAction(this::startGame);
        // Styling the start button
        startButton.setStyle("-fx-background-color: #4CAF50; -fx-padding: 10px 20px; -fx-border-radius: 10px; -fx-background-radius: 5px;");
        // Adding the start button to the main box
        mainBox.getChildren().add(startButton);

        // Setting up the stage
        stage.setScene(scene);
        stage.show();
    }
    /**
     * Initializes a new game of Wordle.
     * 
     * Resets the game state, selects a random target word, and creates
     * the 6x5 game grid. Sets up the virtual keyboard with three rows
     * of buttons and configures key press event handling.
     * 
     * @param event The action event from the start button
     */
    public void startGame(ActionEvent event){
        // Resetting the game state
        currentRow = 0;
        currentColumn = 0;
        keyButtons.clear();
        keyStates.clear();

        // Clearing the main box and setting up the game layout
        mainBox.getChildren().clear();
        mainBox.setPadding(new Insets(40, 0, 0, 0));
        mainBox.setSpacing(10);

        //Choosing a random word from the list of words
        Random random = new Random();
        int randomIndex = random.nextInt(words.size());
        targetWord = words.get(randomIndex).toUpperCase();
System.out.println(targetWord);
        // Setting up the title
        Text wordle = new Text("WORDLE");
        wordle.setFill(Color.LIMEGREEN);
        wordle.setFont(Font.font("Arial", 70));

        //Adding the title to the main box
        mainBox.getChildren().add(wordle);

        // Setting up the game grid
        for (int i = 0; i < 6; i++){
            // Creating a new HBox for each row of letters
            HBox letterBox = new HBox(1);
            letterBox.setSpacing(10);
            letterBox.setAlignment(Pos.CENTER);
            for (int j = 0; j < 5; j++){
                // Creating a new rectangle box for each letter
                boxes [i][j] = new Rectangle(65, 65);
                boxes [i][j].setFill(Color.LIGHTGRAY);
                boxes [i][j].setStrokeWidth(2);

                // Setting the text for each letter
                letters [i][j] = new Text("");
                letters [i][j].setFill(Color.BLACK);
                letters [i][j].setFont(Font.font("Arial", 45));

                // Creating a StackPane to hold the letter and the box  
                gameWords [i][j] = new StackPane();
                gameWords [i][j].getChildren().add(boxes[i][j]);

                gameWords [i][j].getChildren().add(letters[i][j]);
                letterBox.getChildren().add(gameWords[i][j]);
            }
            // Adding the letter box to the main box
            mainBox.getChildren().add(letterBox);
        }
        // Setting up the keyboard layout
        keyboard.setAlignment(Pos.CENTER);
        keyboard.setSpacing(5);
        keyboardRow1.setAlignment(Pos.CENTER);
        keyboardRow1.setSpacing(5);
        keyboardRow2.setAlignment(Pos.CENTER);
        keyboardRow2.setSpacing(5);
        keyboardRow3.setAlignment(Pos.CENTER);
        keyboardRow3.setSpacing(5);
        
        // Clearing the old keyboard layout
        keyboardRow1.getChildren().clear();
        keyboardRow2.getChildren().clear();
        keyboardRow3.getChildren().clear();

        // Creating a new keyboard layout
        Region spacer = new Region();
        spacer.setPrefHeight(20);
        keyboard.getChildren().clear();
        keyboard.getChildren().add(0, spacer);

        // Creating the keyboard buttons
        String[] keysRow1 = {"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"};
        String[] keysRow2 = {"A", "S", "D", "F", "G", "H", "J", "K", "L"};
        String[] keysRow3 = {"Z", "X", "C", "V", "B", "N", "M", "ENTER", "BACK"};

        // Creating buttons for each key in the keyboard layout
        for (String key : keysRow1) {
            Button button = new Button(key);
            button.setFocusTraversable(false);
            button.setFont(Font.font("Arial", 15));
            button.setTextFill(Color.BLACK);
            button.setPrefSize(40, 45);
            button.setStyle("-fx-background-color: white; -fx-border-radius: 5px; -fx-background-radius: 10px;");
            // Setting up the button action to simulate key press
            button.setOnAction(e -> {
                KeyEvent keyEvent = new KeyEvent(KeyEvent.KEY_PRESSED, key, key, null, false, false, false, false);
                handleKeyPress(keyEvent);
            });
            // Adding the button to the keyboard row
            keyboardRow1.getChildren().add(button);
            keyButtons.put(key, button);
        }
        
        // Creating buttons for the second row of the keyboard
        for (String key : keysRow2) {
            Button button = new Button(key);
            button.setFocusTraversable(false);
            button.setFont(Font.font("Arial", 15));
            button.setTextFill(Color.BLACK);
            button.setPrefSize(40, 45);
            button.setStyle("-fx-background-color: white; -fx-border-radius: 5px; -fx-background-radius: 10px;");
            // Setting up the button action to simulate key press
            button.setOnAction(e -> {
                KeyEvent keyEvent = new KeyEvent(KeyEvent.KEY_PRESSED, key, key, null, false, false, false, false);
                handleKeyPress(keyEvent);
            });
            // Adding the button to the keyboard row
            keyboardRow2.getChildren().add(button);
            keyButtons.put(key, button);
        }
        // Creating buttons for the third row of the keyboard
        // Adding ENTER and BACK buttons with special actions
        for (String key : keysRow3) {
            Button button = new Button(key);
            button.setFocusTraversable(false);
            button.setFont(Font.font("Arial", 15));
            button.setTextFill(Color.BLACK);
            
            // Setting up the button action for ENTER and BACK buttons
            if (key.equals("ENTER") || key.equals("BACK")) {
                button.setPrefSize(90, 45);
                // Setting up the button action to simulate key press
                button.setOnAction(e -> {
                    if (key.equals("ENTER")) {
                        KeyEvent keyEvent = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", ENTER, false, false, false, false);
                        handleKeyPress(keyEvent);
                    }
                    else if (key.equals("BACK")) {
                        KeyEvent keyEvent = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", BACK_SPACE, false, false, false, false);
                        handleKeyPress(keyEvent);
                    }
                });
            } 
            else {
                // Setting up the button action for regular keys
                button.setPrefSize(40, 45);
                // Setting up the button action to simulate key press
                button.setOnAction(e -> {
                    KeyEvent keyEvent = new KeyEvent(KeyEvent.KEY_PRESSED, key, key, null, false, false, false, false);
                    handleKeyPress(keyEvent);
                });
                // Adding the button to the keyboard row
                keyButtons.put(key, button);
            }
            // Styling and adding the button to the keyboard row
            button.setStyle("-fx-background-color: white; -fx-border-radius: 5px; -fx-background-radius: 10px;");
            keyboardRow3.getChildren().add(button);
        }
        // Adding the keyboard rows to the keyboard layout
        keyboard.getChildren().addAll(keyboardRow1, keyboardRow2, keyboardRow3);
        mainBox.getChildren().add(keyboard);

        // focusing on the main box to capture key events and setting up the key press handler
        mainBox.requestFocus();
        scene.setOnKeyPressed(this::handleKeyPress);
    }
    /**
     * Animates the checking process for a completed word guess.
     * 
     * Creates a ripple animation effect while coloring each letter box:
     * green for correct position, yellow for right letter in wrong position,
     * and gray for letters not in the word. Updates the keyboard colors
     * and checks for win/loss conditions after animation completes.
     * 
     * @param row The row index to check
     * @param word The complete 5-letter word entered
     */
    private void animateRowCheck(int row, String word) {
        // Creating a sequential transition for the animation
        SequentialTransition sequence = new SequentialTransition();
        
        // Creating a scale transition for each letter in the row
        for (int column = 0; column < 5; column++) {
            // Finalizing the current column for use in the animation
            final int currentColumn = column;
            StackPane letterPane = gameWords[row][column];
            
            // Creating a scale transition for the letter pane
            ScaleTransition scale1 = new ScaleTransition(Duration.millis(150), letterPane);
            scale1.setToX(1.2);
            scale1.setToY(1.2);
            
            // Setting up the action to be performed after the scale transition to create a ripple animation effect
            scale1.setOnFinished(event -> {
                // Retrieving the letters and its corresponding box
                char guessChar = letters[row][currentColumn].getText().charAt(0);
                String letterKey = String.valueOf(guessChar);
                Button keyButton = keyButtons.get(letterKey);
                
                // Setting the color of the box based on the letter's position in the target word
                if (targetWord.charAt(currentColumn) == guessChar) {
                    // Setting the color of the box to light green if the letter is in the correct position
                    boxes[row][currentColumn].setFill(Color.LIGHTGREEN);
                    int currentState = keyStates.getOrDefault(letterKey, 0);
                    // Updating the key state and styling the button accordingly
                    if (currentState < 3) {
                        keyStates.put(letterKey, 3);
                        keyButton.setStyle("-fx-background-color: #6aaa64; -fx-text-fill: white; -fx-border-radius: 5px; -fx-background-radius: 10px;");
                    }
                } 
                else if (targetWord.contains(letterKey)) {
                    // Setting the color of the box to light yellow if the letter is in the word but in the wrong position
                    boxes[row][currentColumn].setFill(Color.rgb(255, 228, 123));
                    int currentState = keyStates.getOrDefault(letterKey, 0);
                    // Updating the key state and styling the button accordingly
                    if (currentState < 2) {
                        keyStates.put(letterKey, 2);
                        keyButton.setStyle("-fx-background-color: #c9b458; -fx-text-fill: white; -fx-border-radius: 5px; -fx-background-radius: 10px;");
                    }
                } 
                else {
                    // Setting the color of the box to gray if the letter is not in the word
                    boxes[row][currentColumn].setFill(Color.GRAY);
                    int currentState = keyStates.getOrDefault(letterKey, 0);
                    // Updating the key state and styling the button accordingly
                    if (currentState < 1) {
                        keyStates.put(letterKey, 1);
                        keyButton.setStyle("-fx-background-color: #787c7e; -fx-text-fill: white; -fx-border-radius: 5px; -fx-background-radius: 10px;");
                    }
                }
            });
            
            // Creating a second scale transition to return the letter pane to its original size
            ScaleTransition scale2 = new ScaleTransition(Duration.millis(150), letterPane);
            scale2.setToX(1.0);
            scale2.setToY(1.0);
            
            // Setting up the action to be performed after the second scale transition
            SequentialTransition letterSequence = new SequentialTransition(letterPane, scale1, scale2);
            // Setting the delay for the letter sequence
            letterSequence.setDelay(Duration.millis(70));
            
            // Adding the letter sequence to the main sequence
            sequence.getChildren().add(letterSequence);
        }
        // Setting up the action to be performed after the entire row animation is complete
        sequence.setOnFinished(event -> {
            // Checking if the guessed word matches the target word or if the maximum number of attempts has been reached
            if (targetWord.equals(word)) {
                mainBox.getChildren().remove(keyboard);
                gameEnd(true);
            } else if (row >= 5) {
                mainBox.getChildren().remove(keyboard);
                gameEnd(false);
            } else if (words.contains(word)) {
                currentRow++;
                currentColumn = 0;
            }
        });
        
        sequence.play();
    }
    /**
     * Displays the game over screen with result and restart button.
     * 
     * Called when the player either wins or loses, showing an appropriate
     * message. If the player lost, the target word is revealed.
     * Includes a button to restart the game.
     * 
     * @param win True if player won, false if player lost
     */
    public void gameEnd(boolean win){
        // Creating game over text and styling it
        Text finishText = new Text();
        if (win){
            finishText.setText("You Win!");
            finishText.setFill(Color.LIMEGREEN);
            finishText.setFont(Font.font("Arial", 40));
        }
        else {
            finishText.setText("You Lose! The word was: " + targetWord);
            finishText.setFill(Color.RED);
            finishText.setFont(Font.font("Arial", 30));
        }
        finishText.setStyle("-fx-font-weight: bold; -fx-text-alignment: center; -fx-padding: 20px;");
        // Adding the game over text to the main box
        mainBox.getChildren().add(finishText);

        // Creating a button to restart the game
        Button playAgain = new Button("Restart Game");
        playAgain.setFont(Font.font("Arial", 20));
        playAgain.setTextFill(Color.WHITE);
        playAgain.setPrefSize(200,60);
        playAgain.setOnAction(this::startGame);
        playAgain.setStyle("-fx-background-color: #4CAF50; -fx-padding: 10px 20px; -fx-border-radius: 10px; -fx-background-radius: 5px;");
        mainBox.getChildren().add(playAgain);
    }
    /**
     * Handles key press events during gameplay.
     * 
     * Processes three types of keyboard input:
     * - Letter keys (A-Z): adds letter to current position if space available
     * - Backspace: removes the last letter entered
     * - Enter: submits the word if row is complete, validates it's in word list
     *   and triggers the checking animation
     * 
     * @param event The key press event
     */
    public void handleKeyPress(KeyEvent event){
        // Handling key press events for the game
        System.out.println(event.getCode());
        String keyText = event.getText().toUpperCase();
        // Checking if key pressed was a backspace or enter key
        if (event.getCode() == BACK_SPACE){
            // If the current column is greater than 0, remove the last letter entered
            if (currentColumn > 0){
                currentColumn--;
                letters[currentRow][currentColumn].setText("");
            }
        }
        else if (event.getCode() == ENTER){
            // If the current column is 5, check if the word is valid and animate the row check
            if (currentColumn == 5){
                if (currentColumn == 5){
                    String word = "";
                    for (int col = 0; col < 5; col++) {
                        Text cell = letters[currentRow][col];
                        word += cell.getText();
                    }
                    
                    if (words.contains(word)) {
                        animateRowCheck(currentRow, word);
                    }
                }
            }
        }
        // Checking if the key pressed is a letter and if the current column is less than 5
        else if (keyText.matches("[A-Z]") && currentColumn < 5) {
            letters[currentRow][currentColumn].setText(keyText);
            currentColumn++;
        }
    }
    
    public static void main(String[] args) {
        // Launching the JavaFX application
        launch();
    }
}