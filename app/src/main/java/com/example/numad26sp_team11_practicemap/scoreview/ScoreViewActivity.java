package com.example.numad26sp_team11_practicemap.scoreview;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import com.example.numad26sp_team11_practicemap.R;
import com.example.numad26sp_team11_practicemap.model.ScoreBlock;
import com.example.numad26sp_team11_practicemap.practiceentry.PracticeEntryActivity;
import com.example.numad26sp_team11_practicemap.scoreoverlay.ViewableScoreOverlay;
import com.example.numad26sp_team11_practicemap.sectioneditor.SectionEditorActivity;
import com.example.numad26sp_team11_practicemap.viewmodel.BlockViewModel;
import com.example.numad26sp_team11_practicemap.viewmodel.PdfScoreViewModel;
import com.example.numad26sp_team11_practicemap.viewmodel.SectionViewModel;

import java.io.IOException;
import java.util.List;

public class ScoreViewActivity extends AppCompatActivity {

    private int currentPageNumber = 0;

    private PdfRenderer pdfRenderer = null;

    private ImageView pdfPageImage = null;

    private ViewableScoreOverlay viewableScoreOverlay = null;

    // VIEW MODELS
    private BlockViewModel blockViewModel;
    private SectionViewModel sectionViewModel;
    private PdfScoreViewModel pdfScoreViewModel; // to grab the default frequency

    // DATA FIELDS
    private TextView scoreTitle;
    private TextView pageNumber;
    private int scoreId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_score_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Uri pdfUri = getIntent().getParcelableExtra("pdf_uri", Uri.class);
        scoreId = getIntent().getIntExtra("score_id", -1);
        scoreTitle = findViewById(R.id.title_text);
        pageNumber = findViewById(R.id.page_number_text);

        pdfPageImage = findViewById(R.id.pdfPageImage);
        viewableScoreOverlay = findViewById(R.id.viewableScoreOverlay);

        viewableScoreOverlay.setOnBlockTappedListener(block -> {
            Intent intent = new Intent(this, PracticeEntryActivity.class);
            intent.putExtra("section_id", block.sectionId);
            intent.putExtra("score_id", block.scoreId);
            startActivity(intent);
        });

        blockViewModel = new ViewModelProvider(this).get(BlockViewModel.class);
        sectionViewModel = new ViewModelProvider(this).get(SectionViewModel.class);

        // for default frequency
        pdfScoreViewModel = new ViewModelProvider(this).get(PdfScoreViewModel.class);
        pdfScoreViewModel.getScoreById(scoreId).observe(this, pdfScore -> {
            if (pdfScore != null) {
                viewableScoreOverlay.setDefaultPracticeInterval(pdfScore.practiceInterval);
                scoreTitle.setText(pdfScore.scoreName);
            }
        });

        ImageButton leftButton = findViewById(R.id.btnPrevPage);
        ImageButton rightButton = findViewById(R.id.btnNextPage);
        Button practiceAllButton = findViewById(R.id.practiced_all_button);
        Button editSectionButton = findViewById(R.id.edit_sections_button);

        leftButton.setOnClickListener(v -> {
            if (currentPageNumber > 0) {
                currentPageNumber--;
                renderCurrentPage();
            }
        });

        rightButton.setOnClickListener(v -> {
            if (currentPageNumber < pdfRenderer.getPageCount() - 1) {
                currentPageNumber++;
                renderCurrentPage();
            }
        });

        practiceAllButton.setOnClickListener(v -> {
            practicedAllSections();
            Toast.makeText(this, "Marked all sections as practiced!", Toast.LENGTH_SHORT).show();
        });

        editSectionButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, SectionEditorActivity.class);
            intent.putExtra("pdf_uri", pdfUri);
            intent.putExtra("score_id", scoreId);
            intent.putExtra("page_number", currentPageNumber);
            startActivity(intent);
        });

        ParcelFileDescriptor pfd = null;
        try {
            pfd = getContentResolver().openFileDescriptor(pdfUri, "r");
            pdfRenderer = new PdfRenderer(pfd);
            pdfPageImage.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override
                        public void onGlobalLayout() {
                            pdfPageImage.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                            renderCurrentPage();
                        }
                    }
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    private void renderCurrentPage() {
        PdfRenderer.Page page = pdfRenderer.openPage(currentPageNumber);
        pageNumber.setText(String.valueOf(currentPageNumber + 1));

        // Compute page scaling to fit viewer
        int viewWidth = pdfPageImage.getWidth();   // or fallback to screenWidth
        int viewHeight = pdfPageImage.getHeight(); // or fallback to screenHeight

        float scaleX = (float) viewWidth / page.getWidth();
        float scaleY = (float) viewHeight / page.getHeight();

        // Pick the smaller one to ensure it fits both width and height
        float scale = Math.min(scaleX, scaleY);

        int bitmapWidth = (int) (page.getWidth() * scale);
        int bitmapHeight = (int) (page.getHeight() * scale);

        Bitmap bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
        pdfPageImage.setImageBitmap(bitmap);
        int xDrawOffset = Math.abs(bitmapWidth - viewWidth) / 2;
        int yDrawOffset = Math.abs(bitmapHeight - viewHeight) / 2;
        viewableScoreOverlay.setScoreBounds(xDrawOffset, yDrawOffset, bitmapWidth, bitmapHeight);

        viewableScoreOverlay.setCurrentPage(currentPageNumber);
        loadBlocksForCurrentPage();
        loadSectionsForScore();

        page.close();
    }

    private void loadBlocksForCurrentPage() {
        int pageAtLoadTime = currentPageNumber;
        LiveData<List<ScoreBlock>> liveData = blockViewModel.getBlocksForPage(scoreId, currentPageNumber);
        liveData.removeObservers(this);
        liveData.observe(this, blocks -> {
            if (currentPageNumber == pageAtLoadTime) {
                viewableScoreOverlay.setBlocks(blocks);
            }
        });
    }

    private void loadSectionsForScore() {
        sectionViewModel.getSectionsForScore(scoreId).observe(this, sections -> viewableScoreOverlay.setSections(sections));
    }

    /**
     * Marks all sections in a score as practiced for the current day.
     */
    private void practicedAllSections() {
        sectionViewModel.markAllPracticed(scoreId, java.time.LocalDate.now().toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (pdfRenderer != null) {
            pdfRenderer.close();
        }
    }
}