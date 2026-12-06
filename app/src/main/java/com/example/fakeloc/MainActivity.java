package com.example.fakeloc;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

@SuppressWarnings("deprecation")
public class MainActivity extends Activity {

    @SuppressWarnings("WorldReadableFiles")
    private SharedPreferences prefs() {
        try {
            return getSharedPreferences("settings", Context.MODE_WORLD_READABLE);
        } catch (SecurityException e) {
            return getSharedPreferences("settings", Context.MODE_PRIVATE);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final SharedPreferences sp = prefs();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad * 2, pad, pad);

        TextView title = new TextView(this);
        title.setText("FakeLoc");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        final Switch enabled = new Switch(this);
        enabled.setText("تفعيل الموقع المزيّف");
        enabled.setChecked(sp.getBoolean("enabled", false));
        root.addView(enabled);

        final EditText lat = new EditText(this);
        lat.setHint("Latitude  مثال: 32.8872");
        lat.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
                | InputType.TYPE_NUMBER_FLAG_SIGNED);
        lat.setText(sp.getString("lat", ""));
        root.addView(lat);

        final EditText lng = new EditText(this);
        lng.setHint("Longitude  مثال: 13.1913");
        lng.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
                | InputType.TYPE_NUMBER_FLAG_SIGNED);
        lng.setText(sp.getString("lng", ""));
        root.addView(lng);

        final Switch hide = new Switch(this);
        hide.setText("تعمية بيانات الواي فاي وأبراج الشبكة");
        hide.setChecked(sp.getBoolean("hide_network", true));
        root.addView(hide);

        Button save = new Button(this);
        save.setText("حفظ");
        save.setOnClickListener(v -> {
            String la = lat.getText().toString().trim();
            String lo = lng.getText().toString().trim();
            try {
                double a = Double.parseDouble(la);
                double b = Double.parseDouble(lo);
                if (a < -90 || a > 90 || b < -180 || b > 180) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "إحداثيات غير صحيحة", Toast.LENGTH_SHORT).show();
                return;
            }
            sp.edit()
                    .putBoolean("enabled", enabled.isChecked())
                    .putString("lat", la)
                    .putString("lng", lo)
                    .putBoolean("hide_network", hide.isChecked())
                    .apply();
            Toast.makeText(this, "تم الحفظ. أعد تشغيل التطبيقات المستهدفة", Toast.LENGTH_LONG).show();
        });
        root.addView(save);

        setContentView(root);
    }
}
