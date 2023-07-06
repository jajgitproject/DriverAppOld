package com.ecodriverapp.adapter;

import android.graphics.BitmapFactory;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.ecodriverapp.R;
import com.ecodriverapp.response.Duty;

import java.util.ArrayList;

/**
 * Created by saura on 30-03-2017.
 */

public class ExtrasListAdapter extends RecyclerView.Adapter<ExtrasListAdapter.ViewHolder> {

    private ArrayList<Duty> list;

    public ExtrasListAdapter(ArrayList<Duty> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.extras_list_item, parent, false);
        return new ExtrasListAdapter.ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.img_extras.setImageBitmap(BitmapFactory.decodeFile(list.get(position).getPackage()));
        if (list.get(position).getRate().equalsIgnoreCase("0")) {
            holder.txt_extras.setVisibility(View.GONE);
        }else {
            holder.txt_extras.setText(String.format("₹%s", list.get(position).getRate()));
        }

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView txt_extras;
        ImageView img_extras;

        ViewHolder(View itemView) {
            super(itemView);
            txt_extras = itemView.findViewById(R.id.txt_extras);
            img_extras = itemView.findViewById(R.id.img_extras);
        }
    }
}
