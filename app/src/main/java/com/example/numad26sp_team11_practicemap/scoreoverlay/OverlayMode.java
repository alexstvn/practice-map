package com.example.numad26sp_team11_practicemap.scoreoverlay;

public enum OverlayMode {
    VIEW,           // default, no interaction
    DRAW_NEW,       // drawing new sections (existing flow)
    SELECT_SECTION, // waiting for user to tap a block to select its section
    DRAW_PREV       // drawing new blocks assigned to the previously selected section
}