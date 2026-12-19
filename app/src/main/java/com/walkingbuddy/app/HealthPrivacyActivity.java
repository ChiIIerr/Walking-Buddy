package com.walkingbuddy.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;
import com.walkingbuddy.app.AppColors;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/* loaded from: classes.dex */
public final class HealthPrivacyActivity extends Activity {
    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        AppColors.Palette palette = AppColors.get(this, StateStore.get(this).read().appearance);
        setTheme(palette.dark ? R.style.AppThemeDark : R.style.AppTheme);
        super.onCreate(bundle);
        TextView textView = new TextView(this);
        textView.setPadding(32, 48, 32, 48);
        textView.setTextSize(16.0f);
        textView.setTextIsSelectable(true);
        textView.setTextColor(palette.ink);
        try {
            InputStream inputStreamOpen = getAssets().open("privacy.txt");
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bArr = new byte[4096];
                while (true) {
                    int i = inputStreamOpen.read(bArr);
                    if (i == -1) {
                        break;
                    } else {
                        byteArrayOutputStream.write(bArr, 0, i);
                    }
                }
                textView.setText(new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8));
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
            } finally {
            }
        } catch (IOException unused) {
            textView.setText("Walking Buddy reads only step totals from Health Connect with your permission. They stay on this phone and power goals, your buddy's health, and the widget. You can revoke access in Health Connect at any time.");
        }
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(palette.background);
        scrollView.addView(textView);
        setContentView(scrollView);
    }
}
