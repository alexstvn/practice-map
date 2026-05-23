package com.example.numad26sp_team11_practicemap.library;

import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.numad26sp_team11_practicemap.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class RviewHolder extends RecyclerView.ViewHolder {
    public TextView scoreTitle;

    public RviewHolder(View itemView, final ScoreClickListener listener) {
        super(itemView);
        scoreTitle = itemView.findViewById(R.id.score_title);
        ImageButton editButton = itemView.findViewById(R.id.editCardButton);
        ImageButton deleteButton = itemView.findViewById(R.id.deleteCardButton);

        itemView.setOnClickListener(v -> {
            if (listener != null) {
                int position = getLayoutPosition();
                if (position != RecyclerView.NO_POSITION) {

                    listener.onItemClick(position);
                }
            }
        });

        editButton.setOnClickListener(v -> {
            if (listener != null) {
                int position = getLayoutPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onButtonClick(position);
                }
            }
        });

        deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                int position = getLayoutPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(position);
                }
            }
        });
    }
}