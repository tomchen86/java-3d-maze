import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.Cursor;

public class KeyInHandler implements EventHandler<KeyEvent> {
	private Screen screen;
    private Game game;
    private boolean command[];
    public KeyInHandler() {
        command = new boolean[10];
    }
    public void setScreen(Screen screen) {
		this.screen = screen;
	}
	public void setGame(Game game) {
		this.game = game;
	}
    // 0: onward 1:backward 2:go left 3:go right 4:turn left 5:turn right
    // 6: change perspective
    @Override
    public void handle(KeyEvent ke) {
        if (ke.getEventType() == KeyEvent.KEY_PRESSED) {
            
            if (ke.getCode() == KeyCode.W) command[0] = true;
            if (ke.getCode() == KeyCode.S) command[1] = true;
            if (ke.getCode() == KeyCode.A) command[2] = true;
            if (ke.getCode() == KeyCode.D) command[3] = true;
            if (ke.getCode() == KeyCode.Q) command[4] = true;
            if (ke.getCode() == KeyCode.E) command[5] = true;
            if (ke.getCode() == KeyCode.SPACE) command[7] = true;
			if (ke.getCode() == KeyCode.H) command[8] = true;
            if (ke.getCode() == KeyCode.SHIFT) command[9] = true;

        }else if(ke.getEventType() == KeyEvent.KEY_RELEASED) {

            if (ke.getCode() == KeyCode.W) command[0] = false;
            if (ke.getCode() == KeyCode.S) command[1] = false;
            if (ke.getCode() == KeyCode.A) command[2] = false;
            if (ke.getCode() == KeyCode.D) command[3] = false;
            if (ke.getCode() == KeyCode.Q) command[4] = false;
            if (ke.getCode() == KeyCode.E) command[5] = false;
            if (ke.getCode() == KeyCode.P) command[6] = true;
            if (ke.getCode() == KeyCode.SPACE) command[7] = false;
            if (ke.getCode() == KeyCode.ESCAPE) {
                screen.playScene.setCursor(null);
                screen.menuScene.setCursor(Cursor.DISAPPEAR);				
				game.setPage(0);
			}
			if (ke.getCode() == KeyCode.H) command[8] = false;
            if (ke.getCode() == KeyCode.SHIFT) command[9] = false;
            
        }else if(ke.getEventType() == KeyEvent.KEY_TYPED) {

        }
    }
    public boolean[] getCommand() { return command;}
}