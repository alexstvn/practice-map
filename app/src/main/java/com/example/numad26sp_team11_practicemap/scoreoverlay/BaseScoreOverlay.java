package com.example.numad26sp_team11_practicemap.scoreoverlay;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.numad26sp_team11_practicemap.model.ScoreBlock;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseScoreOverlay extends View {
    protected int currentPage = 0;
    protected int scoreId = -1;

    protected Paint rectPaint;
    protected Paint selectedRectPaint;
    protected RectF currentRect;

    protected List<ScoreBlock> selectedBlocks = new ArrayList<>(); // blocks highlighted in blue
    protected List<ScoreBlock> savedBlocks = new ArrayList<>();

    protected RectF scoreBounds;

    protected float startX, startY;

    public BaseScoreOverlay(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        rectPaint = new Paint();
        rectPaint.setColor(0x80BBBBBB); // grey
        rectPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        rectPaint.setStrokeWidth(3f);

        selectedRectPaint = new Paint();
        selectedRectPaint.setColor(0x800000FF); // blue
        selectedRectPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        selectedRectPaint.setStrokeWidth(3f);
    }

    public void setCurrentPage(int page) {
        this.currentPage = page;
        invalidate();
    }

    public void setBlocks(List<ScoreBlock> blocks) {
        savedBlocks.clear();
        savedBlocks.addAll(blocks);
        invalidate();
    }

    public void setScoreId(int id)  { this.scoreId = id; }

    public void setScoreBounds(int xOffset, int yOffset, int scoreWidth, int scoreHeight) {
        scoreBounds = new RectF(xOffset, yOffset, xOffset + scoreWidth, yOffset + scoreHeight);
    }

}
