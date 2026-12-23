public class Player {

	private boolean perspectivePlayMode;
    private double jump;
	private double x, y, z, angle, elevation_angle; //clockwise
    private double px, py, pz;
    private double speed, sensitivity;
    private double xDifferent, zDifferent, rotate, elevate;
    private double cos, sin;
	private boolean hintMapVisible[][][]; 
    public Player() {
        speed = 25; sensitivity = 0.05;
        xDifferent = 0; zDifferent = 0; rotate = 0; elevate = 0;
        perspectivePlayMode = true;
        jump = 0;
    }
	
	public void initializePos(int playMode, int startX, int startY) {
		switch(playMode) {
			case 0:			// playMode: Normal
				x = 120+(startX-1)*160;
				y = 400;
				z = 120+(13-startY)*160;
				angle = 0;
				elevation_angle = 0;
				break;
			case 1:			// playMode: 3DMaze
				x = 1900; y = 1110; z = 300;
				// hint map
				hintMapVisible = new boolean[3][][];
				for (int i=0; i<3; i++) 
					hintMapVisible[i] = new boolean[11][];
				for (int i=0; i<3; i++)
					for (int j=0; j<11; j++)
						hintMapVisible[i][j] = new boolean[11];
				for (int i=0; i<3; i++)
					for (int j=0; j<11; j++)
						for (int k=0; k<11; k++)
							hintMapVisible[i][j][k] = false;				
				break;
		}
	}

    public void change(boolean[] command, double[] turn, int playMode) {        
        
        xDifferent = 0; zDifferent = 0; rotate = 0; elevate = 0;
        
        if(command[0]) zDifferent ++;
        if(command[1]) zDifferent --;
        if(command[2]) xDifferent --;
        if(command[3]) xDifferent ++;
        if(command[4]) rotate -= 0.4;
        if(command[5]) rotate += 0.4;
        if(command[6]) {
            perspectivePlayMode = !perspectivePlayMode;
            command[6] = false;
        }
        if(turn[0] != 0) rotate += 0.9 * turn[0] * sensitivity;
        if(turn[1] != 0) elevate += 1.6 * turn[1] * sensitivity;
        angle_adjust(angle, rotate);
        elevation_angle_adjust(elevation_angle, elevate);
        cos = Math.cos(angle*Math.PI/180);
        sin = Math.sin(angle*Math.PI/180);
        x += (sin * zDifferent + cos * xDifferent) * speed;
        z += (cos * zDifferent - sin * xDifferent) * speed;
        if(playMode == 1)  {
            changeHintMapVisible(); // hint map
            //y -= zDifferent *  Math.sin(elevation_angle*Math.PI/180)*10;
			if (elevation_angle>30||elevation_angle<-30) y -= zDifferent *  Math.sin(elevation_angle*Math.PI/180)*10;
            if(command[7]) {
                y -= speed;
            }
            if(command[9]) y += speed;
            
        }else if(playMode == 0) {
            if(command[7] && this.y == 450) {
                jump = 60;
            }
            if(jump > 0) {
                double t = (jump - 1) * 0.01;
                this.y = 450 - (3 * t - 5 * t * t) * 70;
                jump-= speed / 5;
                if(jump <= 0) {
                    jump = 0;
                    this.y = 450;
                }
            }
            if(this.y != 450 && jump == 0) {
                y += 2;
            }
        }
        if(perspectivePlayMode == false) {
            this.px = x - 200*(Math.cos((-angle + 90)*Math.PI/180 ))*(Math.cos((-elevation_angle)*Math.PI/180));
            this.py = y - 150*(Math.sin((-elevation_angle)*Math.PI/180)) - 40;
            this.pz = z - 200*(Math.sin((-angle + 90)*Math.PI/180))*(Math.cos((-elevation_angle)*Math.PI/180));
        }
    }

    public void angle_adjust(double angle, double rotate) {
        angle += rotate;
        if( angle < 0 ) { angle = 360 + angle; }
        if( angle > 360 ) { angle -= 360; }
        this.angle =  angle;
    }
	private void changeHintMapVisible() {
		int floor, col, row;
		floor = (1200-(int)y)/400;
		col = (int)x/200;
		row = (2200-(int)z)/200;
		
		if (floor>=0 && floor<3
			&& col>0 && col<10 && row>0 && row<10) {
			for (int i=row-1; i<=row+1; i++)
				for (int j=col-1; j<=col+1; j++)
					hintMapVisible[floor][i][j] = true;
		}
	}
	
    public void elevation_angle_adjust(double elevation_angle, double rotate) {
        elevation_angle += rotate;
        if( elevation_angle < - 90 ) { elevation_angle = - 90; }
        if( elevation_angle > 90 ) { elevation_angle = 90; }
        this.elevation_angle = elevation_angle;
    }

    public void stop(int last, double setPosition) {
        switch(last) {
            case 0:
                x = setPosition;
                break;
            case 1:
                y = setPosition;
                break;
            case 2:
                z = setPosition;
                break;
        }
    }
    public void stopCamera(int last, double setPosition) {
        switch(last) {
            case 0:
                pz = z + Math.abs(setPosition - x) / Math.abs(px - x) * (pz - z);
                px = x + Math.abs(setPosition - x) / Math.abs(px - x) * (px - x);
                break;
            case 1:
                py = setPosition;
                break;
            case 2:
                // pz = Math.abs(setPosition - z) / Math.abs(pz - z) * pz;
                // px = Math.abs(setPosition - z) / Math.abs(px - z) * px;
                // break;
        }
    }
    public double getX() { return x; }
	public double getY() { return y; }
	public double getZ() { return z; }
    public void setX(double x) {this.x = x;}
    public void setY(double y) {this.y = y;}
    public void setZ(double z) {this.z = z;}
    public double getPX() { return px; }
	public double getPY() { return py; }
	public double getPZ() { return pz; }
    public double getAngle() { return angle; }
    public double getElevationAngle() { return elevation_angle; }
    public boolean getperspective() { return perspectivePlayMode;}
	public boolean[][][] getHintVisible() { return hintMapVisible; }
}