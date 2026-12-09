package com.example.soundboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class SoundAdapter extends RecyclerView.Adapter<SoundAdapter.SoundViewHolder> {

    public interface OnSoundClickListener {
        void onSoundClick(SoundItem item);
    }

    public interface OnSoundLongClickListener {
        boolean onSoundLongClick(SoundItem item, int position);
    }

    private final List<SoundItem> soundItems;
    private final OnSoundClickListener clickListener;
    private final OnSoundLongClickListener longClickListener;

    public SoundAdapter(List<SoundItem> soundItems, OnSoundClickListener clickListener, OnSoundLongClickListener longClickListener) {
        this.soundItems = soundItems;
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public SoundViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sound, parent, false);
        return new SoundViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SoundViewHolder holder, int position) {
        SoundItem item = soundItems.get(position);
        holder.bind(item, clickListener, longClickListener);
    }

    @Override
    public int getItemCount() {
        return soundItems.size();
    }

    public static class SoundViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardSound;
        private final ImageView imgSoundIcon;
        private final TextView txtSoundTitle;

        public SoundViewHolder(@NonNull View itemView) {
            super(itemView);
            cardSound = itemView.findViewById(R.id.cardSound);
            imgSoundIcon = itemView.findViewById(R.id.imgSoundIcon);
            txtSoundTitle = itemView.findViewById(R.id.txtSoundTitle);
        }

        public void bind(final SoundItem item, final OnSoundClickListener clickListener, final OnSoundLongClickListener longClickListener) {
            if (item.isAddButton()) {
                txtSoundTitle.setText(R.string.add_sound);
                imgSoundIcon.setImageResource(android.R.drawable.ic_input_add);
                cardSound.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.card_bg));
                cardSound.setStrokeWidth(4);
                cardSound.setStrokeColor(ContextCompat.getColor(itemView.getContext(), R.color.purple_200));
            } else {
                txtSoundTitle.setText(item.getTitle());
                imgSoundIcon.setImageResource(android.R.drawable.ic_btn_speak_now);
                cardSound.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), item.getColorResId()));
                cardSound.setStrokeWidth(0);
            }

            cardSound.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onSoundClick(item);
                }
            });

            cardSound.setOnLongClickListener(v -> {
                if (longClickListener != null && !item.isAddButton()) {
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        return longClickListener.onSoundLongClick(item, pos);
                    }
                }
                return false;
            });
        }
    }
}
