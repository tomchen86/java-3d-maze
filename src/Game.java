import java.util.Vector;

import javafx.beans.property.*;
import javafx.beans.property.SimpleLongProperty;
import javafx.scene.chart.PieChart.Data;

import java.io.*;
import java.net.*;

public class Game {
	private long time, startTime;
	public LongProperty timeP;
	public SimpleStringProperty timeStringP;
	
	private Player player, player2;
	private Vector<MazeData> mazeList;
	private Vector<MazeData3D> maze3DList;
	private MazeData currentMaze;
	private MazeData3D currentMaze3D;
	private CollisionDetect collisionDetect;
	private int page;
	private int playMode;	

	private Socket socket;	
	private int playerID;
	private ReadFromServer rfsRunnble;
	private WriteToServer wtsRunnable;
	public boolean connected;
	
	public Item item[];
	
	Screen screen;

	public Game() {
		player = new Player();
		mazeList = new Vector<MazeData>();
		mazeList.add(new MazeData("Maze1", MazeData.MAP1));
		mazeList.add(new MazeData("Maze2", MazeData.MAP2));
		maze3DList = new Vector<MazeData3D>();
		maze3DList.add(new MazeData3D(0));
		startTime = System.currentTimeMillis();
		page = 0;
		playMode = 0;
		changeCurrentMaze(0);
		collisionDetect= new CollisionDetect();
		timeP = new SimpleLongProperty(0);
		timeStringP = new SimpleStringProperty();
	}
	public void connectToServer() {
		player2 = new Player();
		try {
			socket = new Socket("localhost", 54321);
			//socket = new Socket("localhost", 54321);
			DataInputStream input = new DataInputStream(socket.getInputStream());
			DataOutputStream output = new DataOutputStream(socket.getOutputStream());
			playerID = input.readInt();
			System.out.println("You are player #" + playerID );
			if(playerID == 1) {
				for(int i = 0; i < 15; i++ ) {
					for(int j =0; j < 15; j++) {
						output.writeInt(currentMaze.map[i][j]);
					}
				}
				System.out.println("Wait for player #2 to connect...");
			}else {
				int[][] temp = new int[15][15];
				for(int i = 0; i < 15; i++ ) {
					for(int j =0; j < 15; j++) {
						temp[i][j] = input.readInt();
					}
				}
				currentMaze = new MazeData(" ", temp);
				screen.update(this, Screen.MAZE);
			}
			rfsRunnble = new ReadFromServer(input);
			wtsRunnable = new WriteToServer(output);
			rfsRunnble.waitForStart(); 
		} catch (IOException e) {
			System.out.println("IOException from connectToServer");
		}
	}
	private class ReadFromServer implements Runnable {
		private DataInputStream input;

		public ReadFromServer(DataInputStream in) {
			input = in;
			System.out.println("RFS runnable created");
		}

		public void run() {
			try {
				while(true) {
					if(player2 != null) {
						player2.setX(input.readDouble());
                    	player2.setY(input.readDouble());
						player2.setZ(input.readDouble());
					}
				}
			} catch (IOException e) {
				System.out.println("IOException form RFS run()");
			}
		}
		public void waitForStart() {
			try {
				String startMsg = input.readUTF();
				System.out.print("Message from server: "+ startMsg);
				Thread readThread = new Thread(rfsRunnble);
				Thread writeThread = new Thread(wtsRunnable);
				writeThread.start();
				readThread.start();
				connected = true;
				setPage(1);

			} catch (IOException e) {
				System.out.println("IOException from waitForStart()");
			}
		}
	}
	private class WriteToServer implements Runnable {
		private DataOutputStream output;

		public WriteToServer(DataOutputStream out) {
			output = out;
			System.out.println("WTS runnable created");
		}

		public void run() {
			try {
				while(true) {
					if(player != null) {
						output.writeDouble(player.getX());
						output.writeDouble(player.getY());
						output.writeDouble(player.getZ());
						output.flush();
					}
					try {
						Thread.sleep(15);
					} catch (InterruptedException e) {
						System.out.println("InterruptedException from WTS run()");
					}
				}
			} catch (IOException e) {
				System.out.println("IOException form WTS run()");
			}
		}
	}
	public void setScreen(Screen gScreen) { screen = gScreen; }
	public void setPlayMode(int option) { playMode = option; }
	public int getPlayMode() { return playMode; }
	public void addNewMap(String name, int map[][], int startX, int startY, int goalX, int goalY) {
		mazeList.add(new MazeData(name, map, startX, startY, goalX, goalY));
	}
	public void changeCurrentMaze(int option) {
		switch(playMode) {
			case 0:
				currentMaze = mazeList.get(option);
				if (screen!=null)
 					screen.update(this, Screen.MAZE);
				break;
			case 1:
				currentMaze3D = maze3DList.get(0);
				screen.update(this, Screen.MAZE);
				break;
			case 2:
				break;
		}
		
	}
	public int getMazeListLength() { return mazeList.size(); }
	public int getMazeIndex(String name) { 
		for (int i=0; i<getMazeListLength(); i++) 
			if(name.equals(mazeList.get(i).name)) return i;

		return -1;
	}
	public Vector<MazeData> getMazeList() { return mazeList; }
	public void update(KeyInHandler keyInHandler, MouseHandler mouseHandler, Screen screen) {
		boolean[] command = keyInHandler.getCommand();
		double[] turn = mouseHandler.getCommand();
        time = System.currentTimeMillis() - startTime;
		timeP.set(time / 1000);
		String min, sec;
		int remainTime = 180-(int)(time/1000);
		min = new String((remainTime/60<10)? ("0"+Long.toString(remainTime/60)): Long.toString(remainTime/60));
		sec = new String((remainTime%60<10)? ("0"+Long.toString(remainTime%60)): Long.toString(remainTime%60));
		timeStringP.set(min + ":" + sec);
		mouseHandler.setFocus(true);
		player.change(command, turn, playMode);
		collision(playMode);
		mouseHandler.initialize();
		// hint map
		if (playMode==1) {
			screen.showHintMap((command[8])? true: false);
		};
    }
	public Player getPlayer() { return player; }
	public Player getPlayer2() { 
		if(player2!=null) return player2; 
		else return player;
	}
	public void initializePlayer() {
		startTime = System.currentTimeMillis();
		if(connected == true) player2.initializePos(playMode, getMazeData().startX, getMazeData().startY);
		player.initializePos(playMode, getMazeData().startX, getMazeData().startY);
		
		// item
		if(playMode==2||playMode==0) {
			System.out.println("item[] initialize");
			item = new Item[4];
			item[0] = new Item(13, 12, 0);
		}
	}
	public void initializeItem() {
		
	}
	public void collision(int playMode) {
		switch(playMode) {
			case 0:			// playMode: Normal
				collisionDetect.wallsandPlayer(screen.walls, player);
				collisionDetect.boundaryandPlayer(screen.floor, screen.ceiling, screen.boundary, player);
				break;
			case 1:			// playMode: 3DMaze
				collisionDetect.wallsandPlayer(screen.walls, player);
				collisionDetect.boundaryandPlayer3D(screen.boundary3D, player);
				break;
		}
		// if(player.getperspective() == false) {
		// 	//collisionDetect.wallsandCamera(screen.walls, player);
		// 	collisionDetect.boundaryandPlayerCamera(screen.floor, screen.ceiling, screen.boundary, player);
		// }
	}
	public MazeData getMazeData() { return currentMaze; }
	public MazeData3D getMazeData3D() { return currentMaze3D; }
	public int getPage() { return page;}
	public void setPage(int option) { 
		page = option; 
		screen.changePage(getPage());
	}
	public LongProperty getTime() {return timeP;}
	public StringProperty getTimeString() { return timeStringP; }
}