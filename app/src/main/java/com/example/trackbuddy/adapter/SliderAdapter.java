package com.example.trackbuddy.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackbuddy.R;

import java.util.List;

public class SliderAdapter extends RecyclerView.Adapter<SliderAdapter.SliderViewHolder> {

    private List<String> titles;
    // Defined array of colors for the cards
    private final int[] cardColors = {
            Color.parseColor("#1CA7B8"), // Teal
            Color.parseColor("#E4574C"), // Red
            Color.parseColor("#2B7FD1"), // Blue
            Color.parseColor("#8B5CF6"), // Purple
            Color.parseColor("#EC8B3A")  // Orange
    };

    public SliderAdapter(List<String> titles) {
        this.titles = titles;
    }

    @NonNull
    @Override
    public SliderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.slider_item_container, parent, false);
        return new SliderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SliderViewHolder holder, int position) {
        holder.textView.setText(titles.get(position));

        // Get color based on position
        int color = cardColors[position % cardColors.length];

        // Apply dynamic color to the dotted border
        if (holder.containerLayout.getBackground() instanceof GradientDrawable) {
            GradientDrawable drawable = (GradientDrawable) holder.containerLayout.getBackground();
            // We need to set the stroke again to update the color while keeping the dash
            float density = holder.itemView.getContext().getResources().getDisplayMetrics().density;
            drawable.setStroke((int)(2 * density), color, 8 * density, 4 * density);
        }

        // Apply color to icon tint
        holder.statIcon.setImageTintList(ColorStateList.valueOf(color));
    }

    @Override
    public int getItemCount() {
        return titles.size();
    }

    static class SliderViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        ImageView statIcon;
        View containerLayout;

        public SliderViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.cardTextView);
            statIcon = itemView.findViewById(R.id.statIcon);
            containerLayout = itemView.findViewById(R.id.containerLayout);
        }
    }
}
