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
 * Created by saura on 01-06-2017.
 */

public class CompletedDutyAdapter extends RecyclerView.Adapter<CompletedDutyAdapter.ViewHolder> {
    private int fragment;
    private int selected_position = -1;
    private List<Duty> dutyList;
    private LayoutInflater layoutInflater;
    private BookingDetailsAdapter.OnItemClickListener onItemClickListener;
    private View v;


    public CompletedDutyAdapter(List<Duty> dutyList) {
        this.dutyList = dutyList;
    }

    public CompletedDutyAdapter(List<Duty> dutyList, int selected_position) {
        this.dutyList = dutyList;
        this.selected_position = selected_position;
    }
    @Override
    public CompletedDutyAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.completed_list, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(CompletedDutyAdapter.ViewHolder holder, final int position) {
        Duty duty = dutyList.get(position);
        String date[] = duty.getPickup_date().split(" ");
        holder.pickup_time.setText(date[0] + "\n" + duty.getPickup_time());
        holder.guest_name.setText(duty.getGuest_name());
        holder.company_name.setText(duty.getCompany_name());
        if (duty.getBooking_Status() != null && duty.getBooking_Status().equalsIgnoreCase("Cancelled")) {
            holder.txt_cancel.setVisibility(View.VISIBLE);
            holder.layout.setEnabled(false);
        }
        if (selected_position == position) {
            holder.layout.setSelected(true);
        }
        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (onItemClickListener != null) {
                    onItemClickListener.onItemClick(view, v, position);
                    v = view;
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return dutyList.size();
    }

    public void setOnItemClickListener(BookingDetailsAdapter.OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public interface OnItemClickListener {

        void onItemClick(View view, View previous_view, int position);


    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView pickup_time, guest_name, company_name, txt_cancel;
        ImageView check_view;
        LinearLayout layout;

        ViewHolder(View itemView) {
            super(itemView);
            pickup_time = (TextView) itemView.findViewById(R.id.txt_pickup_time);


            guest_name = (TextView) itemView.findViewById(R.id.txt_guest_name);
            company_name = (TextView) itemView.findViewById(R.id.txt_company_name);
            txt_cancel = (TextView) itemView.findViewById(R.id.txt_cancel);
            check_view = (ImageView) itemView.findViewById(R.id.img_check);
            layout = (LinearLayout) itemView.findViewById(R.id.root_view);


        }
    }

}
