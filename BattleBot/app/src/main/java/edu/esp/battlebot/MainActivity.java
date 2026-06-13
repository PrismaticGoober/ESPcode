package edu.esp.battlebot;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Vector;

public class MainActivity extends AppCompatActivity {

    String name;
    String host;
    int port, shotvalue, armorvalue, scanvalue;
    boolean connected = false, running = false;

    network mynetwork = null;
    int myPID = 0, myX = 0, myY = 0, myShot = 0, myMove = 0, ScanDist = 100;


    Button move_up, shot_up;
    Button move_down, shot_down;
    Button move_left, shot_left;
    Button move_right, shot_right;
    Button move_UL, shot_UL;
    Button move_UR, shot_UR;
    Button move_DL, shot_DL;
    Button move_DR, shot_DR;

    TextView logger;
    ConstraintLayout bg;
    //object used for waiting
    private static final Object lock = new Object();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bg), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return  WindowInsetsCompat.CONSUMED;
        });
        mynetwork = new network();   //ready the network class.
        logger = findViewById(R.id.logger);
        bg = findViewById(R.id.bg);

        move_up = findViewById(R.id.btn_moveup);
        move_up.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("move 0 -1");
            }
        });
        move_down = findViewById(R.id.btn_movedown);
        move_down.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("move 0 1");
            }
        });
         move_left = findViewById(R.id.btn_moveleft);
         move_left.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View v) {
                 mynetwork.setcmd("move -1 0");
             }
         });
        move_right = findViewById(R.id.btn_moveright);
        move_right.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("move 1 0");
            }
        });

        //Insert Move buttons here!

        shot_up = findViewById(R.id.btn_shotup);
        shot_up.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("fire 0");
            }
        });
        shot_down = findViewById(R.id.btn_shotdown);
        shot_down.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("fire 180");
            }
        });
        shot_left = findViewById(R.id.btn_shotleft);
        shot_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("fire 270");
            }
        });
        shot_right = findViewById(R.id.btn_shotright);
        shot_right.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("fire 90");
            }
        });
        shot_UR = findViewById(R.id.btn_shotUR);
        shot_UR.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("fire 45");
            }
        });
        shot_DR = findViewById(R.id.btn_shotDR);
        shot_DR.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("fire 135");
            }
        });
        shot_DL = findViewById(R.id.btn_shotDL);
        shot_DL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("fire 225");
            }
        });
        shot_UL = findViewById(R.id.btn_shotUL);
        shot_UL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mynetwork.setcmd("fire 315");
            }
        });
        //Add shot buttons here!


        
        mynetwork.setcmd("noop");
    }


    /**
     * We are going to add data
     * setup a dialog fragment to ask the user for the new item data
     */
    public void showInputDialog() {
        LayoutInflater inflater = LayoutInflater.from(this);
        final View textenter = inflater.inflate(R.layout.layout_dialog, null);
        final EditText et_name = textenter.findViewById(R.id.et_name);
        final EditText et_host = textenter.findViewById(R.id.et_host);
        final EditText et_port = textenter.findViewById(R.id.et_port);
        final EditText et_shot = textenter.findViewById(R.id.et_shot);
        final EditText et_armor = textenter.findViewById(R.id.et_armour);
        final EditText et_scan = textenter.findViewById(R.id.et_scan);
        final AlertDialog.Builder builder = new AlertDialog.Builder(new ContextThemeWrapper(this, R.style.AppTheme_Dialog));
        builder.setView(textenter).setTitle("setup connection");
        builder.setPositiveButton("Connect", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int id) {
                    host = et_host.getText().toString();
                    port = Integer.parseInt(et_port.getText().toString());
                    String botline = et_name.getText().toString() + " " + et_armor.getText().toString() + " " + et_shot.getText().toString() + " "
                        + et_scan.getText().toString() + " ";
                    mynetwork.set(host, port, botline);
                    new Thread(mynetwork).start();

                }
            })
            .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int id) {
                    dialog.cancel();

                }
            });
        AlertDialog dialog = builder.create();
        dialog.show();
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        if (item.getItemId() == R.id.connect) {
            if (!connected) {
                Log.d("connect", "In connect.");
                showInputDialog();
            }
            Log.d("connect", "Done?");
            return true;
        } else if (item.getItemId() == R.id.disconnect) {
            if (connected)
                mynetwork.done();
            return true;
        } else if (item.getItemId() == R.id.exit) {
            if (connected)
                mynetwork.done();
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private final Handler handler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(@NonNull Message msg) {
            String str = msg.getData().getString("msg");
            if (str == null) {
                return true;
            }
            //logger.append(str + "\n");
            if (str.startsWith("COLOR")) {
                String[] col = str.split("[ ]+");
                int r = Integer.parseInt(col[1]);
                int g = Integer.parseInt(col[2]);
                int b = Integer.parseInt(col[3]);
                bg.setBackgroundColor(Color.rgb(r, g, b));
            }
            logger.setText(str);
            return true;
        }

    });

    public void mkmsg(String str) {
        //handler junk, because thread can't update screen!
        Message msg = new Message();
        Bundle b = new Bundle();
        b.putString("msg", str);
        msg.setData(b);
        handler.sendMessage(msg);

    }

    public class network implements Runnable {
        Socket socket = null;
        PrintWriter out = null;
        BufferedReader in = null;
        String host, botline;
        int port;
        //public boolean send = false;
        String cmd = "";


        network() {
            host = "k2win.cs.uwyo.edu";
            port = 3012;
        }

        public void set(String h, int p, String b) {
            host = h;
            port = p;
            botline = b;
        }

        public void done() {
            running = false;
            try {
                in.close();
                out.close();
                socket.close();
            } catch (IOException e) {
                //don't care.
                System.out.println("yea. died while closing!");
            }
            in = null;
            out = null;
            socket = null;
            connected = false;

        }

        boolean setcmd(String ncmd) {
            synchronized (cmd) {
                cmd = ncmd;
            }
            // System.out.println("ncmd is "+ncmd +"cmd is "+ cmd);
            synchronized (lock) {
                lock.notify();
            }
            return true;
        }

        public boolean connect() {
            //int p = Integer.parseInt(port.getText().toString());
            //String h = hostname.getText().toString();
            InetAddress serverAddr;
            try {
                serverAddr = InetAddress.getByName(host);
            } catch (UnknownHostException e) {
                mkmsg("Err: Unknown host");
                return false;
            }
            try {
                socket = new Socket(serverAddr, port);
            } catch (IOException e) {
                mkmsg("Err: Unable to make connection");
                socket = null;
                return false;
            }
            try {
                out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            } catch (IOException e) {
                mkmsg("Err: Made connection, but streams failed");
                in = null;
                out = null;
                return false;
            }
            connected = true;
            mkmsg("connected? " + host);
            return true;
        }

        @Override
        public void run() {
            if (!connect()) {
                // connect();
                mkmsg("Failed ot connect");
                return;
            }
            running = true;

            String line;
            mkmsg("passed " + host);
            //get init data and bot setup.
            line = readln();  //setup line
            //tokenize and get PID!
            System.out.println("line");
            String[] str = token(line);
            myPID = Integer.parseInt(str[1]);
            System.out.println("line");
            mkmsg("SETUP " + line);
            //send=true;
            writeln(botline);  //my bot
            System.out.println("Wrote line, now waiting.");
            line = readln();  //init line about bot.
            System.out.println("SCANDIST :" + line);
            mkmsg("SCANDIST " + line);
            mkmsg(line);
            String col[] = line.split("[ ]+");
            mkmsg("COLOR " + col[7] + " " + col[8] + " " + col[9]);
            run2();

        }

        public String[] readandToken() {
            String[] Failed = {"Failed"};
            String line = readln();
            if (line == null) {
                line = "FAILED";
            }
            mkmsg(line);
            //System.out.println(line);
            if (line.compareTo("FAILED") == 0) {
                return Failed;
            } else {
                //return  token(line);
                return line.split("[ ]+");
            }
        }

        public void run2() {
            String[] str;
            int tmpvar;
            String temp;
            Vector<String> scaninfo = new Vector<>();
            Vector<String> ai = new Vector<String>();

            while (running && connected) {
                //Read in the status line, plus info lines.
                /// System.out.println("Info or status line: ");
                str = readandToken();
                // System.out.println("str[0] is "+str[0]);
                while (str[0].equals("Info")) {
                    if (str[1].equals("Dead") || str[1].equals("GameOver")) {
                        running = false;

                        //disconnect and connected = false
                        done();
                        break;
                    } else if (str[1].equals("Alive")) {
                        //abots = Integer.parseInt(str[2]);
                    }
                    //  System.out.println("2 Info or status line: ");
                    str = readandToken();
                }
                // System.out.println("Now waiting on a cmd");
                if (running) {
                    //get status line
                    //          x = Integer.parseInt(str[1]);  //curent x pos
                    //          y = Integer.parseInt(str[2]);  //curent y pos
                    //          mr = Integer.parseInt(str[3]); //movement rate
                    //          sl = Integer.parseInt(str[4]); //shot left to fire
                    //          hp = Integer.parseInt(str[5]); //hit points
                    //send status message for drawing purposes
                    mkmsg("STATUS " + str[1] + " " + str[2] + " " + str[3] + " " + str[4] + " " + str[5]);

                    //normal accept the cmd, otherwise just ignore the noop.
                    //now is there a command in cmd variable
                    //using lock?, other release it?

                    //System.out.println("Free, cmd="+cmd);
                    //now there is send it.
                    synchronized (cmd) {
                        temp = cmd;
                        cmd = "noop";// right now this is what I want to do, but later nope.
                    }
                    //error checking
                    if (temp.startsWith("move") && myMove < 0)
                        temp = "noop";
                    if (temp.startsWith("shot") && myShot < 0)
                        temp = "noop";
                    //clear cmd, use temp?, should I sync the cmd?
                    if (temp.compareTo("") == 0) {  // there is no cmd to process, wait for one
                        temp = "noop";
                    }

                    writeln(temp);

                    //if scan, receive that info
                    if (temp.equals("scan")) { //deal with scan information coming back
                        scaninfo.clear();
                        temp = readln();
                        //System.out.println("Scan: "+temp);
                        while (temp != null && !temp.equals("scan done")) {
                            scaninfo.add(temp);
                            //read in scan info and deal it
                            temp = readln();
                            //System.out.println("Scan: "+temp);
                        }
                        mkmsg("SCAN");
                    }
                }
            }

        }

        public void writeln(String str) {
            out.println(str);
            out.flush();
        }

        public String readln() {
            String str;
            if (in != null && running) {
                try {
                    str = in.readLine();
                } catch (IOException e) {
                    mkmsg("Err: Read failed");
                    str = "FAILED";
                    connected = false;
                    running = false;
                }
            } else {
                str = "FAILED";
                connected = false;
                running = false;
            }
            return str;
        }
    }

    public String[] token(String text) {

        return text.split("[ ]+");

    }

}