package com.ecodriverapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.ecodriverapp.R;
import com.ecodriverapp.request.EndTrip;

import java.util.List;


/**
 * Created by Saurabh on 3/6/16.
 */
public class PendingDutyAdapter extends RecyclerView.Adapter<PendingDutyAdapter.ViewHolder> {
    private List<EndTrip> tripList;
    private OnPendingItemClickListener onItemClickListener;
    private View v;


    public PendingDutyAdapter(List<EndTrip> tripList) {
        this.tripList = tripList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.pending_duty_item, parent, false);
        return new ViewHolder(itemView);
    }


    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        EndTrip trip = tripList.get(position);
        holder.booking_no.setText(trip.getBookingNo());

        holder.send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (onItemClickListener != null) {

                    onItemClickListener.onItemClick(trip);
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return tripList.size();
    }

    public void setOnItemClickListener(OnPendingItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public interface OnPendingItemClickListener {

        void onItemClick(EndTrip trip);


    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView booking_no;
        Button send;
        LinearLayout layout;

        ViewHolder(View itemView) {
            super(itemView);
            booking_no = (TextView) itemView.findViewById(R.id.txt_pending_no);
            send = (Button) itemView.findViewById(R.id.btn_pending_send);
            layout = (LinearLayout) itemView.findViewById(R.id.ll_pendin);


        }
    }

}