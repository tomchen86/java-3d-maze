public class MazeData {
	public static int MAP1[][] =
		//   0  1  2  3  4  5  6  7  8  9 10 11 12 13 14
		{	{1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
			{1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1},
			{1, 0, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 0, 1},
			{1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1},
			{1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 1, 0, 1, 0, 1},
			
			{1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
			{1, 0, 1, 0, 1, 0, 1, 1, 1, 0, 1, 0, 1, 0, 1},
			{1, 0, 1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1},
			{1, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1, 0, 1},
			{1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1},
			
			{1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 1, 0, 1, 0, 1},
			{1, 0, 0, 0, 1, 0, 1, 0, 1, 0, 0, 0, 0, 0, 1},
			{1, 0, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1},
			{1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1},
			{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}	};
	public static int MAP2[][] = 
		//   0  1  2  3  4  5  6  7  8  9 10 11 12 13 14
		{	{1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
			{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1},
			{1, 1, 1, 1, 0, 1, 0, 1, 0, 1, 1, 0, 1, 0, 1},
			{1, 0, 0, 0, 0, 1, 0, 1, 0, 0, 0, 1, 1, 0, 1},
			{1, 0, 1, 1, 1, 1, 0, 1, 0, 1, 0, 0, 0, 0, 1},
			{1, 0, 1, 0, 0, 1, 0, 0, 1, 0, 1, 1, 1, 0, 1},
			{1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 1},
			{1, 0, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 1},
			{1, 0, 1, 0, 1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 1},
			{1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 1, 1, 0, 1},
			{1, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1, 0, 0, 0, 1},
			{1, 1, 1, 1, 1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 1},
			{1, 0, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 1},
			{1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
			{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}	};
	public int map[][];
	public String name;
	public int startX, startY, goalX, goalY;
	public WallData walls[];
	public MazeData() {
		name = "noname";
		map = MAP1;
	}
	public MazeData(String name, int map[][]) {
		this.name = name;
		this.map = new int[map.length][];
		for (int i=0; i<map.length; i++)
			this.map[i] = new int[map[i].length];
		for (int i=0; i<map.length; i++) {
			for (int j=0; j<map[i].length; j++)
				this.map[i][j] = map[i][j];
		}
		this.startX = 13;
		this.startY = 13;
		this.goalX = 1;
		this.goalY = 1;
		//System.out.println("my map content:");
		//printMap(this.map);
	}
	public MazeData(String name, int map[][], int startX, int startY, int goalX, int goalY) {
		this.name = name;
		this.map = new int[map.length][];
		for (int i=0; i<map.length; i++)
			this.map[i] = new int[map[i].length];
		for (int i=0; i<map.length; i++) {
			for (int j=0; j<map[i].length; j++)
				this.map[i][j] = map[i][j];
		}
		this.startX = startX;
		this.startY = startY;
		this.goalX = goalX;
		this.goalY = goalY;
	}
	private void printMap(int map[][]) {
		for (int a[]: map) {
			for (int b: a) {
				System.out.print(b + " ");
			}
			System.out.println();
		}
	}
}