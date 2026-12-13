package com.group3.fesnews.controller;

import android.content.Context;
import android.content.Intent;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.db.FestivalRepository;
import com.group3.fesnews.model.Festival;
import com.group3.fesnews.model.FilterCriteria;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FesService {
    private final FestivalRepository fesRepo;

    public FesService(FestivalRepository fesRepo) {
        this.fesRepo = fesRepo;
    }

    public void getFestivals(FilterCriteria crit, Callback<List<Festival>> callback) {
        fesRepo.getFestivals(crit, callback);
    }

    public void getFestivalById(String id, Callback<Festival> callback) {
        fesRepo.getFestivalById(id, callback);
    }

    public void getRelatedFestivals(Festival festival, Callback<List<Festival>> callback) {
        fesRepo.getRelatedFestivals(festival, callback);
    }

    public void addFestival(Festival festival, Callback<Void> callback) {
        fesRepo.addFestival(festival, callback);
    }

    public void updateFestival(Festival festival, Callback<Void> callback) {
        fesRepo.updateFestival(festival, callback);
    }

    public void deleteFestival(String id, Callback<Void> callback) {
        fesRepo.deleteFestival(id, callback);
    }

    public void shareFestival(Context context, Festival festival) {
        if (context == null || festival == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String dateStr = sdf.format(new Date(festival.getStartDate()));
        String province = (festival.getLocation() != null && festival.getLocation().getAddress() != null)
                ? festival.getLocation().getAddress().getProvince() : "Việt Nam";

        String shareBody = "🎉 Khám phá lễ hội: " + festival.getName() + "\n"
                + "📍 Địa điểm: " + province + "\n"
                + "📅 Thời gian: " + dateStr + "\n\n"
                + (festival.getDescription() != null ? festival.getDescription() : "")
                + "\n— Chia sẻ từ ứng dụng FesNews";

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, festival.getName());
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        context.startActivity(Intent.createChooser(sendIntent, "Chia sẻ lễ hội qua"));
    }
}