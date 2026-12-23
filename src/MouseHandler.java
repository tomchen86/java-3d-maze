import java.awt.AWTException;
import java.awt.Robot;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.Cursor;

public class MouseHandler implements EventHandler<MouseEvent> {
    private double turn[];
    private static double centerX, centerY, x, y;
    private boolean focus, allowFocus;
    private Screen screen;
    
    public void setScreen(Screen screen) {
		this.screen = screen;
	}
    public MouseHandler() {
        turn = new double[2]; 
        turn[0] = 0;
        turn[1] = 0;
        allowFocus = true;
    }
    // 0:turn right 1:turn up
    @Override
    public void handle(MouseEvent me) {
        if(me.getEventType() == MouseEvent.MOUSE_MOVED) {
            if(focus == true) {
                x = me.getScreenX();
                y = me.getScreenY();
                moveCursor(centerX , centerY  );
                if(centerX  != x) {turn[0] += x  - centerX;}
                if(centerY  != y) {turn[1] += centerY - y;}            
            }
        }else if(me.getEventType() == MouseEvent.MOUSE_RELEASED){

            
        }else if(me.getEventType() == MouseEvent.MOUSE_DRAGGED) {

        }else if(me.getEventType() == MouseEvent.MOUSE_ENTERED) {
            
        }else if(me.getEventType() == MouseEvent.MOUSE_EXITED) {
            focus = false;
        }else if(me.getEventType() == MouseEvent.MOUSE_PRESSED){
            if(allowFocus == true) {
                screen.playScene.setCursor(Cursor.NONE);
                
                moveCursor(centerX, centerY );
                focus = true;
            }
        }
       
    }

    public void moveCursor(double screenX, double screenY) {
        Platform.runLater(() -> {
            try {
                Robot robot = new Robot();
                robot.mouseMove((int)screenX, (int)screenY);
            } catch (AWTException e) {
                e.printStackTrace();
            }
        });
    }
    public void initialize() {
        turn[0] = 0;
        turn[1] = 0;
        centerX = Math.floor(Main.getStage().getX() + Main.getStage().getWidth() * 0.5);
        centerY = Math.floor(Main.getStage().getY() + Main.getStage().getHeight() * 0.5);
    }
    public double[] getCommand() { return turn;}
    public void setFocus(boolean allowFocus) { 
        this.allowFocus = allowFocus;
        if(allowFocus == false) {this.focus = allowFocus;}
        //this.focus = allowFocus;
    }
}