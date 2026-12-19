package com.fongmi.android.tv.ui.helper;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.fongmi.android.tv.theme.ThemeController;
import com.fongmi.android.tv.theme.ThemeTokens;
import com.google.android.material.checkbox.MaterialCheckBox;

/** Applies the active semantic palette to the TV site selector's programmatic states. */
public final class SiteDialogTheme {

    private SiteDialogTheme() {
    }

    public static void applyShell(View root, TextView keyword, ImageView... actions) {
        ThemeTokens tokens = ThemeController.current();
        if (root != null) root.setBackground(shell(root.getContext(), tokens));
        if (keyword != null) {
            keyword.setTextColor(tokens.colorOnSurface());
            keyword.setHintTextColor(tokens.colorOnSurfaceVariant());
            keyword.setBackground(input(keyword.getContext(), tokens));
        }
        if (actions != null) for (ImageView action : actions) applyAction(action);
    }

    public static void applySiteItem(View root, TextView text, MaterialCheckBox check) {
        ThemeTokens tokens = ThemeController.current();
        if (root != null) root.setBackground(siteItem(root.getContext()));
        if (text != null) text.setTextColor(textColors(tokens));
        if (check != null) check.setButtonTintList(checkColors());
    }

    public static void updateSiteText(TextView text, boolean focused, boolean selected) {
        if (text != null) text.setTextColor(selected ? 0xFFFFEB3B : 0xFFFFFFFF);
    }

    public static void applyAction(ImageView action) {
        if (action == null) return;
        ThemeTokens tokens = ThemeController.current();
        action.setImageTintList(actionColors(tokens));
        action.setBackground(actionBackground(action.getContext(), tokens));
    }

    private static GradientDrawable shell(Context context, ThemeTokens tokens) {
        // 面板是浮在暗化背景上的独立层，需要一条可见的轮廓把它和背景分开；
        // 全屏时代面板边缘就是屏幕边缘，0 描边看不出来，收窄成浮层后必须补回来。
        return rounded(context, tokens.colorSurfaceContainer(), tokens.colorOutlineVariant(), 22, 1);
    }

    private static StateListDrawable input(Context context, ThemeTokens tokens) {
        StateListDrawable result = new StateListDrawable();
        result.addState(new int[]{android.R.attr.state_focused}, rounded(context, tokens.colorPrimaryContainer(), tokens.colorPrimary(), 12, 1));
        result.addState(new int[]{}, rounded(context, tokens.colorSurfaceContainerHigh(), tokens.colorOutline(), 12, 1));
        return result;
    }

    private static StateListDrawable siteItem(Context context) {
        StateListDrawable result = new StateListDrawable();
        result.addState(new int[]{android.R.attr.state_focused}, rounded(context, 0xFF2196F3, 0, 4, 0));
        result.addState(new int[]{}, rounded(context, 0xFF757575, 0, 4, 0));
        return result;
    }

    private static StateListDrawable actionBackground(Context context, ThemeTokens tokens) {
        StateListDrawable result = new StateListDrawable();
        result.addState(new int[]{android.R.attr.state_focused}, rounded(context, tokens.colorPrimaryContainer(), tokens.colorPrimary(), 12, 2));
        result.addState(new int[]{android.R.attr.state_selected}, rounded(context, tokens.colorPrimaryContainer(), tokens.colorPrimary(), 12, 2));
        result.addState(new int[]{}, rounded(context, tokens.colorSurfaceContainer(), tokens.colorOutline(), 12, 1));
        return result;
    }

    private static ColorStateList textColors(ThemeTokens tokens) {
        return new ColorStateList(
                new int[][]{
                        {android.R.attr.state_focused},
                        {android.R.attr.state_selected},
                        {},
                },
                new int[]{tokens.colorOnPrimary(), tokens.colorPrimary(), tokens.colorOnSurface()});
    }

    private static ColorStateList checkColors() {
        return new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{0xFFFFEB3B, 0xFFFFFFFF});
    }

    private static ColorStateList actionColors(ThemeTokens tokens) {
        return new ColorStateList(
                new int[][]{
                        {android.R.attr.state_focused},
                        {android.R.attr.state_selected},
                        {},
                },
                new int[]{tokens.colorPrimary(), tokens.colorPrimary(), tokens.colorOnSurfaceVariant()});
    }

    private static GradientDrawable rounded(Context context, int fill, int stroke, int radiusDp, int strokeDp) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fill);
        drawable.setCornerRadius(radiusDp * density);
        if (strokeDp > 0) drawable.setStroke(Math.max(1, Math.round(strokeDp * density)), stroke);
        return drawable;
    }
}
