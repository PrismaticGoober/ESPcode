package edu.esp.dataentery;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * this adapter is very similar to the adapters used for listview, except a ViewHolder is required
 * see http://developer.android.com/training/improving-layouts/smooth-scrolling.html
 * except instead having to implement a ViewHolder, it is implemented within
 * the adapter.
 * <p>
 * This code has a ViewModel/LiveData and the observer is set in the adapter, so it will update on it's
 * own without the need to notify that the database has been changed.
 */

public class myAdapter extends RecyclerView.Adapter<myAdapter.ViewHolder> {

    private List<Movie> myList;
    private final int rowLayout;
    private final Context mContext;
    private final String TAG = "myAdapter";

    // Define listener member variable
    private OnItemClickListener listener;

    // Provide a reference to the views for each data item
    // Complex data items may need more than one view per item, and
    // you provide access to all the views for a data item in a view holder

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView mTitle;
        public TextView mDesc;
        public TextView mScore;

        private final String TAG = "ViewHolder";


        public ViewHolder(View view, final OnItemClickListener mlistener) {
            super(view);
        /////////  PART 1  uncomment below

            mTitle = view.findViewById(R.id.title1);
            mDesc = view.findViewById(R.id.desc);
            mScore = view.findViewById(R.id.score);
            //this setups a clicklistener on the whole layout.  Be careful with buttons, because
            //this is taking the "click".
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Triggers click upwards to the adapter on click
                    if (mlistener != null) {
                        Log.v(TAG, "Listener at " + TAG);
                        mlistener.onItemClick((Long) itemView.getTag());
                    }
                }
            });

        ////////// END PART 1
        }

    }

    //constructor
    public myAdapter(List<Movie> Movies, int rowLayout, Context context) {
        myList = Movies;
        this.rowLayout = rowLayout;
        this.mContext = context;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void updateData(List<Movie> Movies) {
        myList = Movies;  //change to the new dataset.
        Log.wtf(TAG, "There is " + myList.size());
        notifyDataSetChanged(); //this causes the recyclerview to update.
    }

    // Create new views (invoked by the layout manager)
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(rowLayout, viewGroup, false);
        return new ViewHolder(v, listener);
    }

    // put the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {

        ////// PART 2  uncomment below

        Movie entry = myList.get(i);
        viewHolder.itemView.setTag(entry.getId());  //add the id for later use, but we don't need to display it.

        viewHolder.mTitle.setText(entry.getTitle());
        viewHolder.mDesc.setText(entry.getDesc());
        viewHolder.mScore.setText(String.valueOf(entry.getScore()));

        ////// END PART 2
    }

    // Return the size of your dataset (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return myList == null ? 0 : myList.size();
    }

    /**
     * This is so we can click on the cardview and then update the information.
     */


    // Define the listener interface
    public interface OnItemClickListener {
        void onItemClick(long id);
    }

    // Define the method that allows the parent activity or fragment to define the listener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

}
