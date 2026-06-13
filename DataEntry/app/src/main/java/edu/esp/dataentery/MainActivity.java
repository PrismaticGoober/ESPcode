package edu.esp.dataentery;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    RecyclerView mRecyclerView;
    myAdapter mAdapter;
    String TAG = "MainActivity";
    AppDatabase ad;
    List<Movie> Movies = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return  WindowInsetsCompat.CONSUMED;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        //setup the floating Action button to let the user add an entry.
        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Adding data now", Snackbar.LENGTH_LONG)
                    .setAction("Action", null).show();
                showInputDialog();
            }
        });

        //get the database and a view model.
        ad = AppDatabase.getInstance(this);

        mRecyclerView = findViewById(R.id.listtrans);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mAdapter = new myAdapter(Movies, R.layout.movierow, this);
        //add the call back, so we update a data entry
        mAdapter.setOnItemClickListener(new myAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(long id) {
                updateEntry(id);
            }
        });

        //add the adapter to the recyclerview
        mRecyclerView.setAdapter(mAdapter);

        updateMovies();


        //setup left/right swipes on the cardviews
        //////////////PART 6  uncomment below

        ItemTouchHelper.SimpleCallback simpleItemTouchCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                //called when it has been animated off the screen.  So item is no longer showing.
                //use ItemtouchHelper.X to find the correct one.
                if (direction == ItemTouchHelper.RIGHT) {
                    Log.d(TAG, "deleting data");
                    long id = (long) viewHolder.itemView.getTag();
                    Thread myThread = new Thread() {
                        public void run() {
                            ad.MovieDao().deleteById(id);
                            updateMovies();
                        }
                    };
                    myThread.start();
                }
            }
        };
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleItemTouchCallback);
        itemTouchHelper.attachToRecyclerView(mRecyclerView);

        //////////////  END PART 6
    }

    void updateMovies() {
        //get all the Movies and then update the recyclerview adapter.
        ///// PART 3   uncomment below

        Thread myThread = new Thread() {
            public void run() {
                Log.d(TAG, "updating  display");
                Movies = ad.MovieDao().selectAll();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mAdapter.updateData(Movies);
                    }
                });
            }
        };
        myThread.start();

        //// END PART 3
    }

    void updateEntry(long id) {
        Log.d(TAG, "entry is " + id);
        Thread myThread = new Thread() {
            public void run() {
                List<Movie> Movie = ad.MovieDao().selectById(id);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showUpdateDialog(Movie.get(0));
                    }
                });

            }
        };
        myThread.start();
    }


    /**
     * We are going to add data
     * setup a dialog fragment to ask the user for the new item data
     */
    public void showInputDialog() {
        ////// PART 4  uncomment code below

        LayoutInflater inflater = LayoutInflater.from(this);
        final View textenter = inflater.inflate(R.layout.layout_dialog, null);
        final EditText et_name = textenter.findViewById(R.id.et_title);
        final EditText et_desc =  textenter.findViewById(R.id.et_desc);
        final EditText et_Movie =  textenter.findViewById(R.id.et_score);
        final AlertDialog.Builder builder = new AlertDialog.Builder(new ContextThemeWrapper(this, R.style.AppTheme_Dialog));
        builder.setView(textenter).setTitle("Add new Data");
        builder.setPositiveButton("Add", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int id) {
                    Movie Movie = new Movie(et_name.getText().toString(), et_desc.getText().toString() , Integer.parseInt(et_Movie.getText().toString()));
                    Thread myThread = new Thread() {
                        public void run() {
                            Log.d(TAG, "Inserting data");
                            ad.MovieDao().insert(Movie);
                            updateMovies();
                        }
                    };
                    myThread.start();
                    //Toast.makeText(getBaseContext(), userinput.getText().toString(), Toast.LENGTH_LONG).show();
                }
            })
            .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int id) {
                    dialog.cancel();

                }
            });
        AlertDialog dialog = builder.create();
        dialog.show();

        //////  END PART 4
    }

    /**
     * We are going to add data
     * setup a dialog fragment to ask the user for the new item data
     */
    public void showUpdateDialog(Movie Movie) {
        ///// PART 5  uncomment below

        LayoutInflater inflater = LayoutInflater.from(this);
        final View textenter = inflater.inflate(R.layout.layout_dialog, null);
        final EditText et_title = (EditText) textenter.findViewById(R.id.et_title);
        et_title.setText(Movie.getTitle());
        final EditText et_desc = (EditText) textenter.findViewById(R.id.et_desc);
        et_desc.setText(Movie.getDesc());
        final EditText et_Score = (EditText) textenter.findViewById(R.id.et_score);
        et_Score.setText(String.valueOf(Movie.getScore()));
        final AlertDialog.Builder builder = new AlertDialog.Builder(new ContextThemeWrapper(this, R.style.AppTheme_Dialog));
        builder.setView(textenter).setTitle("Update Data");
        builder.setPositiveButton("Update", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int id) {
                    //Movie already has the correct _id number.
                    Movie.setTitle(et_title.getText().toString());
                    Movie.setDesc(et_desc.getText().toString());
                    Movie.setScore( Integer.parseInt(et_Score.getText().toString()));
                    Thread myThread = new Thread() {
                        public void run() {
                            Log.d(TAG, "Inserting data");
                            ad.MovieDao().update(Movie);
                            updateMovies();
                        }
                    };
                    myThread.start();
                }
            })
            .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int id) {
                    dialog.cancel();

                }
            });
        AlertDialog dialog = builder.create();
        dialog.show();

        ///// END PART 5
    }

    //this just generates some data to be inserted into the database.
    public void generateMovies() {
        final String[] title = new String[]{
            "Lord of the Rings",
            "Infinity War",
            "Titanic",
            "Shrek"};
        final String[] desc = new String[] {
            "Groups spends 9 hours returning jewelry",
            "A tree, a rabbit, and a pirate spend two hours building an axe in space.",
            "Rich girl lets poor man freeze to death",
            "A guy learns to love a girl without her Instagram filters"
        };
        final int[] score = new int[]{ 8, 8, 7, 7};

        List<Movie> Movies = new ArrayList<Movie>();
        for (int i = 0; i < title.length; i++) {
            Movies.add(new Movie(title[i], desc[i], score[i]));
            Log.d(TAG, "adding data item " + i);
        }
        Thread myThread = new Thread() {
            public void run() {
                ad.MovieDao().insertAll(Movies);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        updateMovies();
                    }
                });

            }
        };
        myThread.start();

    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        if (id == R.id.adddata) {
            generateMovies();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


}