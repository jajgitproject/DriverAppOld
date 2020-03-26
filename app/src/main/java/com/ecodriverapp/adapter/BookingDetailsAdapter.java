package com.ecodriverapp.adapter;

import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ecodriverapp.R;
import com.ecodriverapp.response.Duty;

import java.util.List;


/**
 * Created by mobulous1 on 3/6/16.
 */
public class BookingDetailsAdapter extends RecyclerView.Adapter<BookingDetailsAdapter.ViewHolder> {
    private int fragment;
    private int selected_position = -1;
    private List<Duty> dutyList;
    private LayoutInflater layoutInflater;
    private OnItemClickListener onItemClickListener;
    private View v;
    private boolean selectable;


    public BookingDetailsAdapter(List<Duty> dutyList) {
        this.dutyList = dutyList;
    }

    public BookingDetailsAdapter(List<Duty> dutyList, int selected_position) {
        this.dutyList = dutyList;
        this.selected_position = selected_position;
    }
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.duty_list, parent, false);
        return new ViewHolder(itemView);
    }

    


    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        Duty duty = dutyList.get(position);
        String date[] = duty.getPickup_date().split(" ");
        holder.pickup_time.setText(date[0] + "\n" + duty.getPickup_time());
        holder.pack.setText(duty.getPackage());
        holder.location.setText(duty.getPickup_place());
        if (duty.getBooking_Status() != null && duty.getBooking_Status().equalsIgnoreCase("Cancelled")) {
            holder.txt_cancel.setVisibility(View.VISIBLE);
            holder.layout.setEnabled(false);
        }else{
            holder.txt_cancel.setVisibility(View.GONE);
            holder.layout.setEnabled(true);
            if(!selectable){
                duty.setSelectable(true);
                selectable=true;
            }
            duty.setSelectable(true);
        }

        if (selected_position == position) {
            holder.layout.setSelected(true);
        }

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (onItemClickListener != null) {
                    onItemClickListener.onItemClick(view, v, holder.getAdapterPosition());
                    v = view;
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return dutyList.size();
    }

    public void setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public interface OnItemClickListener {

        void onItemClick(View view, View previous_view, int position);


    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView pickup_time, pack, location, txt_cancel;
        ImageView check_view;
        LinearLayout layout;

        ViewHolder(View itemView) {
            super(itemView);
            pickup_time = (TextView) itemView.findViewById(R.id.txt_pickup_time);


            pack = (TextView) itemView.findViewById(R.id.txt_package);
            location = (TextView) itemView.findViewById(R.id.txt_location);
            txt_cancel = (TextView) itemView.findViewById(R.id.txt_cancel);
            check_view = (ImageView) itemView.findViewById(R.id.img_check);
            layout = (LinearLayout) itemView.findViewById(R.id.root_view);


        }
    }

}