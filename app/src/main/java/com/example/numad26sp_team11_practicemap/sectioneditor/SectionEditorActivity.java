package com.example.numad26sp_team11_practicemap.sectioneditor;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.ViewTreeObserver;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import com.example.numad26sp_team11_practicemap.MainActivity;
import com.example.numad26sp_team11_practicemap.R;
import com.example.numad26sp_team11_practicemap.library.LibraryActivity;
import com.example.numad26sp_team11_practicemap.model.ScoreBlock;
import com.example.numad26sp_team11_practicemap.scoreoverlay.EditableScoreOverlay;
import com.example.numad26sp_team11_practicemap.scoreoverlay.OverlayMode;
import com.example.numad26sp_team11_practicemap.scoreview.ScoreViewActivity;
import com.example.numad26sp_team11_practicemap.viewmodel.BlockViewModel;
import com.example.numad26sp_team11_practicemap.viewmodel.SectionViewModel;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.util.List;

public class SectionEditorActivity extends AppCompatActivity {

    private int currentPageNumber;

    private PdfRenderer pdfRenderer = null;

    private ImageView pdfPageImage = null;

    private EditableScoreOverlay editableScoreOverlay = null;

    // VIEW MODELS
    private BlockViewModel blockViewModel;
    private SectionViewModel sectionViewModel;

    //BUTTONS
    ImageButton leftButton, rightButton, undoButton, redoButton;
    MaterialButton addSectionButton, addToPrevSectionButton, completeButton;

    private int scoreId;
    private ScoreBlock lastSavedBlock = null;
    private boolean isRedoing = false;



    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_section_editor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Uri pdfUri = getIntent().getParcelableExtra("pdf_uri", Uri.class);
        scoreId = getIntent().getIntExtra("score_id", -1);
        currentPageNumber = getIntent().getIntExtra("page_number", 0);

        pdfPageImage = findViewById(R.id.pdfPageImage);
        editableScoreOverlay = findViewById(R.id.editableScoreOverlay);

        blockViewModel = new ViewModelProvider(this).get(BlockViewModel.class);
        sectionViewModel = new ViewModelProvider(this).get(SectionViewModel.class);

        editableScoreOverlay.setScoreId(scoreId);
        editableScoreOverlay.setOnSectionSavedListener(section -> sectionViewModel.addSection(section));

        sectionViewModel.getNewSectionId().observe(this, sectionId -> {
            if (sectionId == null) return;

            ScoreBlock pendingBlock = editableScoreOverlay.getPendingBlock();
            if (pendingBlock != null) {
                pendingBlock.sectionId = sectionId.intValue();
                lastSavedBlock = pendingBlock;
                blockViewModel.addBlock(pendingBlock);
                editableScoreOverlay.clearPendingBlock();
            }

            sectionViewModel.clearNewSectionId();
        });

        blockViewModel.getNewBlockId().observe(this, blockId -> {
            if (blockId == null) return;
            if (lastSavedBlock != null) {
                lastSavedBlock.id = blockId.intValue();
                editableScoreOverlay.pushToUndoStack(lastSavedBlock, !isRedoing);
                isRedoing = false;
                lastSavedBlock = null;
            }
            blockViewModel.clearNewBlockId();
        });


        leftButton = findViewById(R.id.btnPrevPage);
        rightButton = findViewById(R.id.btnNextPage);
        undoButton = findViewById(R.id.btn_undo);
        redoButton = findViewById(R.id.btn_redo);
        addSectionButton = findViewById(R.id.add_section_button);
        addToPrevSectionButton = findViewById(R.id.add_to_prev_section_button);
        completeButton = findViewById(R.id.complete_btn);

        leftButton.setOnClickListener(v -> {
            if (currentPageNumber > 0) {
                currentPageNumber--;
                renderCurrentPage();
                updateButtons();
            }
        });

        rightButton.setOnClickListener(v -> {
            if (currentPageNumber < pdfRenderer.getPageCount() - 1) {
                currentPageNumber++;
                renderCurrentPage();
                updateButtons();
            }
        });

        undoButton.setOnClickListener(v -> editableScoreOverlay.undo());
        redoButton.setOnClickListener(v -> editableScoreOverlay.redo());

        addSectionButton.setOnClickListener(v -> {
            editableScoreOverlay.toggleDrawMode();
            updateButtons();
        });

        addToPrevSectionButton.setOnClickListener(v -> {
            OverlayMode mode = editableScoreOverlay.getMode();
            if (mode == OverlayMode.SELECT_SECTION
                    || mode == OverlayMode.DRAW_PREV) {
                editableScoreOverlay.exitPrevSectionMode();
            } else {
                editableScoreOverlay.enterSelectSectionMode();
            }
            updateButtons();
        });

        completeButton.setOnClickListener(v -> {
            if (pdfRenderer != null) {
                pdfRenderer.close();
                pdfRenderer = null;
            }
            Intent mainIntent = new Intent(this, MainActivity.class);
            Intent libraryIntent = new Intent(this, LibraryActivity.class);
            Intent viewIntent = new Intent(this, ScoreViewActivity.class);
            mainIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            viewIntent.putExtra("pdf_uri", pdfUri);
            viewIntent.putExtra("score_id", scoreId);

            Intent[] intents = new Intent[] { mainIntent, libraryIntent, viewIntent };
            startActivities(intents);
        });

        editableScoreOverlay.setOnSectionSelectedListener(sectionId -> updateButtons());
        editableScoreOverlay.setOnBlockSavedListener(block -> {
            lastSavedBlock = block;
            blockViewModel.addBlock(block);
        });
        editableScoreOverlay.setOnBlockTappedListener(block -> new AlertDialog.Builder(this)
                .setTitle("Delete Block")
                .setMessage("Are you sure you want to delete this block?")
                .setPositiveButton("Delete", (dialog, which) -> blockViewModel.deleteBlock(block.id))
                .setNegativeButton("Cancel", null)
                .show());

        editableScoreOverlay.setOnBlockUndoRedoListener(new EditableScoreOverlay.OnBlockUndoRedoListener() {
            @Override
            public void onUndoBlock(ScoreBlock block) {
                editableScoreOverlay.removeBlockFromOverlay(block.id);
                blockViewModel.deleteBlock(block.id);
            }

            @Override
            public void onRedoBlock(ScoreBlock block) {
                lastSavedBlock = block;
                isRedoing = true;
                blockViewModel.addBlock(block);
            }
        });


        ParcelFileDescriptor pfd =
                null;
        try {
            pfd = getContentResolver().openFileDescriptor(pdfUri, "r");
            pdfRenderer = new PdfRenderer(pfd);
            // Use ViewTreeObserver to wait for the first layout to be laid out
            // For correct pdf bound measurement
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
        editableScoreOverlay.setScoreBounds(xDrawOffset, yDrawOffset, bitmapWidth, bitmapHeight);

        editableScoreOverlay.setCurrentPage(currentPageNumber);
        loadBlocksForCurrentPage();

        page.close();
    }

    private void loadBlocksForCurrentPage() {
        int pageAtLoadTime = currentPageNumber;
        LiveData<List<ScoreBlock>> liveData = blockViewModel.getBlocksForPage(scoreId, currentPageNumber);
        liveData.removeObservers(this);
        liveData.observe(this, blocks -> {
            if (currentPageNumber == pageAtLoadTime) {
                editableScoreOverlay.setBlocks(blocks);
            }
        });
    }

    // BUTTON APPEARANCES + STATE CHANGE
    private void updateButtons() {
        OverlayMode mode = editableScoreOverlay.getMode();

        if(mode == OverlayMode.VIEW) { // VIEW MODE
            resetButton(addSectionButton);
            addSectionButton.setText(R.string.add_section);

            resetButton(addToPrevSectionButton);
            addToPrevSectionButton.setText(R.string.add_to_prev_section);

        } else if (mode == OverlayMode.DRAW_NEW) { // ADD SECTION MODE
            enableButton(addSectionButton);
            addSectionButton.setText(R.string.return_to_view_mode);

            disableButton(addToPrevSectionButton);
        } else { // ADD TO PREV MODE
            enableButton(addToPrevSectionButton);
            disableButton(addSectionButton);

            if(mode == OverlayMode.SELECT_SECTION) {
                addToPrevSectionButton.setText(R.string.select_section);
            } else { // in DRAW_PREV mode
                addToPrevSectionButton.setText(R.string.return_to_view_mode);
            }
        }
    }

    private void disableButton(MaterialButton button) {
        int white = ContextCompat.getColor(this, R.color.white);
        int grey = ContextCompat.getColor(this, R.color.grey); // add this to colors.xml if needed

        button.setBackgroundTintList(ColorStateList.valueOf(grey));
        button.setTextColor(ColorStateList.valueOf(white));
        button.setStrokeColor(ColorStateList.valueOf(grey));
        button.setEnabled(false);
    }

    private void enableButton(MaterialButton button) {
        int fillColor = ContextCompat.getColor(this, R.color.button_background);
        int textColor = ContextCompat.getColor(this, R.color.white);

        button.setBackgroundTintList(ColorStateList.valueOf(fillColor));
        button.setTextColor(textColor);
        button.setStrokeColor(ColorStateList.valueOf(fillColor));
        button.setEnabled(true);
    }

    private void resetButton(MaterialButton button) {
        int brandColor = ContextCompat.getColor(this, R.color.button_background);

        button.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
        button.setTextColor(brandColor);
        button.setStrokeColor(ColorStateList.valueOf(brandColor));
        button.setStrokeWidth((int) (3 * getResources().getDisplayMetrics().density)); // 3dp in px
        button.setEnabled(true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        sectionViewModel.deleteEmptySections(scoreId);
        if (pdfRenderer != null) {
            pdfRenderer.close();
        }
    }
}