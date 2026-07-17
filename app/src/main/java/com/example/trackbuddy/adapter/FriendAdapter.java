package com.example.trackbuddy.adapter;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackbuddy.R;
import com.example.trackbuddy.model.Friend;

import java.util.List;

public class FriendAdapter extends RecyclerView.Adapter<FriendAdapter.FriendViewHolder> {

    public interface OnFriendActionListener {
        void onFriendClick(Friend friend);
        void onEditClick(Friend friend);
        void onDeleteClick(Friend friend);
    }

    private final List<Friend> friends;
    private final OnFriendActionListener listener;

    public FriendAdapter(List<Friend> friends, OnFriendActionListener listener) {
        this.friends = friends;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_item_container, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Friend friend = friends.get(position);

        holder.tvName.setText(friend.getName());

        String gender = friend.getGender() == null ? "" : friend.getGender();
        holder.tvGenderBadge.setText(gender.toUpperCase());
        if (gender.equalsIgnoreCase("Male")) {
            holder.tvGenderBadge.setBackgroundResource(R.drawable.bg_badge_male);
            holder.tvGenderBadge.setTextColor(holder.itemView.getResources().getColor(R.color.badge_male_text));
        } else if (gender.equalsIgnoreCase("Female")) {
            holder.tvGenderBadge.setBackgroundResource(R.drawable.bg_badge_female);
            holder.tvGenderBadge.setTextColor(holder.itemView.getResources().getColor(R.color.badge_female_text));
        }

        String location = friend.getAddress4() != null && !friend.getAddress4().trim().isEmpty()
                ? friend.getAddress4() : "No location";
        holder.tvLocation.setText(location);

        if (friend.getPhotoUri() != null && !friend.getPhotoUri().trim().isEmpty()) {
            holder.imgAvatar.setVisibility(View.VISIBLE);
            holder.tvInitials.setVisibility(View.GONE);
            try {
                holder.imgAvatar.setImageURI(Uri.parse(friend.getPhotoUri()));
            } catch (Exception e) {
                holder.imgAvatar.setVisibility(View.GONE);
                holder.tvInitials.setVisibility(View.VISIBLE);
                holder.tvInitials.setText(friend.getInitials());
            }
        } else {
            holder.imgAvatar.setVisibility(View.GONE);
            holder.tvInitials.setVisibility(View.VISIBLE);
            holder.tvInitials.setText(friend.getInitials());
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onFriendClick(friend);
        });

        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.getMenu().add("Edit");
            popup.getMenu().add("Delete");
            popup.setOnMenuItemClickListener(item -> {
                if (listener == null) return true;
                if ("Edit".contentEquals(item.getTitle())) {
                    listener.onEditClick(friend);
                } else {
                    listener.onDeleteClick(friend);
                }
                return true;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    static class FriendViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAvatar;
        TextView tvInitials, tvName, tvGenderBadge, tvLocation;
        ImageView btnMore;

        FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvName = itemView.findViewById(R.id.tvName);
            tvGenderBadge = itemView.findViewById(R.id.tvGenderBadge);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}

