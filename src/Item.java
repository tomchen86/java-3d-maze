public class Item {
	public enum Type { MAP, TRANS, SMALLVISION, HEALTH }
	public int x, y;
	public Type type;
	public boolean show;
	public Item(int x, int y, int choice) {
		this.x = x;
		this.y = y;
		switch(choice) {
			case 0: 			type = Type.MAP;	break;
			case 1:				type = Type.TRANS;	break;
			case 2:				type = Type.SMALLVISION;	break;
			case 3:	default:	type = Type.HEALTH;	break;
		}
		this.show = true;
	}
	
}