package com.mujahid.guardian;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private GuardianStore store;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new GuardianStore(this);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }

        render();
    }

    private void render() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(34, 54, 34, 34);
        root.setBackgroundColor(Color.rgb(9, 11, 16));
        scrollView.addView(root);

        root.addView(text("Guardian", 34, true));
        root.addView(text(
                "A liquid-glass drift sentinel. It watches app switches, decides when silence "
                        + "is better, and shows one sharp sentence when you leave the work.",
                16,
                false
        ));

        EditText name = input("Name", store.name());
        EditText mission = input("Mission", store.mission());
        EditText productive = input("Productive app keywords", store.get("productive"));
        EditText distractions = input("Distraction app keywords", store.get("distractions"));
        EditText promise = input("Today's promise", store.promise());

        root.addView(name);
        root.addView(mission);
        root.addView(productive);
        root.addView(distractions);
        root.addView(promise);

        Button save = button("Save profile");
        save.setOnClickListener(view -> {
            store.save(
                    name.getText().toString(),
                    mission.getText().toString(),
                    productive.getText().toString(),
                    distractions.getText().toString(),
                    promise.getText().toString()
            );
            toast("Saved");
        });
        root.addView(save);

        Button accessibility = button("Enable Accessibility Service");
        accessibility.setOnClickListener(view ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        );
        root.addView(accessibility);

        Button overlay = button("Allow Liquid Glass Overlay");
        overlay.setOnClickListener(view -> startActivity(new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
        )));
        root.addView(overlay);

        Button preview = button("Preview Intervention");
        preview.setOnClickListener(view -> {
            GuardianHarness.Result result = GuardianHarness.evaluate(
                    this,
                    "YouTube Lecture 8",
                    "TikTok",
                    23,
                    5
            );
            OverlayNotifier.show(this, result.text);
            toast(result.text);
        });
        root.addView(preview);

        setContentView(scrollView);
    }

    private TextView text(String value, int sizeSp, boolean bold) {
        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextColor(Color.rgb(234, 253, 248));
        textView.setTextSize(sizeSp);
        textView.setPadding(0, 12, 0, 12);
        if (bold) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return textView;
    }

    private EditText input(String hint, String value) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setText(value);
        editText.setTextColor(Color.WHITE);
        editText.setHintTextColor(0x99FFFFFF);
        editText.setSingleLine(false);
        editText.setBackground(glassBackground());
        editText.setPadding(24, 16, 24, 16);
        return editText;
    }

    private Button button(String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextColor(Color.rgb(9, 11, 16));
        button.setBackgroundColor(Color.rgb(167, 243, 208));
        return button;
    }

    private Drawable glassBackground() {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0x33FFFFFF, 0x2238BDF8}
        );
        drawable.setCornerRadius(28);
        drawable.setStroke(1, 0x66FFFFFF);
        return drawable;
    }

    private void toast(String value) {
        Toast.makeText(this, value, Toast.LENGTH_LONG).show();
    }
}
