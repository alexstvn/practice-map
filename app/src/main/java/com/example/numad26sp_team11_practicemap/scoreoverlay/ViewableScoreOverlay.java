package com.example.numad26sp_team11_practicemap.scoreoverlay;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;

import com.example.numad26sp_team11_practicemap.model.ScoreBlock;
import com.example.numad26sp_team11_practicemap.model.ScoreSection;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ViewableScoreOverlay extends BaseScoreOverlay {

    private final int touchSlop;
    private final RectF tempRect = new RectF();
    private OnBlockTappedListener blockTappedListener;
    private Map<Integer, ScoreSection> sectionMap = new HashMap<>(); // used to hash sectionID -> section

    private Paint blockPaint = new Paint();
    private int defaultPracticeInterval = 1; // fallback if nothing else set


    private static final int[] GRADE_COLORS = {
            0x8069B34C,  // green
            0x80ACB334,
            0x80FAB733, // yellow
            0x80FF8E15, // orange
            0x80FF4E11,
            0x80FF0D0D   // red
    };

    public ViewableScoreOverlay(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        touchSlop = ViewConfiguration.get(this.getContext()).getScaledTouchSlop();
    }

    // Set listener to be notified when a block rectangle is tapped
    public void setOnBlockTappedListener(OnBlockTappedListener listener) {
        this.blockTappedListener = listener;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Draw all saved rectangles
        for (ScoreBlock block : savedBlocks) {
            tempRect.set(block.left, block.top, block.right, block.bottom);

            // Calculate color based on section data
            ScoreSection section = sectionMap.get(block.sectionId);
            int color;
            if (section == null) { // not practiced yet
                color = 0x80BBBBBB; // grey
            } else if (section.isCompleted) {
                color = 0x8069B34C; // always green
            } else if (section.lastPracticedDate == null) {
                color = 0x80BBBBBB; // grey - never practiced
            }else {
                int frequency = section.practiceInterval != null
                        ? section.practiceInterval
                        : defaultPracticeInterval; // score default if not set
                float score = calcColorGradeScore(frequency, section.lastPracticedDate);
                color = getColorForScore(score);
            }

            blockPaint.set(rectPaint);
            blockPaint.setColor(color);
            canvas.drawRoundRect(tempRect, 20, 20, blockPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startX = x;
                startY = y;
                return true;

            case MotionEvent.ACTION_MOVE:
                return true;

            case MotionEvent.ACTION_UP:
                if (Math.abs(event.getX() - startX) < touchSlop &&
                        Math.abs(event.getY() - startY) < touchSlop) {
                    for (ScoreBlock block : savedBlocks) {
                        tempRect.set(block.left, block.top, block.right, block.bottom);
                        if (tempRect.contains(x, y)) {
                            if (blockTappedListener != null) {
                                blockTappedListener.onBlockTapped(block);
                            }
                            break;
                        }
                    }
                    return true;
                }

                return false;

        }

        return super.onTouchEvent(event);
    }

    public void setSections(List<ScoreSection> sections) {
        sectionMap.clear();
        for (ScoreSection s : sections) {
            sectionMap.put(s.id, s);
        }
        invalidate();
    }

    public void setDefaultPracticeInterval(int interval) {
        this.defaultPracticeInterval = interval;
        invalidate(); // redraw with new default
    }

    /**
     * This method calculates the score that will be used to determine color grading.
     * Should only run if lastPracticedDate is valid.
     *
     * @param frequency         How often a section should be practiced (1 = everyday, 2 = every other day, etc).
     * @param lastPracticedDate String date representation from a section.
     * @return Color grading scale as a percentage (0 being green -> 1+ being red).
     */
    private float calcColorGradeScore(int frequency, String lastPracticedDate) {
        LocalDate today = LocalDate.now();
        try {
            LocalDate lastPracticed = LocalDate.parse(lastPracticedDate);
            long daysBetween = ChronoUnit.DAYS.between(lastPracticed, today);
            return (float) daysBetween / frequency;
        } catch (DateTimeParseException e) {
            return -1;
        }
    }

    /**
     * Converts a color grade score to a color.
     * Score < 0 = not yet practiced = grey
     * Score 0-1 = green range, score 1+ = increasingly red
     *
     * @param score Score calculated from @code{calcColorGradeScore}
     * @return Color that should be used to color block.
     */
    private int getColorForScore(float score) {
        if (score < 0) return 0x80BBBBBB; // never practiced = grey

        float capped = Math.min(score, 1.0f); // for when red's w >1

        // Map to color array index
        int index = Math.round(capped * (GRADE_COLORS.length - 1));
        return GRADE_COLORS[index];
    }
}
