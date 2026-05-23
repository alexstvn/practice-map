package com.example.numad26sp_team11_practicemap.scoreoverlay;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.Nullable;

import com.example.numad26sp_team11_practicemap.model.ScoreBlock;
import com.example.numad26sp_team11_practicemap.model.ScoreSection;

import java.util.Comparator;
import java.util.List;

public class EditableScoreOverlay extends BaseScoreOverlay {

    // INTERFACES
    public interface OnBlockSavedListener {
        void onBlockSaved(ScoreBlock block);
    }

    public interface OnSectionSavedListener {
        void onSectionSaved(ScoreSection section);
    }

    public interface OnSectionSelectedListener {
        void onSectionSelected(int sectionId);
    }

    public interface OnBlockUndoRedoListener {
        void onUndoBlock(ScoreBlock block);
        void onRedoBlock(ScoreBlock block);
    }

    // LISTENERS
    private OnBlockSavedListener blockSavedListener;
    private OnBlockTappedListener blockTappedListener;
    private OnSectionSavedListener sectionSavedListener;
    private OnSectionSelectedListener sectionSelectedListener;
    private OnBlockUndoRedoListener undoRedoListener;

    // DATA
    private ScoreBlock pendingBlock = null;
    private final java.util.Deque<ScoreBlock> undoStack = new java.util.ArrayDeque<>();
    private final java.util.Deque<ScoreBlock> redoStack = new java.util.ArrayDeque<>();

    // INTERNAL STATUS DATA
    private OverlayMode mode = OverlayMode.VIEW;
    private int selectedSectionId = -1;

    // CONSTRUCTOR
    public EditableScoreOverlay(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    // OVERRIDDEN METHODS (from BaseScoreOverlay)
    @Override
    public void setCurrentPage(int page) {
        super.setCurrentPage(page); // clears savedBlocks
        selectedBlocks.clear(); // clearing blue selected blocks
        invalidate();
    }

    @Override
    public void setBlocks(List<ScoreBlock> blocks) {
        blocks.sort(Comparator.comparingInt(block -> block.sectionId));
        super.setBlocks(blocks); // sets savedBlocks

        recomputeSelectedBlocks();
        invalidate();
    }

    /**
     * Recalculates what blocks are considered part of the selected section for page turns.
     */
    private void recomputeSelectedBlocks() {
        selectedBlocks.clear();

        if (selectedSectionId == -1) return;

        for (ScoreBlock b : savedBlocks) {
            if (b.sectionId == selectedSectionId) {
                selectedBlocks.add(b);
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Draw grey blocks (general / un-related to selected section)
        int currSectionId = -1;
        int sectionCount = 0;
        for (ScoreBlock block : savedBlocks) {
            if (block.sectionId != currSectionId) {
                // New section, mark and increment for color calculation
                currSectionId = block.sectionId;
                sectionCount++;
                rectPaint.setColor(getColorForSection(sectionCount));
            }
            if (block.sectionId != selectedSectionId) {
                RectF rect = new RectF(block.left, block.top, block.right, block.bottom);
                canvas.drawRoundRect(rect, 20, 20, rectPaint);
            }
        }

        // Draw selected (blue) blocks (section selected)
        for (ScoreBlock block : selectedBlocks) {
            canvas.drawRoundRect(
                    new RectF(block.left, block.top, block.right, block.bottom),
                    20,
                    20,
                    selectedRectPaint
            );
        }

        // Reset rectPaint color to grey
        rectPaint.setColor(0x80BBBBBB);

        // Draw in-progress rect (blue if in DRAW_PREV mode, grey otherwise)
        if (currentRect != null) {
            canvas.drawRoundRect(currentRect, 20, 20,
                    mode == OverlayMode.DRAW_PREV ? selectedRectPaint : rectPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (mode) {
            case VIEW:
                if(event.getAction() == MotionEvent.ACTION_UP) {
                    // Find which block was tapped
                    for (ScoreBlock block : savedBlocks) {
                        RectF rect = new RectF(block.left, block.top, block.right, block.bottom);
                        if (rect.contains(x, y)) {
                            if (blockTappedListener != null) {
                                blockTappedListener.onBlockTapped(block);
                            }
                            return true;
                        }
                    }
                }
                return true;

            case SELECT_SECTION:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    // Find which block was tapped
                    for (ScoreBlock block : savedBlocks) {
                        RectF rect = new RectF(block.left, block.top, block.right, block.bottom);
                        if (rect.contains(x, y)) {
                            selectedSectionId = block.sectionId;
                            // Highlight all blocks with this sectionId
                            selectedBlocks.clear();
                            for (ScoreBlock b : savedBlocks) {
                                if (b.sectionId == selectedSectionId) {
                                    selectedBlocks.add(b);
                                }
                            }
                            mode = OverlayMode.DRAW_PREV;
                            if (sectionSelectedListener != null) {
                                sectionSelectedListener.onSectionSelected(selectedSectionId);
                            }
                            invalidate();
                            return true;
                        }
                    }
                }
                return true;

            case DRAW_NEW:
            case DRAW_PREV:
                // Same drawing logic for both
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (!scoreBounds.contains(x, y)) return false;
                        startX = x; startY = y;
                        currentRect = new RectF(startX, startY, startX, startY);
                        invalidate();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        currentRect.right = Math.min(Math.max(x, scoreBounds.left), scoreBounds.right);
                        currentRect.bottom = Math.min(Math.max(y, scoreBounds.top), scoreBounds.bottom);
                        invalidate();
                        return true;

                    case MotionEvent.ACTION_UP:
                        float left = Math.max(Math.min(startX, x), scoreBounds.left);
                        float top = Math.max(Math.min(startY, y), scoreBounds.top);
                        float right = Math.min(Math.max(startX, x), scoreBounds.right);
                        float bottom = Math.min(Math.max(startY, y), scoreBounds.bottom);

                        if (mode == OverlayMode.DRAW_NEW) {
                            // create new section
                            if (sectionSavedListener != null) {
                                pendingBlock = new ScoreBlock(scoreId, currentPage, left, top, right, bottom);
                                sectionSavedListener.onSectionSaved(new ScoreSection(scoreId));
                            }
                        } else {
                            // assign to existing section
                            ScoreBlock block = new ScoreBlock(scoreId, currentPage, left, top, right, bottom);
                            block.sectionId = selectedSectionId;
                            selectedBlocks.add(block); // show as blue immediately
                            if (blockSavedListener != null) {
                                blockSavedListener.onBlockSaved(block);
                            }
                        }

                        currentRect = null;
                        invalidate();
                        return true;
                }
        }
        return super.onTouchEvent(event);
    }

    // INITIALIZATION FOR LISTENERS
    public void setOnSectionSavedListener(OnSectionSavedListener listener) {
        this.sectionSavedListener = listener;
    }

    public void setOnSectionSelectedListener(OnSectionSelectedListener listener) {
        this.sectionSelectedListener = listener;
    }

    public void setOnBlockSavedListener(OnBlockSavedListener listener) {
        this.blockSavedListener = listener;
    }

    public void setOnBlockTappedListener(OnBlockTappedListener listener) {
        this.blockTappedListener = listener;
    }

    public void setOnBlockUndoRedoListener(OnBlockUndoRedoListener listener) {
        this.undoRedoListener = listener;
    }

    // MODE METHODS
    /**
     * Triggers new-section block drawing if we're in view mode or vice versa.
     */
    public void toggleDrawMode() {
        if (mode == OverlayMode.DRAW_NEW) {
            mode = OverlayMode.VIEW;
        } else {
            mode = OverlayMode.DRAW_NEW;
            selectedSectionId = -1;
            selectedBlocks.clear();
        }
    }

    /**
     * Enters a section selection mode (for creating blocks off a previous section).
     */
    public void enterSelectSectionMode() {
        mode = OverlayMode.SELECT_SECTION;
    }

    /**
     * Exits drawing blocks based on previous section; resets internal data.
     */
    public void exitPrevSectionMode() {
        mode = OverlayMode.VIEW;
        selectedSectionId = -1;
        selectedBlocks.clear();
        invalidate();
    }

    /**
     * Retrieves the selection/editing mode.
     *
     * @return Mode that the user is in (viewing vs editing).
     */
    public OverlayMode getMode() { return mode; }

    public ScoreBlock getPendingBlock() { return pendingBlock; }
    public void clearPendingBlock() { pendingBlock = null; }

    public int getColorForSection(int sectionCount) {
        float hue = (sectionCount * 320f / 20f) % 320f; // spread across upwards of 20 sections
        if (hue >= 220f) {
            // Since 220 to 260 is around blue which will overlaps with selectedBlock color
            // Shifts up by 40 to avoid that range (already compensated with usable hue range of 320 instead of 360)
            hue += 40f;
        }
        float saturation = 0.7f;
        float value = 0.9f;

        int color = Color.HSVToColor(new float[]{hue, saturation, value});
        return (0x80 << 24) | (color & 0x00FFFFFF); // apply alpha
    }

    // UNDO / REDO

    public void removeBlockFromOverlay(int blockId) {
        savedBlocks.removeIf(b -> b.id == blockId);
        selectedBlocks.removeIf(b -> b.id == blockId);
        invalidate();
    }

    public void pushToUndoStack(ScoreBlock block, boolean clearRedo) {
        undoStack.push(block);
        if (clearRedo) redoStack.clear();
    }

    public void pushToUndoStack(ScoreBlock block) {
        pushToUndoStack(block, true);
    }

    public void undo() {
        if (undoStack.isEmpty()) return;

        ScoreBlock block = undoStack.pop();
        redoStack.push(block);

        if (undoRedoListener != null) undoRedoListener.onUndoBlock(block);
    }

    public void redo() {
        if (redoStack.isEmpty()) return;

        ScoreBlock block = redoStack.pop();

        if (undoRedoListener != null) undoRedoListener.onRedoBlock(block);
    }


}
