// scene/subScene & parent nodes
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.layout.*;
// shapes & controls
import javafx.scene.shape.*; 
import javafx.scene.control.*;
// camera & position/angle
import javafx.scene.PerspectiveCamera; 
import javafx.scene.transform.*;
// some properties
import javafx.scene.paint.*;
import javafx.geometry.*;
import javafx.scene.text.Font;
// collection(container)
import java.util.*;
// eventHandle
import javafx.scene.input.MouseEvent;
import javafx.scene.input.MouseDragEvent;
import javafx.application.Platform;
import javafx.beans.property.SimpleLongProperty;
import javafx.event.EventHandler;
// rotating item box
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.scene.image.Image;

public class Screen {
	// update option
	static final int INITIALIZE=0, PLAYER=1, MAZE=2;
	
	// color constants
	final PhongMaterial BLUE1, BLUE2, SKYBLUE, RED;
	
	// pages
	Scene menuScene;
	Parent menuRoot;
	
	Scene playScene;
	Pane playRoot;
	SubScene sub3D;
	Group root3D;
	GridPane hintMap;
	
	Scene drawMapScene, multiPlayscene;
	BorderPane drawMapRoot;
	
	// draw map
	int fill = 0;	// 0: blue, 1: black, 2: start(red), 3: goal(green), 4: release(keep start/goal visible)
	
	// camera, camera angle and position
	PerspectiveCamera camera;	Rotate yRotate, xRotate;	Translate pivot;
	
	// hintMap
	Rectangle rectHintMap[][];
	Rotate yRotateMap, xRotateMap; Translate pivotMap;
	
	// Light
	PointLight light;
	PointLight goalLight, startLight;
	
	// objects in maze
	Box floor, boundary[], ceiling, endPoint, playerModel, enemyModel, boundary3D[];
	Vector<WallData> wallData;
	Vector<WallData3D> wallData3D;
	Vector<Box> walls;
	
	// playScene 2D objects
	Rectangle block1, block2;
	Pane goalMap;
	Circle map_player, map_enemy, map_goal;
	Label timeLabel;
	
	// item
	Box itemBox[];
	
	// other classes' reference
	Game game;
	
	public Scene startScene() {	return menuScene; }
	
	public void changePage(int option) {
		switch(option) {
			case 0:		// menu (starting page)
				Main.getStage().setScene(menuScene);
				// deal with other thing (map, event)
				break;
			case 1:
				//root_Normal;
				Main.getStage().setScene(playScene);
				playRoot.requestFocus();
				break;
			case 2:
				createDrawMapPage();
				Main.getStage().setScene(drawMapScene);
				//drawMapSubScene.requestFocus();
				break;
			case 3:
				createMultiPlayPage();
				Main.getStage().setScene(multiPlayscene);
			default:
				//root_Menu;
				break;
		}
	}
	
	public Screen(Game game, KeyInHandler keyInHandler, MouseHandler mouseHandler) throws Exception {	
		
		this.game = game;
		
		// create the subScene objects
		createMenuPage();
		createNormalPage(keyInHandler, mouseHandler);
		createDrawMapPage();
		
		// define the color constant
		BLUE1 = new PhongMaterial(Color.rgb(51, 133, 255));
		BLUE1.setSpecularPower(0);
		BLUE2 = new PhongMaterial(Color.rgb(51, 102, 255));
		BLUE2.setSpecularPower(0);
		SKYBLUE = new PhongMaterial(Color.rgb(204, 242, 255));
		RED = new PhongMaterial(Color.rgb(220, 20, 60));
	}
	
	public void createMenuPage() throws Exception {
		menuRoot = FXMLLoader.load(getClass().getResource("StartPage.fxml"));
		menuScene = new Scene(
			menuRoot,
			600, 400
		);
		StartPageController.setGame(game);
		StartPageController.setScreen(this);
	}
	
	private void createNormalPage(KeyInHandler keyInHandler, MouseHandler mouseHandler) {
		
		playRoot = new Pane();
		playScene = new Scene(
			playRoot,
			600, 400,
			false
		);
		
		// set the normal mode subScene
		root3D = new Group();		
		
		sub3D = new SubScene(
			root3D,
			600, 400,
			true,
			SceneAntialiasing.BALANCED
		);
		sub3D.widthProperty().bind(playScene.widthProperty());
		sub3D.heightProperty().bind(playScene.heightProperty());
		playRoot.getChildren().add(sub3D);
		
		// 2D objects setting
		// -- timeLabel
		timeLabel = new Label();
		timeLabel.textProperty().bind(game.getTimeString());
		timeLabel.setTextFill(Color.rgb(230, 230, 230));
		timeLabel.layoutXProperty().bind(playScene.widthProperty().multiply(250./600.));
		timeLabel.layoutYProperty().bind(playScene.heightProperty().multiply(45./400.));
		
		// -- block1 & block2
		block1 = new Rectangle();
		block2 = new Rectangle();
		
		block1.widthProperty().bind(playScene.heightProperty().divide(5));
		block1.heightProperty().bind(playScene.heightProperty().divide(5));
		block1.layoutXProperty().bind(playScene.widthProperty().multiply(385./600.));
		block1.layoutYProperty().bind(playScene.heightProperty().multiply(22./400.));
		block2.widthProperty().bind(playScene.heightProperty().divide(5));
		block2.heightProperty().bind(playScene.heightProperty().divide(5));
		block2.layoutXProperty().bind(playScene.widthProperty().multiply(490./600.));
		block2.layoutYProperty().bind(playScene.heightProperty().multiply(22./400.));
		
		block1.setFill(Color.rgb(0, 0, 0, 0));
		block2.setFill(Color.rgb(0, 0, 0, 0));
		block1.setStroke(Color.rgb(230, 230, 230));
		block2.setStroke(Color.rgb(230, 230, 230));
		
		// --goalMap
		goalMap = new Pane();
		goalMap.setStyle("-fx-background-color:black; -fx-border-color: white");
		goalMap.layoutXProperty().bind(playScene.widthProperty().multiply(48./600.));
		goalMap.layoutYProperty().bind(playScene.heightProperty().multiply(22./400.));
		goalMap.prefWidthProperty().bind(playScene.heightProperty().multiply(90./400.));
		goalMap.prefHeightProperty().bind(playScene.heightProperty().multiply(90./400.));
		
		map_player = new Circle(20, 20, 2.5);
		map_enemy = new Circle(40, 40, 2.5);
		map_goal = new Circle(60, 60, 2.5);
		map_player.setFill(Color.BLUE);
		map_enemy.setFill(Color.YELLOW);
		map_goal.setFill(Color.GREEN);
		map_player.radiusProperty().bind(playScene.heightProperty().divide(160));
		map_enemy.radiusProperty().bind(playScene.heightProperty().divide(160));
		map_goal.radiusProperty().bind(playScene.heightProperty().divide(160));
		
		playScene.heightProperty().addListener(
			(t, oldVal, newVal) -> {
				map_goal.setCenterX(game.getMazeData().goalX *6 *newVal.doubleValue()/400.);
				map_goal.setCenterY(game.getMazeData().goalY *6 *newVal.doubleValue()/400.);
				
			}
		);
		
		goalMap.getChildren().addAll(map_player, map_enemy, map_goal);
		
		playRoot.getChildren().addAll(timeLabel, block1, block2, goalMap);
		//playRoot.getChildren().addAll(timeLabel);
		
		playScene.setOnKeyPressed(keyInHandler);
		playScene.setOnKeyReleased(keyInHandler);
		playScene.setOnKeyTyped(keyInHandler);
		playScene.setOnMouseDragged(mouseHandler);
		playScene.setOnMousePressed(mouseHandler);
		playScene.setOnMouseReleased(mouseHandler);
		playScene.setOnMouseMoved(mouseHandler);
		playScene.setOnMouseExited(mouseHandler);
		playScene.setOnMouseEntered(mouseHandler);
		
		// set background color
		playScene.setFill(Color.rgb(204, 242, 255));
		
		// set the camera
		camera = new PerspectiveCamera(true);		
		camera.setFarClip(10000);
		yRotate = new Rotate(0, Rotate.Y_AXIS);	
		xRotate = new Rotate(0, Rotate.X_AXIS);
		pivot = new Translate();
		camera.getTransforms().addAll(pivot, yRotate, xRotate);
		camera.setFieldOfView(50);
		
		sub3D.setCamera(camera);
		
		// set the Point light
		light = new PointLight();
		//light.getTransforms().addAll(pivot, yRotate, xRotate);
		light.getTransforms().addAll(yRotate, xRotate);
		light.translateXProperty().bind(pivot.xProperty().multiply(1.5));
		light.translateYProperty().bind(pivot.yProperty().multiply(1.5));
		light.translateZProperty().bind(pivot.zProperty());
		
		light.setMaxRange(2000);
		light.setConstantAttenuation(1);
		light.setLinearAttenuation(0.0002);
		light.setQuadraticAttenuation(0.0000002);
				
		// set the hint map
		hintMap = new GridPane();
		root3D.getChildren().add(hintMap);
		pivotMap = new Translate();
		hintMap.getTransforms().addAll(pivotMap, yRotate);
		
		Rectangle rect[][] = new Rectangle[11][];
		for (int i=0; i<11; i++) rect[i] = new Rectangle[11];
		for (int i=0; i<11; i++) {
			for (int j=0; j<11; j++) {
				rect[i][j] = new Rectangle(5, 5);
				//rect[i][j].setStroke(Color.GREY);
				if (i==0||j==0||i==10||j==10) 
					rect[i][j].setFill(Color.BLACK);
				hintMap.add(rect[i][j], j, i);
				rect[i][j].setStrokeWidth(0.5);
				rect[i][j].setStroke(Color.GREY);
				rect[i][j].setStrokeType(StrokeType.INSIDE);
			}
		}
		rectHintMap = rect;
		hintMap.setVisible(false);
		
	}
	private void createDrawMapPage() {
		
		// Parent node: BorderPane
		drawMapRoot = new BorderPane();
		drawMapRoot.setMaxSize(600, 400);
		
		drawMapScene = new Scene(
			drawMapRoot,
			600, 400
		);
		
		// create Rectangles
		Rectangle rect[][] = new Rectangle[15][];
		for (int i=0; i<15; i++)
			rect[i] = new Rectangle[15];
		for (int i=0; i<15; i++)
			for (int j=0; j<15; j++)
				rect[i][j] = new Rectangle(25, 25);
		
		for (int i=1; i<14; i++)
			for (int j=1; j<14; j++)
				rect[i][j].setFill(Color.rgb(51, 133, 255));
		//rect[0][1].setFill(Color.rgb(51, 133, 255));
		rect[1][1].setFill(Color.GREEN);
		rect[13][13].setFill(Color.RED);
		
		// GridPane
		GridPane gridPane = new GridPane();
		for (int i=0; i<15; i++) {
			for (int j=0; j<15; j++)
				gridPane.add(rect[i][j], j, i);
		}
		gridPane.setHgap(1);
		gridPane.setVgap(1);
		drawMapRoot.setCenter(gridPane);
		
		// Pane & Buttons
		Pane pane = new Pane();
		pane.setMaxSize(200, 400);
		pane.setMinSize(200, 400);
		Button createButton = new Button("Create");
		Button cancelButton = new Button("Cancel");
		createButton.setPrefSize(100, 30);
		createButton.setLayoutX(50);	createButton.setLayoutY(120);
		cancelButton.setPrefSize(100, 30);
		cancelButton.setLayoutX(50);	cancelButton.setLayoutY(200);
		pane.getChildren().addAll(createButton, cancelButton);
		
		drawMapRoot.setRight(pane);
		
		// set the event of the rectangle
		for (int i=1; i<14; i++) {
			for (int j=1; j<14; j++) {
				rect[i][j].setOnMousePressed(
					e -> {
						//System.out.println("pressed");
						int m=1, n=1;
						boolean find = false;
						for (m=1; m<14; m++) {
							for (n=1; n<14; n++) {
								if (e.getSource()==rect[m][n]) {
									if (rect[m][n].getFill()==Color.BLACK) fill = 1;
									else if (rect[m][n].getFill()==Color.RED) fill = 2;
									else if (rect[m][n].getFill()==Color.GREEN) fill = 3;
									else fill = 0;
										
									if (fill==0) rect[m][n].setFill(Color.BLACK);
									else if (fill==1) rect[m][n].setFill(Color.rgb(51, 133, 255));
									find = true;
									break;
								}
							}
							if (find) break;
						}
					}
				);
				rect[i][j].setOnDragDetected(
					e -> {
						//System.out.println("drag detected");
						int m=1, n=1;
						for (m=1; m<14; m++) {
							for (n=1; n<14; n++) {
								if (e.getSource()==rect[m][n]) {
									rect[m][n].startFullDrag();
									break;
								}
							}
						}
					}
				);
				rect[i][j].setOnMouseDragExited(
					e -> {		
						//System.out.println("drag exit");
						int m=1, n=1;
						for (m=1; m<14; m++) {
							for (n=1; n<14; n++) {
								if (e.getSource()==rect[m][n]) {
									if (fill==2 || fill==3) 
										rect[m][n].setFill(Color.rgb(51, 133, 255));									
								}
							}
						}
					}
				);
				rect[i][j].setOnMouseDragReleased(
					e -> {		
						//System.out.println("drag release");
						int m=1, n=1;
						for (m=1; m<14; m++) {
							for (n=1; n<14; n++) {
								if (e.getSource()==rect[m][n]) {
									fill = 4;	
								}
							}
						}
					}
				);
				rect[i][j].setOnMouseDragEntered(
					e -> {		
						//System.out.println("drag enter");
						int m=1, n=1;
						for (m=1; m<14; m++) {
							for (n=1; n<14; n++) {
								if (e.getSource()==rect[m][n]) {
									switch(fill) {
										case 0: 
											if(rect[m][n].getFill()!=Color.RED && rect[m][n].getFill()!=Color.GREEN)
												rect[m][n].setFill(Color.BLACK); 
											break;
										case 1: 
											if(rect[m][n].getFill()!=Color.RED && rect[m][n].getFill()!=Color.GREEN)
												rect[m][n].setFill(Color.rgb(51, 133, 255)); 
											break;
										case 2: rect[m][n].setFill(Color.RED); break;
										case 3: rect[m][n].setFill(Color.GREEN); break;
									}
									break;
								}
							}
						}
					}
				);
			}
		}
		
		// set the event of the button
		int map[][] = new int[15][];
		for (int i=0; i<15; i++)
			map[i] = new int[15];
		
		createButton.setOnMouseClicked(
			e -> {
				int startX=13, startY=13, goalX=1, goalY=1;
				for (int i=0; i<15; i++) {
					for (int j=0; j<15; j++) {
						map[i][j] = (rect[i][j].getFill()==Color.BLACK)? 1: 0;
						if (rect[i][j].getFill()==Color.RED) { startX = j; startY = i; }
						else if (rect[i][j].getFill()==Color.GREEN) { goalX = j; goalY = i; }
					}
				}
				System.out.println("======================================");
				for (int i=0; i<15; i++) {
					for (int j=0; j<15; j++) {
						System.out.print(map[i][j] + " ");
					}
					System.out.println();
				}
				System.out.println("======================================");
				
				if (checkSolution(map, startX, startY, goalX, goalY)) {
					String name = "user " + (game.getMazeListLength()-1);
					game.addNewMap(name, map, startX, startY, goalX, goalY);
					//game.changeCurrentMaze(game.getMazeListLength()-1);
					game.setPage(0);
				}
				else {
					System.out.println("The maze has no solution");
				}
			}
		);
		cancelButton.setOnMouseClicked(
			e -> {
				game.setPage(0);			
			}
		);
	}
	private void createMultiPlayPage() {

		VBox multiPlayRoot = new VBox();
		HBox hb = new HBox();
		multiPlayRoot.setSpacing(30);
		multiPlayRoot.setAlignment(Pos.CENTER);
		hb.setSpacing(100);
		hb.setAlignment(Pos.CENTER);

		Label msg = new Label("Welcome !");
		Button btHost = new Button("Host");
		Button btClient = new Button("Client");
		Button btBack = new Button("Back");
		btHost.setPrefSize(100, 30);
		btClient.setPrefSize(100, 30);
		btBack.setPrefSize(200, 30);
		hb.getChildren().addAll(btHost, btClient);
		multiPlayRoot.getChildren().addAll(msg, hb, btBack);

		class serverThread extends Thread {
			public void run() {
				GameServer gs = new GameServer();
        		gs.acceptConnection();
			}
		}
		btHost.setOnAction(e ->{
			serverThread server = new serverThread();
			server.start();
			game.connectToServer();
		});
		btClient.setOnAction(e ->{
			game.connectToServer();
		});
		btBack.setOnAction(e ->{
			game.setPage(0);
		});

		multiPlayscene = new Scene(
			multiPlayRoot,
			600, 400
		);
	}
	public void update(Game game, int option) {
		switch(option) {
			case Screen.INITIALIZE:
				loadMap(game.getMazeData());
				updatePlayer(game.getPlayer());
				break;
			case Screen.PLAYER:
				timeLabel.setFont(Font.font("OCR A Extended", playScene.getWidth()/20));
				if (game.getPage()==1) {
					if(game.connected == true) {
						updatePlayer(game.getPlayer());
						updateEnemy(game.getPlayer2());
					}else {
						updatePlayer(game.getPlayer());
					}
					
				}
					
				break;
			case Screen.MAZE:
				clearMap();
				if (game.getPlayMode()==0) loadMap(game.getMazeData());
				else if (game.getPlayMode()==1) load3DMap(game.getMazeData3D());
				updatePlayer(game.getPlayer());
				break;
		}
	}
	
	private void clearMap() { 
		root3D.getChildren().clear();	
		root3D.getChildren().addAll(light, hintMap);	
	}
	
	public void showHintMap(boolean show) {
		if (show) {
			hintMap.setVisible(true);
			int map[][][] = game.getMazeData3D().map;
			int floor = (int)(1200-game.getPlayer().getY())/400;
			if (floor>2||floor<0) floor = 0;
			for (int i=0; i<9; i++) {
				for (int j=0; j<9; j++) {
					// set color
					if (map[floor*2][i][j]==1)
						rectHintMap[i+1][j+1].setFill(Color.BLACK);
					else rectHintMap[i+1][j+1].setFill(Color.WHITE);	
					rectHintMap[i+1][j+1].setStroke(Color.GREY);
					
					// floor tunnel hint
					if (floor>0)
						if (map[floor*2-1][i][j]==0) rectHintMap[i+1][j+1].setStroke(Color.YELLOW);
					if (floor<2)
						if (map[floor*2+1][i][j]==0) rectHintMap[i+1][j+1].setStroke(Color.YELLOW);
				}
			}
			// player position
			int col = (int)game.getPlayer().getX()/200;
			int row = (2200-(int)game.getPlayer().getZ())/200;
			if (col>0 && col<10 && row>0 && row<10)
				rectHintMap[row][col].setFill(Color.RED);
			for (int i=0; i<11; i++)
				for (int j=0; j<11; j++)
					// set visible
					rectHintMap[i][j].setVisible(game.getPlayer().getHintVisible()[floor][i][j]);
		}
		else hintMap.setVisible(false);
	}
	
	private boolean checkSolution(int newMap[][], int startX, int startY, int goalX, int goalY) {
		int map[][] = new int[13][];
		for (int i=0; i<13; i++) map[i] = new int[13];
		for (int i=0; i<13; i++)
			for (int j=0; j<13; j++)
				map[i][j] = newMap[i+1][j+1];
		class Point {
			public int x, y;
			public Point(int x, int y) {this.x = x; this.y = y;}
		}
		
		Point pos, goal, next;
		goal = new Point(goalX-1, goalY-1);
		
		int intersection;
		
		Stack<Point> stack = new Stack<Point>();
		stack.push(new Point(startX-1, startY-1));
		
		while(stack.size()>0) {
			pos = stack.pop();
			//System.out.println(pos.y + ", " + pos.x);
			if (pos.x==goal.x && pos.y==goal.y) return true;
			
			if (pos.x>0) {	// check the left way
				if (map[pos.y][pos.x-1]==0) {
					stack.push(new Point(pos.x-1, pos.y));
					map[pos.y][pos.x-1] = 2;
				}
			}
			if (pos.x<12) {	// check the right way
				if (map[pos.y][pos.x+1]==0) {
					stack.push(new Point(pos.x+1, pos.y));
					map[pos.y][pos.x+1] = 2;
				}
			}
			if (pos.y>0) {	// check the up way
				if (map[pos.y-1][pos.x]==0) {
					stack.push(new Point(pos.x, pos.y-1));
					map[pos.y-1][pos.x] = 2;
				}
			}
			if (pos.y<12) {	// check the down way
				if (map[pos.y+1][pos.x]==0) {
					stack.push(new Point(pos.x, pos.y+1));
					map[pos.y+1][pos.x] = 2;
				}
			}
		}
		
		return false;
	}
	
	private void loadMap(MazeData maze) {
		startLight = new PointLight();
		startLight.setTranslateX(1.5*(120+(maze.startX-1)*160));
		startLight.setTranslateY(1.5*(410));
		startLight.setTranslateZ(120+(13-maze.startY)*160);
		startLight.setMaxRange(400);
		startLight.setConstantAttenuation(1);
		startLight.setLinearAttenuation(0.0002);
		startLight.setColor(Color.RED);
		
		goalLight = new PointLight();
		goalLight.setTranslateX(1.5*(120+(maze.goalX-1)*160));
		goalLight.setTranslateY(1.5*(410));
		goalLight.setTranslateZ(120+(13-maze.goalY)*160);
		goalLight.setMaxRange(400);
		goalLight.setConstantAttenuation(1);
		goalLight.setLinearAttenuation(0.0002);
		goalLight.setColor(Color.GREEN);
		
		root3D.getChildren().addAll(goalLight, startLight);
		setFloorAndBoundary();
		setWalls(maze.map);
		
		if(game.getPlayMode()==2||game.getPlayMode()==0) {
			if(game.item!=null)
				initializeItem();
		}
	}
	private void initializeItem() {
		itemBox = new Box[4];
		itemBox[0] = new Box(50, 50, 50);
		itemBox[0].setTranslateX(120+(game.item[0].x-1)*160);
		itemBox[0].setTranslateY(430);
		itemBox[0].setTranslateZ(120+(13-game.item[0].y)*160);
		
		// rotate
		itemBox[0].setRotate(45.0);
		itemBox[0].setRotationAxis(new Point3D(1, 1, 1));
		
		// continuous rotation
		Rotate rotate = new Rotate(10, new Point3D(1, 1, -1));
		itemBox[0].getTransforms().add(rotate);
		
		// material
		PhongMaterial question = new PhongMaterial();
		question.setDiffuseMap(new Image("question.jpg")); 
		itemBox[0].setMaterial(question);
		
		root3D.getChildren().add(itemBox[0]);
		
		Timeline timeline = new Timeline(new KeyFrame(Duration.millis(50), ev -> {
			rotate.setAngle(rotate.getAngle()+5);
		}));
		
		timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
		
		System.out.println("item created");
	}
	
	private void load3DMap(MazeData3D maze) {
		startLight = new PointLight();
		startLight.setTranslateX(1.5*1900);
		startLight.setTranslateY(1.5*1100);
		startLight.setTranslateZ(300);
		startLight.setMaxRange(400);
		startLight.setConstantAttenuation(1);
		startLight.setLinearAttenuation(0.0002);
		startLight.setColor(Color.RED);
		
		goalLight = new PointLight();
		goalLight.setTranslateX(1.5*300);
		goalLight.setTranslateY(1.5*300);
		goalLight.setTranslateZ(1900);
		goalLight.setMaxRange(400);
		goalLight.setConstantAttenuation(1);
		goalLight.setLinearAttenuation(0.0002);
		goalLight.setColor(Color.GREEN);
		
		root3D.getChildren().addAll(goalLight, startLight);
		setBoundary3D();
		setWalls3D(maze.map);
	}
	
	private void updatePlayer(Player player) {
		if(player.getperspective() == false) {
			root3D.getChildren().remove(playerModel);
			playerModel = new Box(30, 100, 30);
			playerModel.setMaterial(SKYBLUE);
			playerModel.translateXProperty().set(player.getX());
			playerModel.translateYProperty().set(player.getY());
			playerModel.translateZProperty().set(player.getZ());
			root3D.getChildren().addAll(playerModel);
			yRotate.setAngle(player.getAngle());
			xRotate.setAngle(player.getElevationAngle());
			pivot.setX(player.getPX());
			pivot.setY(player.getPY());
			pivot.setZ(player.getPZ());
		}else {
			root3D.getChildren().remove(playerModel);
			// set the camera position
			pivot.setX(player.getX());
			pivot.setY(player.getY()- 40);
			pivot.setZ(player.getZ());
			// set the camera angle	
			yRotate.setAngle(player.getAngle());
			xRotate.setAngle(player.getElevationAngle());
		}
		double ya = -player.getAngle()*Math.PI/180;
		double xa = player.getElevationAngle()*Math.PI/180;
		pivotMap.setX(pivot.getX() - 100*Math.sin(ya)*Math.cos(xa)
						- 27*Math.cos(ya)*Math.cos(xa)
						- 27*Math.sin(xa)*Math.cos(ya)
		);
		pivotMap.setY(pivot.getY() - 100*Math.sin(xa)
						+ 27*Math.sin(xa)
						- 27*Math.cos(xa)
		);
		pivotMap.setZ(pivot.getZ() + 100*Math.cos(ya)*Math.cos(xa)
						- 27*Math.sin(ya)*Math.cos(xa)
						- 27*Math.sin(xa)*Math.sin(ya)
		);
		
		// goalMap
		
		
		double col = (game.getPlayer().getX()-40)/160+1;
		double row = ((2160-game.getPlayer().getZ())-40)/160+1;
				
		map_player.setCenterX(col *6 *playScene.getHeight()/400.);
		map_player.setCenterY(row *6 *playScene.getHeight()/400.);
		
		col = (game.getPlayer2().getX()-40)/160+1;
		row = ((2160-game.getPlayer2().getZ())-40)/160+1;
				
		map_enemy.setCenterX(col *6 *playScene.getHeight()/400.);
		map_enemy.setCenterY(row *6 *playScene.getHeight()/400.);
	}
	
	private void updateEnemy(Player player) {
			root3D.getChildren().remove(enemyModel);
			enemyModel = new Box(30, 100, 30);
			enemyModel.setMaterial(RED);
			enemyModel.translateXProperty().set(player.getX());
			enemyModel.translateYProperty().set(player.getY());
			enemyModel.translateZProperty().set(player.getZ());
			root3D.getChildren().addAll(enemyModel);
	}
	private void setFloorAndBoundary() {
		// ceiling
		ceiling = new Box(2160, 20, 2160);
		ceiling.translateXProperty().set(1080);
		ceiling.translateYProperty().set(-10);
		ceiling.translateZProperty().set(1080);
		
		// floor
		floor = new Box(2160, 20, 2160);
		floor.translateXProperty().set(1080);
		floor.translateYProperty().set(510);
		floor.translateZProperty().set(1080);
		
		// boundary
		boundary = new Box[4];
		
		boundary[0] = new Box(40, 500, 2080);
		boundary[0].translateXProperty().set(2140);
		boundary[0].translateYProperty().set(250);
		boundary[0].translateZProperty().set(1080);
		
		boundary[1] = new Box(2080, 500, 40);
		boundary[1].translateXProperty().set(1080);
		boundary[1].translateYProperty().set(250);
		boundary[1].translateZProperty().set(2140);
		
		boundary[2] = new Box(40, 500, 2080);
		boundary[2].translateXProperty().set(20);
		boundary[2].translateYProperty().set(250);
		boundary[2].translateZProperty().set(1080);
		
		boundary[3] = new Box(2080, 500, 40);
		boundary[3].translateXProperty().set(1080);
		boundary[3].translateYProperty().set(250);
		boundary[3].translateZProperty().set(20);
		
		for (int i=0; i<boundary.length; i++) {
			if (i%2==0) boundary[i].setMaterial(BLUE2);
			else boundary[i].setMaterial(BLUE1);
		}
		
		// material
		PhongMaterial boundaryBrick = new PhongMaterial();
		boundaryBrick.setDiffuseMap(new Image("boundaryWall.jpg")); 
		
		PhongMaterial stoneFloor = new PhongMaterial();
		stoneFloor.setDiffuseMap(new Image("floor.jpg"));
		
		PhongMaterial ceilingTexture = new PhongMaterial();
		ceilingTexture.setDiffuseMap(new Image("ceilingTexture.jpg"));
		
		ceiling.setMaterial(ceilingTexture);
		floor.setMaterial(stoneFloor);
		for (int i=0; i<boundary.length; i++)
			boundary[i].setMaterial(boundaryBrick);
		
		// add to normalSubRoot node
		root3D.getChildren().addAll(ceiling, floor);
		for (int i=0; i<boundary.length; i++)
			root3D.getChildren().add(boundary[i]);
	}
	private void setWalls(int map[][]) {
		wallData = new Vector<WallData>();
		
		int wallType[][] = new int[13][];
		for (int i=0; i<13; i++) wallType[i] = new int[13];
		for (int i=0; i<13; i++)
			for (int j=0; j<13; j++)
				wallType[i][j] = 0;
		
		int i_map, j_map;
		WallData newWall;
		
		
		for (int i=0; i<13; i++) {
			for (int j=0; j<13; j++) {
				if(map[i+1][j+1]==1) {
					newWall = new WallData(120+j*160, 2040-i*160, 160, 160);
					wallData.addElement(newWall);
				}
			}
		}
		walls = new Vector<Box>();
		Box myWall;
		
		// material
		PhongMaterial whiteBrick = new PhongMaterial();
		whiteBrick.setDiffuseMap(new Image("whiteWall.jpg")); 
		PhongMaterial brickWall = new PhongMaterial();
		brickWall.setDiffuseMap(new Image("brickWall.jpg")); 
		
		for (int i=0; i<wallData.size(); i++) {
			myWall = new Box(wallData.get(i).xWidth, 140, wallData.get(i).zWidth);
			myWall.translateXProperty().set(wallData.get(i).x);
			myWall.translateYProperty().set(430);
			myWall.translateZProperty().set(wallData.get(i).z);
			walls.addElement(myWall);
			myWall.setMaterial(brickWall);
		}
		
		for (int i=0; i<walls.size(); i++) {
			root3D.getChildren().add(walls.get(i));
		}	
		
		
	}
	
	private void setBoundary3D() {
		boundary3D = new Box[6];
		
		boundary3D[0] = new Box(2200, 1400, 200);
		boundary3D[0].translateXProperty().set(1100);
		boundary3D[0].translateYProperty().set(700);
		boundary3D[0].translateZProperty().set(100);
		boundary3D[0].setMaterial(BLUE1);
		
		boundary3D[1] = new Box(200, 1400, 2200);
		boundary3D[1].translateXProperty().set(2100);
		boundary3D[1].translateYProperty().set(700);
		boundary3D[1].translateZProperty().set(1100);
		boundary3D[1].setMaterial(BLUE2);
		
		boundary3D[2] = new Box(2200, 1400, 200);
		boundary3D[2].translateXProperty().set(1100);
		boundary3D[2].translateYProperty().set(700);
		boundary3D[2].translateZProperty().set(2100);
		boundary3D[2].setMaterial(BLUE1);
		
		boundary3D[3] = new Box(200, 1400, 2200);
		boundary3D[3].translateXProperty().set(100);
		boundary3D[3].translateYProperty().set(700);
		boundary3D[3].translateZProperty().set(1100);
		boundary3D[3].setMaterial(BLUE2);
		
		boundary3D[4] = new Box(2200, 200, 2200);
		boundary3D[4].translateXProperty().set(1100);
		boundary3D[4].translateYProperty().set(100);
		boundary3D[4].translateZProperty().set(1100);
		boundary3D[4].setMaterial(SKYBLUE);
		
		boundary3D[5] = new Box(2200, 200, 2200);
		boundary3D[5].translateXProperty().set(1100);
		boundary3D[5].translateYProperty().set(1300);
		boundary3D[5].translateZProperty().set(1100);
		boundary3D[5].setMaterial(SKYBLUE);
		
		for (int i=0; i<boundary3D.length; i++)
			root3D.getChildren().add(boundary3D[i]);
	}
	private void setWalls3D(int map[][][]) {
		// set wallData3D
		wallData3D = new Vector<WallData3D>();
		
		WallData3D myWall;
		for (int i=0; i<5; i++) {			// y-direction, (floor)
			for (int j=0; j<9; j++) {		// z-direction
				for (int k=0; k<9; k++) {	// x-direction
					if (map[i][j][k]==1) {
						int x = (k+1)*200 + 100;
						int y = (5-i)*200 + 100;
						int z = (9-j)*200 + 100;
						myWall = new WallData3D(x, y, z, 200, 200, 200);
						wallData3D.addElement(myWall);
					}
				}
			}
		}
		
		// create Box
		walls = new Vector<Box>();
		Box wallBox;
		
		for (int i=0; i<wallData3D.size(); i++) {
			wallBox = new Box(wallData3D.get(i).xWidth, wallData3D.get(i).yWidth, wallData3D.get(i).zWidth);
			wallBox.translateXProperty().set(wallData3D.get(i).x);
			wallBox.translateYProperty().set(wallData3D.get(i).y);
			wallBox.translateZProperty().set(wallData3D.get(i).z);
			walls.addElement(wallBox);
		}
		
		for (int i=0; i<wallData3D.size(); i++) {
			root3D.getChildren().add(walls.get(i));
		}
			
	}
}