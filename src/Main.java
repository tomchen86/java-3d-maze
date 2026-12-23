// javac --module-path $env:PATH_TO_FX --add-modules=javafx.controls,javafx.fxml *.java
// java --module-path $env:PATH_TO_FX --add-modules=javafx.controls,javafx.fxml Main
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class Main extends Application {
	private static Stage mainStage;
	Game game;
	Screen screen;
	KeyInHandler keyInHandler;
	MouseHandler mouseHandler;
	Timeline timeline;

	public static Stage getStage() {
		return mainStage;
	}
	
	@Override
	public void start(Stage stage) throws Exception {
		mainStage = stage;
		stage.setTitle("3D Maze");
		
		KeyInHandler keyInHandler = new KeyInHandler();
		MouseHandler mouseHandler = new MouseHandler();
		
		game = new Game();
		screen = new Screen(game, keyInHandler, mouseHandler);
		
		keyInHandler.setScreen(screen);
		keyInHandler.setGame(game);
		game.setScreen(screen);
		mouseHandler.setScreen(screen);

		screen.update(game, Screen.INITIALIZE);
		stage.setScene(screen.startScene());
		stage.show();

		screen.changePage(0);
		
		timeline = new Timeline(new KeyFrame(Duration.millis(50), ev -> {
				game.update(keyInHandler, mouseHandler, screen);
				screen.update(game, Screen.PLAYER);
		}));
		
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

	}
	public static void main(String[] args) {
		launch(args);
	}
}