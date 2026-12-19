package dev.sesli;

import android.Manifest;
import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.jitsi.meet.sdk.JitsiMeetActivity;
import org.jitsi.meet.sdk.JitsiMeetConferenceOptions;

import java.net.URL;

/** Iki kisilik sesli sohbet: ayni oda adini yazan herkes baglanir. Jitsi altyapisi kullanir. */
public class MainActivity extends Activity {
    private EditText room, server, name;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences sp = getSharedPreferences("s", MODE_PRIVATE);

        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(48, 96, 48, 48);
        l.setBackgroundColor(Color.parseColor("#14161a"));

        TextView t = new TextView(this);
        t.setText("Sesli Sohbet");
        t.setTextSize(28);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        l.addView(t);

        name = field(l, "Adin", sp.getString("name", ""));
        room = field(l, "Oda adi (ikiniz de ayni, tahmin edilmesi zor bir sey yazin)", sp.getString("room", ""));
        server = field(l, "Sunucu", sp.getString("server", "https://meet.jit.si"));

        Button go = new Button(this);
        go.setText("Baglan");
        go.setOnClickListener(v -> join(sp));
        l.addView(go);

        setContentView(l);
        requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
    }

    private EditText field(LinearLayout l, String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.GRAY);
        e.setSingleLine(true);
        l.addView(e);
        return e;
    }

    private void join(SharedPreferences sp) {
        String r = room.getText().toString().trim().replaceAll("[^A-Za-z0-9_-]", "");
        String s = server.getText().toString().trim();
        String n = name.getText().toString().trim();
        if (r.length() < 6) { Toast.makeText(this, "Oda adi en az 6 harf/rakam olsun", Toast.LENGTH_LONG).show(); return; }
        sp.edit().putString("room", r).putString("server", s).putString("name", n).apply();
        try {
            JitsiMeetConferenceOptions.Builder ob = new JitsiMeetConferenceOptions.Builder()
                    .setServerURL(new URL(s))
                    .setRoom(r)
                    .setAudioOnly(true)
                    .setVideoMuted(true)
                    .setWelcomePageEnabled(false)
                    .setFeatureFlag("pip.enabled", true)
                    .setFeatureFlag("invite.enabled", false)
                    .setFeatureFlag("call-integration.enabled", false);
            if (!n.isEmpty()) {
                Bundle ub = new Bundle();
                ub.putString("displayName", n);
                ob.setUserInfo(new org.jitsi.meet.sdk.JitsiMeetUserInfo(ub));
            }
            JitsiMeetActivity.launch(this, ob.build());
        } catch (Exception e) {
            Toast.makeText(this, "Sunucu adresi hatali: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
