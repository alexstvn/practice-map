package com.example.numad26sp_team11_practicemap.library;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.numad26sp_team11_practicemap.R;
import com.example.numad26sp_team11_practicemap.model.PdfScore;

import java.util.List;

/**
 * Translates ScoreCard into card layout.
 */
public class RviewAdapter extends RecyclerView.Adapter<RviewHolder> {

    private final List<PdfScore> scores;
    private ScoreClickListener listener;

    //Constructor
    public RviewAdapter(List<PdfScore> scores) {
        this.scores = scores;
    }

    public void setOnItemClickListener(ScoreClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public RviewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.score_card, parent, false);
        return new RviewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(RviewHolder holder, int position) {
        PdfScore score = scores.get(position);
        holder.scoreTitle.setText("🎵 " + score.scoreName); // setting title on view
    }

    @Override
    public int getItemCount() {
        return scores.size();
    }
}
