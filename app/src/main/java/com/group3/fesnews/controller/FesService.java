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

    // 1. Lấy danh sách lễ hội theo điều kiện lọc
     public void getFestivals(
            FilterCriteria criteria,
            Callback<List<Festival>> callback) {

        if (criteria == null) {
            callback.onError(
                    new IllegalArgumentException(
                            "Tiêu chí tìm kiếm không được null."
                    )
            );
            return;
        }

        if (!criteria.isValidDateRange()) {
            callback.onError(
                    new IllegalArgumentException(
                            "Khoảng thời gian tìm kiếm không hợp lệ."
                    )
            );
            return;
        }

        fesRepo.getFestivals(criteria, callback);
    }

    // 2. Lấy lễ hội theo ID
    public void getFestivalById(String id, Callback<Festival> callback) {
        if (id == null || id.trim().isEmpty()) {
            callback.onError(
                    new IllegalArgumentException(
                            "Festival ID không hợp lệ"
                    )
            );
            return;
        }

        fesRepo.getFestivalById(id, callback);
    }

    // 3. Lấy danh sách lễ hội liên quan
    public void getRelatedFestivals(Festival festival,Callback<List<Festival>> callback) {
        if (festival == null) {
            callback.onError(
                    new IllegalArgumentException(
                            "Festival không được null"
                    )
            );
            return;
        }

        fesRepo.getRelatedFestivals(festival, callback);
    }

    public void addFestival(Festival festival, Callback<Void> callback) {
        if (festival == null) {
            callback.onError(
                    new IllegalArgumentException(
                            "Festival không được null"
                    )
            );
            return;
        }

        if (festival.getStartDate() > festival.getEndDate()) {
            callback.onError(
                    new IllegalArgumentException(
                            "Ngày bắt đầu không được lớn hơn ngày kết thúc"
                    )
            );
            return;
        }

        fesRepo.addFestival(festival, callback);
    }

    // 5. Cập nhật lễ hội
    public void updateFestival(Festival festival,Callback<Void> callback) {
        if (festival == null ||
                festival.getId() == null ||
                festival.getId().trim().isEmpty()) {

            callback.onError(
                    new IllegalArgumentException(
                            "Thông tin Festival không hợp lệ"
                    )
            );
            return;
        }

        if (festival.getStartDate() > festival.getEndDate()) {
            callback.onError(
                    new IllegalArgumentException(
                            "Ngày bắt đầu không được lớn hơn ngày kết thúc"
                    )
            );
            return;
        }

        fesRepo.updateFestival(festival, callback);
    }

    // 6. Xóa lễ hội
    public void deleteFestival(String id, Callback<Void> callback) {
        if (id == null || id.trim().isEmpty()) {
            callback.onError(
                    new IllegalArgumentException(
                            "Festival ID không hợp lệ"
                    )
            );
            return;
        }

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