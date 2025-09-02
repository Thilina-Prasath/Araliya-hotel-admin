package com.example.araliyaadmin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.araliyaadmin.R;
import com.example.araliyaadmin.model.Booking;
import java.util.List;

public class BookingsAdapter extends RecyclerView.Adapter<BookingsAdapter.BookingViewHolder> {

    private List<Booking> bookingList;

    // Constructor that accepts the booking list
    public BookingsAdapter(List<Booking> bookingList) {
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        holder.textUser.setText("User: " + (booking.getUsername() != null ? booking.getUsername() : "null"));
        holder.textHotel.setText("Hotel: " + (booking.getHotel() != null ? booking.getHotel() : "null"));
        holder.textRoom.setText("Room: " + (booking.getRoomType() != null ? booking.getRoomType() : "null"));
        holder.textCheckIn.setText("Check In: " + (booking.getCheckIn() != null ? booking.getCheckIn() : "null"));
        holder.textCheckOut.setText("Check Out: " + (booking.getCheckOut() != null ? booking.getCheckOut() : "null"));
        holder.textGuests.setText("Number Of Guest: " + (booking.getNumberOfGuest() != null ? booking.getNumberOfGuest() : "null"));
        holder.textService.setText("Service: " + (booking.getService() != null ? booking.getService() : "null"));
        holder.textNationality.setText("Nationality: " + (booking.getNationality() != null ? booking.getNationality() : "null"));
        holder.textJourneyPlan.setText("Journey Plan: " + (booking.getJourneyPlan() != null ? booking.getJourneyPlan() : "null"));
        holder.textSpotJourney.setText("Spot Journey: " + (booking.getSpotJourney() != null ? booking.getSpotJourney() : "null"));
        holder.textIncludeBreakfast.setText("Include Breakfast: " + (booking.getIncludeBreakfast() != null ? booking.getIncludeBreakfast() : "null"));
        holder.textBreakfastPrice.setText("Breakfast Price: " + (booking.getBreakfastPrice() != null ? booking.getBreakfastPrice() : "null"));
        holder.textTotal.setText("Total: " + (booking.getTotalPrice() != null ? booking.getTotalPrice() : "null"));
    }

    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
    }

    // Method to update the list
    public void updateBookings(List<Booking> newBookings) {
        this.bookingList = newBookings;
        notifyDataSetChanged();
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView textUser, textHotel, textRoom, textCheckIn, textCheckOut,
                textGuests, textService, textNationality, textJourneyPlan,
                textSpotJourney, textIncludeBreakfast, textBreakfastPrice, textTotal;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);

            textUser = itemView.findViewById(R.id.textUser);
            textHotel = itemView.findViewById(R.id.textHotel);
            textRoom = itemView.findViewById(R.id.textRoom);
            textCheckIn = itemView.findViewById(R.id.textCheckIn);
            textCheckOut = itemView.findViewById(R.id.textCheckOut);
            textGuests = itemView.findViewById(R.id.textGuests);
            textService = itemView.findViewById(R.id.textService);
            textNationality = itemView.findViewById(R.id.textNationality);
            textJourneyPlan = itemView.findViewById(R.id.textJourneyPlan);
            textSpotJourney = itemView.findViewById(R.id.textSpotJourney);
            textIncludeBreakfast = itemView.findViewById(R.id.textIncludeBreakfast);
            textBreakfastPrice = itemView.findViewById(R.id.textBreakfastPrice);
            textTotal = itemView.findViewById(R.id.textTotal);
        }
    }
}