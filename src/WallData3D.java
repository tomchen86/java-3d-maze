public class WallData3D extends WallData {
	public int y, yWidth;
	public WallData3D(int x, int y, int z, int xWidth, int yWidth, int zWidth) {
		super(x, z, xWidth, zWidth);
		this.y = y;
		this.yWidth = yWidth;
	}
}