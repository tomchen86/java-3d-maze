import java.util.Vector;
import javafx.scene.shape.Box;

public class CollisionDetect {
     
    private double  setPosition[]; // x+ x- z+ z-
    private int last3D[], boundarylast[], last[], temp[]; // x:0 y:1 z:2
    public CollisionDetect() {
        setPosition = new double[6];
        last = new int[250];
        boundarylast =new int[6];
        temp = new int[500];
        last3D = new int[500];
    }

    public void  boundaryandPlayer(Box floor,Box ceiling, Box[] boundary, Player player) {
        Vector<Box> walls = new Vector<Box>();
        walls.addElement(floor);
        walls.addElement(ceiling);
        for (int i = 0; i < boundary.length; i++) {
            walls.addElement(boundary[i]);
        }
        temp = last.clone();
        last = boundarylast.clone();
        wallsandPlayer(walls, player);
        boundarylast = last.clone();
        last = temp.clone();   
    }    
    public void boundaryandPlayer3D (Box[] boundary, Player player) {
        Vector<Box> walls = new Vector<Box>();
        for (int i = 0; i < boundary.length; i++) {
            walls.addElement(boundary[i]);
        }
        temp = last.clone(); 
        last = last3D.clone();
        wallsandPlayer(walls, player); 
        last3D = last.clone();
        last = temp.clone();  
    }
    public void wallsandPlayer(Vector<Box> walls, Player player) {
            
        for (int i = 0; i < walls.size(); i++) {
            
            double xCenterDis = walls.get(i).getTranslateX() - player.getX();
            double yCenterDis = walls.get(i).getTranslateY() - player.getY();
            double zCenterDis = walls.get(i).getTranslateZ() - player.getZ();
            double xDistance = Math.abs(xCenterDis) - walls.get(i).getWidth() / 2;
            double zDistance = Math.abs(zCenterDis) -  walls.get(i).getDepth() / 2;
            double yDistance = Math.abs(yCenterDis) -  walls.get(i).getHeight() / 2;
            setPosition[0] = walls.get(i).getTranslateX() + walls.get(i).getWidth() / 2 + 15;
            setPosition[1] = walls.get(i).getTranslateX() - walls.get(i).getWidth() / 2 - 15;
            setPosition[2] = walls.get(i).getTranslateZ() + walls.get(i).getDepth() / 2 + 15;
            setPosition[3] = walls.get(i).getTranslateZ() - walls.get(i).getDepth() / 2 - 15;
            setPosition[4] = walls.get(i).getTranslateY() + walls.get(i).getHeight() / 2 + 50;
            setPosition[5] = walls.get(i).getTranslateY() - walls.get(i).getHeight() / 2 - 50;

            if( xDistance <= 15 && zDistance <= 15 && yDistance <= 50){
                //System.out.print(last[i] + " " + walls.get(i).getTranslateY() +" "+player.getY() +" " + i + "\n");
                switch(last[i]) {
                    case 0:
                        if(xCenterDis < 0) {
                            player.stop(last[i], setPosition[0]);
                        }else {
                            player.stop(last[i], setPosition[1]);
                        }
                        break;
                    case 1:
                        if(yCenterDis < 0) {
                            
                            player.stop(last[i], setPosition[4]);
                        }else {
                            player.stop(last[i], setPosition[5]);
                        }
                        break;
                    case 2:
                        if(zCenterDis < 0) {
                            player.stop(last[i], setPosition[2]);
                        }else {
                            player.stop(last[i], setPosition[3]);
                        }
                        break;
                }
            }else if( xDistance <= 15 && zDistance <= 15) {last[i] = 1;}
            else if( zDistance <= 15 && yDistance <= 50) {last[i] = 0;}
            else if( xDistance <= 15 && yDistance <= 50) {last[i] = 2;}
		}
    }
    public void wallsandCamera(Vector<Box> walls, Player player) {
            
        for (int i = 0; i < walls.size(); i++) {
            
            double xCenterDis = walls.get(i).getTranslateX() - player.getPX();
            double yCenterDis = walls.get(i).getTranslateY() - player.getPY();
            double zCenterDis = walls.get(i).getTranslateZ() - player.getPZ();
            double xDistance = Math.abs(xCenterDis) - walls.get(i).getWidth() / 2;
            double zDistance = Math.abs(zCenterDis) -  walls.get(i).getDepth() / 2;
            double yDistance = Math.abs(yCenterDis) -  walls.get(i).getHeight() / 2;
            setPosition[0] = walls.get(i).getTranslateX() + walls.get(i).getWidth() / 2 + 5;
            setPosition[1] = walls.get(i).getTranslateX() - walls.get(i).getWidth() / 2 - 5;
            setPosition[2] = walls.get(i).getTranslateZ() + walls.get(i).getDepth() / 2 + 5;
            setPosition[3] = walls.get(i).getTranslateZ() - walls.get(i).getDepth() / 2 - 5;
            setPosition[4] = walls.get(i).getTranslateY() + walls.get(i).getHeight() / 2 + 5;
            setPosition[5] = walls.get(i).getTranslateY() - walls.get(i).getHeight() / 2 - 5;

            if( xDistance <= 5 && zDistance <= 5 && yDistance <= 5){
                //System.out.print("out");
                //System.out.print(last[i] + " " + walls.get(i).getTranslateY() +" "+player.getY() +" " + i + "\n");
                switch(last[i]) {
                    case 0:
                        if(xCenterDis < 0) {
                            player.stopCamera(last[i], setPosition[0]);
                        }else {
                            player.stopCamera(last[i], setPosition[1]);
                        }
                        break;
                    case 1:
                        if(yCenterDis < 0) {
                            
                            player.stopCamera(last[i], setPosition[4]);
                        }else {
                            player.stopCamera(last[i], setPosition[5]);
                        }
                        break;
                    case 2:
                        if(zCenterDis < 0) {
                            player.stopCamera(last[i], setPosition[2]);
                        }else {
                            player.stopCamera(last[i], setPosition[3]);
                        }
                        break;
                }
            }
		}
    }
    public void  boundaryandPlayerCamera(Box floor,Box ceiling, Box[] boundary, Player player) {
        Vector<Box> walls = new Vector<Box>();
        walls.addElement(floor);
        walls.addElement(ceiling);
        for (int i = 0; i < boundary.length; i++) {
            walls.addElement(boundary[i]);
        }
        wallsandCamera(walls, player);
    }  
}
