package com.group3.fesnews.controller;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import java.util.Locale;

public class MapApiHandler {
    public void openDirections(Context context, double lat, double longt, String label) {
        if (context == null) return;
        String encodedLabel = Uri.encode(label != null ? label : "Địa điểm lễ hội");
        Uri geoUri = (lat != 0.0 || longt != 0.0)
                ? Uri.parse(String.format(Locale.US, "geo:%f,%f?q=%f,%f(%s)", lat, longt, lat, longt, encodedLabel))
                : Uri.parse("geo:0,0?q=" + encodedLabel);

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(mapIntent);
        } else {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=" + encodedLabel));
            context.startActivity(browserIntent);
        }
    }
}