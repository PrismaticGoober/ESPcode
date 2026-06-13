package edu.cs4730.tictactoe;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    ImageButton [] btn = new ImageButton[9];
    Button playagain;
    String [] board = new String[9];

    TextView display;
    String turn;
    boolean winner = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return  WindowInsetsCompat.CONSUMED;
        });

        playagain = findViewById(R.id.playagain);
        playagain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setup();
            }
        });

        btn[0] = findViewById(R.id.btn_zero);
        btn[0].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                play(0);
            }
        });

        //SLIDE 15 uncomment these section.

        btn[1] = findViewById(R.id.btn_one);
        btn[1].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                play(1);
            }
        });
        btn[2] = findViewById(R.id.btn_two);
        btn[2].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                play(2);
            }
        });
        btn[3] = findViewById(R.id.btn_three);
        btn[3].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                play(3);
            }
        });
        btn[4] = findViewById(R.id.btn_four);
        btn[4].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                play(4);
            }
        });
        btn[5] = findViewById(R.id.btn_five);
        btn[5].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                play(5);
            }
        });
        btn[6] = findViewById(R.id.btn_six);
        btn[6].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                play(6);
            }
        });
        btn[7] = findViewById(R.id.btn_seven);
        btn[7].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                play(7);
            }
        });
        btn[8] = findViewById(R.id.btn_eight);
        btn[8].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                play(8);
            }
        });

       // end SLIDE 15 section

        display = findViewById(R.id.display);

        setup();
    }

    @SuppressLint("SetTextI18n")
    void setup() {

        for (int i=0; i<9; i++) {
            //uncomment this line when doing the reset button or after slide 15 uncomment above.

            btn[i].setImageResource(R.drawable.blank);
            board[i] = "";
        }
        turn = "X";
        display.setText("Player " + turn + "'s turn");
        winner = false;
    }


    @SuppressLint("SetTextI18n")
    void play(int spot) {

        //SLIDE 22 uncomment this code.
        // if (winner) return;
        // END SLIDE 22 section

        //SLIDE 18 uncomment these 2 lines

        if (!board[spot].isEmpty())
            return;

        //END SLIDE 18 section

        //SLIDE 16, uncomment the next  8 lines.

        board[spot] = turn;
        if (turn.compareTo("X") == 0) {
            btn[spot].setImageResource(R.drawable.x);
            turn = "O";
        } else {
            btn[spot].setImageResource(R.drawable.o);
            turn = "X";
        }

        //END SLIDE 16 section

        display.setText("Player " + turn + "'s turn");


        //slide 20 section uncomment.  goes a long ways.


        //top row
        if (!board[0].isEmpty() &&  //not empty,
            board[0].compareTo(board[1]) == 0 &&
            board[1].compareTo(board[2]) == 0) {
            winner = true;
            if (board[0].compareTo("X") == 0) {
                btn[0].setImageResource(R.drawable.xwin);
                btn[1].setImageResource(R.drawable.xwin);
                btn[2].setImageResource(R.drawable.xwin);
                display.setText("X wins");
            } else {
                btn[0].setImageResource(R.drawable.owin);
                btn[1].setImageResource(R.drawable.owin);
                btn[2].setImageResource(R.drawable.owin);
                display.setText("O wins");
            }
            //middle row
        } else if (!board[3].isEmpty() &&  //not empty,
            board[3].compareTo(board[4]) == 0 &&
            board[4].compareTo(board[5]) == 0) {
            winner = true;
            if (board[3].compareTo("X") == 0) {
                btn[3].setImageResource(R.drawable.xwin);
                btn[4].setImageResource(R.drawable.xwin);
                btn[5].setImageResource(R.drawable.xwin);
                display.setText("X wins");

            } else {
                btn[3].setImageResource(R.drawable.owin);
                btn[4].setImageResource(R.drawable.owin);
                btn[5].setImageResource(R.drawable.owin);
                display.setText("O wins");
            }
            //bottom row.
        } else if (!board[6].isEmpty() &&  //not empty,
            board[6].compareTo(board[7]) == 0 &&
            board[7].compareTo(board[8]) == 0) {
            winner = true;
            if (board[6].compareTo("X") == 0) {
                btn[6].setImageResource(R.drawable.xwin);
                btn[7].setImageResource(R.drawable.xwin);
                btn[8].setImageResource(R.drawable.xwin);
                display.setText("X wins");

            } else {
                btn[6].setImageResource(R.drawable.owin);
                btn[7].setImageResource(R.drawable.owin);
                btn[8].setImageResource(R.drawable.owin);
                display.setText("O wins");
            }
            //first column
        } else if (!board[0].isEmpty() &&  //not empty,
            board[0].compareTo(board[3]) == 0 &&
            board[3].compareTo(board[6]) == 0) {
            winner = true;
            if (board[0].compareTo("X") == 0) {
                btn[0].setImageResource(R.drawable.xwin);
                btn[3].setImageResource(R.drawable.xwin);
                btn[6].setImageResource(R.drawable.xwin);
                display.setText("X wins");

            } else {
                btn[0].setImageResource(R.drawable.owin);
                btn[3].setImageResource(R.drawable.owin);
                btn[6].setImageResource(R.drawable.owin);
                display.setText("O wins");
            }
            //middle column
        } else if (!board[1].isEmpty() &&  //not empty,
            board[1].compareTo(board[4]) == 0 &&
            board[4].compareTo(board[7]) == 0) {
            winner = true;
            if (board[1].compareTo("X") == 0) {
                btn[1].setImageResource(R.drawable.xwin);
                btn[4].setImageResource(R.drawable.xwin);
                btn[7].setImageResource(R.drawable.xwin);
                display.setText("X wins");

            } else {
                btn[1].setImageResource(R.drawable.owin);
                btn[4].setImageResource(R.drawable.owin);
                btn[7].setImageResource(R.drawable.owin);
                display.setText("O wins");
            }
            //last column.
        } else if (!board[2].isEmpty() &&  //not empty,
            board[2].compareTo(board[5]) == 0 &&
            board[5].compareTo(board[8]) == 0) {
            winner = true;
            if (board[2].compareTo("X") == 0) {
                btn[2].setImageResource(R.drawable.xwin);
                btn[5].setImageResource(R.drawable.xwin);
                btn[8].setImageResource(R.drawable.xwin);
                display.setText("X wins");

            } else {
                btn[2].setImageResource(R.drawable.owin);
                btn[5].setImageResource(R.drawable.owin);
                btn[8].setImageResource(R.drawable.owin);
                display.setText("O wins");
            }
            //first angle
        } else if (!board[0].isEmpty() &&  //not empty,
            board[0].compareTo(board[4]) == 0 &&
            board[4].compareTo(board[8]) == 0) {
            winner = true;
            if (board[0].compareTo("X") == 0) {
                btn[0].setImageResource(R.drawable.xwin);
                btn[4].setImageResource(R.drawable.xwin);
                btn[8].setImageResource(R.drawable.xwin);
                display.setText("X wins");

            } else {
                btn[0].setImageResource(R.drawable.owin);
                btn[4].setImageResource(R.drawable.owin);
                btn[8].setImageResource(R.drawable.owin);
                display.setText("O wins");
            }
        } else if (!board[2].isEmpty() &&  //not empty,
            board[2].compareTo(board[4]) == 0 &&
            board[4].compareTo(board[6]) == 0) {
            winner = true;
            if (board[2].compareTo("X") == 0) {
                btn[2].setImageResource(R.drawable.xwin);
                btn[4].setImageResource(R.drawable.xwin);
                btn[6].setImageResource(R.drawable.xwin);
                display.setText("X wins");

            } else {
                btn[2].setImageResource(R.drawable.owin);
                btn[4].setImageResource(R.drawable.owin);
                btn[6].setImageResource(R.drawable.owin);
                display.setText("O wins");
            }
        }

        // END SLIDE 20 section

        // SlIDE 21 uncomment.

        //TIE code
        if (!winner) {
            if (!board[0].isEmpty() && !board[1].isEmpty() && !board[2].isEmpty() &&
                !board[3].isEmpty() && !board[4].isEmpty() && !board[5].isEmpty() &&
                !board[6].isEmpty() && !board[7].isEmpty() && !board[8].isEmpty()) {
                winner = true;
                display.setText("Game tied");
            }
        }

        //END SLIDE 21 section
    }

}