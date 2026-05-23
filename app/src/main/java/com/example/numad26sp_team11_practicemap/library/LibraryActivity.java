package com.example.numad26sp_team11_practicemap.library;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.numad26sp_team11_practicemap.R;
import com.example.numad26sp_team11_practicemap.model.PdfScore;
import com.example.numad26sp_team11_practicemap.scoreview.ScoreViewActivity;
import com.example.numad26sp_team11_practicemap.viewmodel.PdfScoreViewModel;


import java.util.ArrayList;

public class LibraryActivity extends AppCompatActivity {
    private final ArrayList<PdfScore> scoreList = new ArrayList<>();
    private RviewAdapter rviewAdapter;
    private PdfScoreViewModel viewModel;


    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_library);

        createRecyclerView();
        viewModel = new ViewModelProvider(this).get(PdfScoreViewModel.class);


        // update list automatically
        viewModel.getAllScores().observe(this, scores -> {
                    scoreList.clear();
                    if (scores != null) scoreList.addAll(scores);
                    rviewAdapter.notifyDataSetChanged();
                });
    }

    /**
     * Handles RecyclerView: the repeating, scrolling cards.
     */
    private void createRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        rviewAdapter = new RviewAdapter(scoreList);
        rviewAdapter.setOnItemClickListener(new ScoreClickListener() {
            @Override
            public void onItemClick(int position) { // item = score card
                PdfScore score = scoreList.get(position);
                openPdf(score);
            }

            @Override
            public void onButtonClick(int position) {
                PdfScore score = scoreList.get(position);
                showEditScoreDialog(score);
            }

            @Override
            public void onDeleteClick(int position) {
                PdfScore score = scoreList.get(position);
                new AlertDialog.Builder(LibraryActivity.this)
                        .setTitle("Delete Score")
                        .setMessage("Are you sure you want to delete \"" + score.scoreName + "\"? All sections and practice data will be lost.")
                        .setPositiveButton("Delete", (dialog, which) -> viewModel.deleteScoreWithData(score.id))
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        recyclerView.setAdapter(rviewAdapter);
    }

    private void showEditScoreDialog(PdfScore score) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Score");

        // Inflate the XML layout
        View layout = getLayoutInflater().inflate(R.layout.edit_pdf_score_prompt, null);
        builder.setView(layout);

        final EditText scoreNameInput = layout.findViewById(R.id.scoreNameInput);
        final EditText frequencyInput = layout.findViewById(R.id.frequencyInput);

        scoreNameInput.setText(score.scoreName);
        frequencyInput.setText(Integer.toString(score.practiceInterval));

        builder.setPositiveButton("Edit", (dialog, which) -> {
            String updatedName = scoreNameInput.getText().toString();
            int updatedFreq = Integer.parseInt(frequencyInput.getText().toString().trim());
            if (!updatedName.isEmpty() && updatedFreq > 0) {
                if (!updatedName.equals(score.scoreName) || updatedFreq != score.practiceInterval) {
                    // Update the existing score object with new data
                    score.scoreName = updatedName;
                    score.practiceInterval = updatedFreq;
                    viewModel.updatePdfScore(score);
                    Toast.makeText(this, "Score updated successful", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Do nothing if the input field is invalid (empty name or invalid number)
                Toast.makeText(this, "Score updated failed, invalid input", Toast.LENGTH_SHORT).show();

            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }


    /**
     * Launches PDF based on clicked item.
     *
     * @param score PDF being launched for view from selected score.
     */
    private void openPdf(PdfScore score) {
        Uri pdfUri = Uri.parse(score.fileUri);
        Intent intent = new Intent(this, ScoreViewActivity.class);
        // Pass the PrfScore object so the next activity can use it
        intent.putExtra("pdf_uri", pdfUri);
        intent.putExtra("score_id",  score.id);
        startActivity(intent);
    }

}
