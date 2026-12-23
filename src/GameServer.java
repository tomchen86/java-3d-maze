import java.io.*;
import java.net.*;

public class GameServer {
    private ServerSocket ss;
    private int numPlayer;
    private int maxPlayer;
    private Socket s1;
    private Socket s2;
    private ReadFromClient s1read;
    private ReadFromClient s2read;
    private WriteToClient s1write;
    private WriteToClient s2write;

    private int[][] maze;
    private double x1, y1, z1;
    private double x2, y2, z2;

    public GameServer() {
        System.out.println("===== GAME SERVER =====");
        numPlayer = 0;
        maxPlayer = 2;
        x1 = 120; y1 = 400; z1 = 120;
        x2 = 120; y2 = 400; z2 = 120;
        maze = new int[15][15];
        try {
            ss = new ServerSocket(54321);
        } catch (IOException e) {
            System.out.println("IOException from GameServer constructor");
        }
    }

    public void acceptConnection() {
        try {
            System.out.println("Waiting for connections...");
            while(numPlayer < maxPlayer) {
                Socket s =  ss.accept();
                DataInputStream input = new DataInputStream(s.getInputStream());
                DataOutputStream output = new DataOutputStream(s.getOutputStream());
                numPlayer++;
                output.writeInt(numPlayer);
                System.out.println("Player #" + numPlayer + "has connected"); 
                ReadFromClient rfc = new ReadFromClient( numPlayer, input);
                WriteToClient wtc = new WriteToClient(numPlayer, output);
                if(numPlayer == 1) {
                    s1 = s;
                    s1read = rfc;
                    s1write = wtc;
                    for(int i = 0; i < 15; i++ ) {
                        for(int j =0; j < 15; j++) {
                            maze[i][j] = input.readInt();
                        }
                    }
                }else {
                    s2 = s;
                    s2read = rfc;
                    s2write = wtc;
                    for(int i = 0; i < 15; i++ ) {
                        for(int j =0; j < 15; j++) {
                            output.writeInt(maze[i][j]);
                        }
                    }
                    s1write.sendStartMsg();
                    s2write.sendStartMsg(); 
                    Thread readThread1 = new Thread(s1read);
                    Thread readThread2 = new Thread(s2read);
                    readThread1.start();
                    readThread2.start();
                    Thread writeThread1 = new Thread(s1write);
                    Thread writeThread2 = new Thread(s2write);
                    writeThread1.start();
                    writeThread2.start();
                }
            }
            System.out.println("no longer accepting connections");
        } catch (IOException e) {
            System.out.println("IOException from acceoptConnection()");
        }
        
    }
    private class ReadFromClient implements Runnable {
        private int playerID;
        private DataInputStream input;

        public ReadFromClient(int id,DataInputStream in) {
            playerID = id;
            input = in;
            System.out.println("RFC" + playerID + "runnable created");
        }
        public void run() {
            try {
				while(true) {
                    if(playerID == 1) {
                        x1 = input.readDouble();
                        y1 = input.readDouble();
                        z1 = input.readDouble();
                        
                    }else {
                        x2 = input.readDouble();
                        y2 = input.readDouble();
                        z2 = input.readDouble();
                    }
				}
			} catch (IOException e) {
				System.out.println("IOException form RFC run()");
			}
        }
    }
    private class WriteToClient implements Runnable {
        private int playerID;
        private DataOutputStream output;

        public WriteToClient(int id,DataOutputStream out) {
            playerID = id;
            output = out;
            System.out.println("WTC" + playerID + "runnable created");
        }
        public void run() {
            try {
				while(true) {
                    if(playerID == 1) {
                        output.writeDouble(x2);
					    output.writeDouble(y2);
					    output.writeDouble(z2);
					    output.flush();
                    }else {
                        output.writeDouble(x1);
					    output.writeDouble(y1);
					    output.writeDouble(z1);
					    output.flush();
                    }
					try {
						Thread.sleep(15);
					} catch (InterruptedException e) {
						System.out.println("InterruptedException from WTC run()");
					}
				}    
			} catch (IOException e) {
				System.out.println("IOException form WTC run()");
			}
        }

        public void sendStartMsg() {
            try {
                output.writeUTF("Player #2 has joined!"); 
            } catch (IOException e) {
                System.out.print("IOException from sendStartMsg");
            }
        }
    }
    // public static void main(String[] args) {
    //     GameServer gs = new GameServer();
    //     gs.acceoptConnection();
    // }
}
