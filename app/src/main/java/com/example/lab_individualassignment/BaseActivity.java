package com.example.lab_individualassignment;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * On recent Android (edge-to-edge enforced) page content can sit under the title bar and the
 * navigation bar; on older versions it does not. This adds padding only where it is really needed.
 */
public abstract class BaseActivity extends AppCompatActivity {
    private int sideLeft, sideRight, bottom;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        final ViewGroup contentFrame = findViewById(android.R.id.content);
        final View root = contentFrame.getChildAt(0);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            sideLeft = bars.left;
            sideRight = bars.right;
            bottom = bars.bottom;
            applyPadding(contentFrame, root);
            return insets;
        });

        View.OnLayoutChangeListener relayout =
                (b, l, t, r, bt, ol, ot, or, obt) -> applyPadding(contentFrame, root);
        contentFrame.addOnLayoutChangeListener(relayout);
        View bar = findViewById(androidx.appcompat.R.id.action_bar_container);
        if (bar != null) bar.addOnLayoutChangeListener(relayout);
    }

    private void applyPadding(View contentFrame, View root) {
        View bar = findViewById(androidx.appcompat.R.id.action_bar_container);
        int top = 0;
        if (bar != null && bar.getHeight() > 0) {
            int[] loc = new int[2];
            contentFrame.getLocationInWindow(loc);
            // Only the part of the title bar that actually covers the content.
            top = Math.max(0, bar.getBottom() - loc[1]);
        }
        // Same for the navigation bar: only if the content reaches under it.
        int bottomPad = 0;
        if (bottom > 0 && contentFrame.getHeight() > 0) {
            int[] loc = new int[2];
            contentFrame.getLocationInWindow(loc);
            int screenH = getResources().getDisplayMetrics().heightPixels;
            int contentBottom = loc[1] + contentFrame.getHeight();
            bottomPad = Math.max(0, Math.min(bottom, contentBottom - (screenH - bottom)));
        }
        if (root.getPaddingTop() != top || root.getPaddingBottom() != bottomPad
                || root.getPaddingLeft() != sideLeft || root.getPaddingRight() != sideRight) {
            root.setPadding(sideLeft, top, sideRight, bottomPad);
        }
    }

    protected boolean upNavigation() {
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
