package xyz.hellocraft.login_simulation;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.util.AttributeSet;
import android.webkit.WebView;
import android.widget.FrameLayout;

/** Local, non-interactive artwork. The XML gradient also serves low-memory devices. */
public final class GlassBackdrop extends FrameLayout {
    public GlassBackdrop(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ActivityManager manager = getContext().getSystemService(ActivityManager.class);
        if (!isInEditMode() && !manager.isLowRamDevice() && isHardwareAccelerated()) {
            post(this::showArtwork);
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void showArtwork() {
        if (!isAttachedToWindow() || getChildCount() != 0) return;
        WebView surface = new WebView(getContext());
        surface.setFocusable(false);
        surface.setClickable(false);
        surface.setBackgroundColor(0);
        surface.getSettings().setBlockNetworkLoads(true);
        surface.getSettings().setAllowFileAccess(false);
        surface.getSettings().setAllowContentAccess(false);
        surface.getSettings().setJavaScriptEnabled(true);
        addView(surface, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        surface.loadUrl("file:///android_asset/summer.html");
    }

    @Override
    protected void onDetachedFromWindow() {
        WebView surface = (WebView) getChildAt(0);
        if (surface != null) {
            removeView(surface);
            surface.destroy();
        }
        super.onDetachedFromWindow();
    }
}
