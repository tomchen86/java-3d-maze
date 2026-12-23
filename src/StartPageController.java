import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class StartPageController {

	static Game game;
	static Screen screen;
	
	public static void setGame(Game spGame) { game = spGame; }
	public static void setScreen(Screen spScreen) { screen = spScreen; }
	
	String modes[];
	
    @FXML private Label mazeLabel;
    @FXML private Label modeLabel;
	
	public void initialize() {
		modes = new String[3];
		for (int i=0; i<modes.length; i++)
			modes[i] = new String();
		modes[0] = "Normal";
		modes[1] = "3DMaze";
		modes[2] = "Gravity";
	}
	private int getModeIndex(String name) {
		for (int i=0; i<modes.length; i++)
			if (name.equals(modes[i])) return i;
		return -1;
	}
	
	@FXML
    void lastMazeButtonClicked(ActionEvent e) {
		int lastMapIndex;
		lastMapIndex = game.getMazeIndex(mazeLabel.getText());
		lastMapIndex = (lastMapIndex+game.getMazeListLength()-1) % game.getMazeListLength();
		mazeLabel.setText(game.getMazeList().get(lastMapIndex).name);
    }

    @FXML
    void lastModeButtonClicked(ActionEvent e) {
		int index = getModeIndex(modeLabel.getText());
		index = (index+modes.length-1) % modes.length;
		modeLabel.setText(modes[index]);
    }

    @FXML
    void nextMazeButtonClicked(ActionEvent e) {
		int nextMapIndex;
		nextMapIndex = game.getMazeIndex(mazeLabel.getText());
		nextMapIndex = (nextMapIndex+1) % game.getMazeListLength();
		mazeLabel.setText(game.getMazeList().get(nextMapIndex).name);
    }

    @FXML
    void nextModeButtonClicked(ActionEvent e) {
		int index = getModeIndex(modeLabel.getText());
		index = (index+1) % modes.length;
		modeLabel.setText(modes[index]);
    }
	
    @FXML
    void createButtonClicked(ActionEvent e) {
		game.setPage(2);
    }

    @FXML
    void settingButtonClicked(ActionEvent e) {
		game.setPlayMode(0);
		game.changeCurrentMaze(game.getMazeIndex(mazeLabel.getText()));
		game.initializePlayer();
		game.setPage(3);
    }
	
	@FXML
    void startButtonClick(ActionEvent e) {
		game.setPlayMode(getModeIndex(modeLabel.getText()));
		game.initializePlayer();
		game.changeCurrentMaze(game.getMazeIndex(mazeLabel.getText()));		
		game.setPage(1);
    }
}
