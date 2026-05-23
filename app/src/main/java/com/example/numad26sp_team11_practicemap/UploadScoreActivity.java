package com.example.numad26sp_team11_practicemap;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.ext.SdkExtensions;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.pdf.viewer.fragment.PdfViewerFragment;

import com.example.numad26sp_team11_practicemap.model.PdfScore;
import com.example.numad26sp_team11_practicemap.viewmodel.PdfScoreViewModel;
import com.example.numad26sp_team11_practicemap.sectioneditor.SectionEditorActivity;

public class UploadScoreActivity extends AppCompatActivity {

    private Uri selectedPdfUri;
    private ConstraintLayout uploadPromptLayout;
    private LinearLayout previewLayout;
    private PdfViewerFragment pdfViewerFragment;
    private PdfScoreViewModel viewModel;

    private static final String PDF_FRAGMENT_TAG = "pdf_viewer";

    private EditText scoreName;
    private EditText practiceFrequency;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_uploadscore);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.upload_score_layout), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
        viewModel = new ViewModelProvider(this).get(PdfScoreViewModel.class);


        viewModel.getNewScoreId().observe(this, scoreId -> {
            if (scoreId == null || selectedPdfUri == null) return;

            Intent intent = new Intent(this, SectionEditorActivity.class);
            intent.putExtra("pdf_uri", selectedPdfUri);
            intent.putExtra("score_id", scoreId.intValue());
            startActivity(intent);
        });

        uploadPromptLayout = findViewById(R.id.uploadPromptLayout);
        previewLayout = findViewById(R.id.previewLayout);

        scoreName = findViewById(R.id.scoreNameInput);
        practiceFrequency = findViewById(R.id.frequencyInput);

        Button uploadButton = findViewById(R.id.uploadPDFButton);
        Button chooseAnotherButton = findViewById(R.id.chooseAnotherButton);
        Button continueButton = findViewById(R.id.continueButton);

        uploadButton.setOnClickListener(v -> pickPdfLauncher.launch(new String[]{"application/pdf"}));

        chooseAnotherButton.setOnClickListener(v -> {
            // Re-launch picker and clear current preview
            pickPdfLauncher.launch(new String[]{"application/pdf"});
        });

        continueButton.setOnClickListener(v -> {
            if (selectedPdfUri != null) {
                finishUpload();
            } else {
                Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show();
            }
        });

        // Restore fragment state after rotation
        if (savedInstanceState != null) {
            pdfViewerFragment = (PdfViewerFragment) getSupportFragmentManager()
                    .findFragmentByTag(PDF_FRAGMENT_TAG);
            if (pdfViewerFragment != null) {
                showPreviewLayout();
            }
        }
    }

    /**
     * This handles the selection and prompting of the PDF preview.
     */
    private final ActivityResultLauncher<String[]> pickPdfLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    selectedPdfUri = uri;

                    // Grant persistent read permission so the URI stays valid
                    getContentResolver().takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );

                    loadPdfPreview(uri);
                } else {
                    Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show();
                }
            });


    /**
     * Loads the PDF preview
     *
     * @param uri uri of the PDF selected.
     */
    private void loadPdfPreview(Uri uri) {
        // TODO: See if there's a way we can not use this workaround.
        if (SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) >= 13) {

            pdfViewerFragment = (PdfViewerFragment) getSupportFragmentManager()
                    .findFragmentByTag(PDF_FRAGMENT_TAG);

            if (pdfViewerFragment == null) {
                pdfViewerFragment = new PdfViewerFragment();
            }

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.pdfViewerContainer, pdfViewerFragment, PDF_FRAGMENT_TAG)
                    .commitNow();

            pdfViewerFragment.setDocumentUri(uri);

            showPreviewLayout();

        } else {
            Toast.makeText(this, "PDF preview not supported on this device", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * After hitting "continue", saved PDF object and opens next activity.
     */
    private void finishUpload() {
        // Moved the Intent to the onCreate above
        saveScore();
        finish();
    }

    /**
     * Processes and saves a PdfScore object based on global variables.
     */
    private void saveScore() {
        // TODO: Handle getting file name case of empty file name field
        String scoreTitle = scoreName.getText().toString().isEmpty() ? "Untitled" : scoreName.getText().toString();

        String freqText = practiceFrequency.getText().toString().trim();
        if (freqText.isEmpty()) {
            practiceFrequency.setError("Required");
            return;
        }
        int freq = Integer.parseInt(freqText);
        if (freq <= 0) {
            practiceFrequency.setError("Must be at least 1");
            return;
        }

        PdfScore pdfScore = new PdfScore(scoreTitle,
                freq,
                selectedPdfUri.toString());

        viewModel.insertScore(pdfScore);
        Toast.makeText(this, "PDF saved to library", Toast.LENGTH_SHORT).show();
    }

    private void showPreviewLayout() {
        uploadPromptLayout.setVisibility(View.GONE);
        previewLayout.setVisibility(View.VISIBLE);
    }
}