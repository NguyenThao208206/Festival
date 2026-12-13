package com.group3.fesnews.db;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.group3.fesnews.model.Address;
import com.group3.fesnews.model.CategoryEnum;
import com.group3.fesnews.model.FesActivity;
import com.group3.fesnews.model.Festival;
import com.group3.fesnews.model.FilterCriteria;
import com.group3.fesnews.model.Location;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FirebaseFesRepo implements FestivalRepository {
    private static final String COLLECTION_FESTIVALS = "festivals";
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    public void getFestivals(FilterCriteria crit, Callback<List<Festival>> callback) {
        db.collection(COLLECTION_FESTIVALS)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Festival> results = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Festival fes = doc.toObject(Festival.class);
                        if (fes != null) {
                            if (fes.getId() == null || fes.getId().isEmpty()) {
                                fes.setId(doc.getId());
                            }
                            if (matchesCriteria(fes, crit)) {
                                results.add(fes);
                            }
                        }
                    }
                    // Seed default Vietnamese festivals if Firestore collection is empty
                    if (results.isEmpty() && isDefaultFilter(crit) && querySnapshot.isEmpty()) {
                        List<Festival> seeds = createSeedFestivals();
                        for (Festival seed : seeds) {
                            db.collection(COLLECTION_FESTIVALS).document(seed.getId()).set(seed);
                        }
                        callback.onSuccess(seeds);
                        return;
                    }
                    callback.onSuccess(results);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getFestivalById(String id, Callback<Festival> callback) {
        db.collection(COLLECTION_FESTIVALS).document(id)
                .get()
                .addOnSuccessListener(doc -> {
                    Festival fes = doc.toObject(Festival.class);
                    if (fes != null) {
                        if (fes.getId() == null) fes.setId(doc.getId());
                        callback.onSuccess(fes);
                    } else {
                        callback.onError(new Exception("Không tìm thấy thông tin lễ hội."));
                    }
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getRelatedFestivals(Festival festival, Callback<List<Festival>> callback) {
        String cat = festival.getCat() != null ? festival.getCat().name() : CategoryEnum.TRADITIONAL.name();
        String prov = (festival.getLocation() != null && festival.getLocation().getAddress() != null)
                ? festival.getLocation().getAddress().getProvince() : null;
        Map<String, Festival> merged = new LinkedHashMap<>();

        db.collection(COLLECTION_FESTIVALS)
                .whereEqualTo("cat", cat)
                .limit(6)
                .get()
                .addOnSuccessListener(byCat -> {
                    collectRelated(byCat.getDocuments(), festival, merged);
                    if (prov == null || prov.trim().isEmpty()) {
                        callback.onSuccess(new ArrayList<>(merged.values()));
                        return;
                    }
                    // local area fes
                    db.collection(COLLECTION_FESTIVALS)
                            .whereEqualTo("location.address.province", prov)
                            .limit(6)
                            .get()
                            .addOnSuccessListener(byProv -> {
                                collectRelated(byProv.getDocuments(), festival, merged);
                                callback.onSuccess(new ArrayList<>(merged.values()));
                            })
                            .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>(merged.values())));
                })
                .addOnFailureListener(callback::onError);
    }

    private void collectRelated(List<DocumentSnapshot> docs, Festival self, Map<String, Festival> out) {
        for (DocumentSnapshot doc : docs) {
            if (doc.getId().equals(self.getId())) continue;
            Festival item = doc.toObject(Festival.class);
            if (item != null) {
                item.setId(doc.getId());
                out.put(doc.getId(), item);
            }
        }
    }

    @Override
    public void addFestival(Festival festival, Callback<Void> callback) {
        String docId = (festival.getId() == null || festival.getId().isEmpty())
                ? db.collection(COLLECTION_FESTIVALS).document().getId()
                : festival.getId();
        festival.setId(docId);
        festival.setUpdatedAt(System.currentTimeMillis());

        db.collection(COLLECTION_FESTIVALS).document(docId)
                .set(festival)
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    @Override
    public void updateFestival(Festival festival, Callback<Void> callback) {
        festival.setUpdatedAt(System.currentTimeMillis());
        db.collection(COLLECTION_FESTIVALS).document(festival.getId())
                .set(festival)
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    @Override
    public void deleteFestival(String id, Callback<Void> callback) {
        db.collection(COLLECTION_FESTIVALS).document(id)
                .delete()
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    private boolean isDefaultFilter(FilterCriteria crit) {
        if (crit == null) return true;
        return (crit.getKeyword() == null || crit.getKeyword().isEmpty())
                && crit.getCategory() == null
                && (crit.getProvince() == null || crit.getProvince().isEmpty());
    }

    private boolean matchesCriteria(Festival fes, FilterCriteria crit) {
        if (crit == null) return true;
        if (crit.getCategory() != null && fes.getCat() != crit.getCategory()) {
            return false;
        }
        if (crit.getProvince() != null && !crit.getProvince().trim().isEmpty()) {
            String prov = (fes.getLocation() != null && fes.getLocation().getAddress() != null)
                    ? fes.getLocation().getAddress().getProvince() : "";
            if (prov == null || !prov.toLowerCase(Locale.ROOT).contains(crit.getProvince().toLowerCase(Locale.ROOT))) {
                return false;
            }
        }
        if (crit.getKeyword() != null && !crit.getKeyword().trim().isEmpty()) {
            String kw = crit.getKeyword().toLowerCase(Locale.ROOT).trim();
            String name = fes.getName() != null ? fes.getName().toLowerCase(Locale.ROOT) : "";
            String desc = fes.getDescription() != null ? fes.getDescription().toLowerCase(Locale.ROOT) : "";
            String prov = (fes.getLocation() != null && fes.getLocation().getAddress() != null && fes.getLocation().getAddress().getProvince() != null)
                    ? fes.getLocation().getAddress().getProvince().toLowerCase(Locale.ROOT) : "";
            if (!name.contains(kw) && !desc.contains(kw) && !prov.contains(kw)) {
                return false;
            }
        }
        return true;
    }

    private List<FesActivity> seedActivities(long start, String... names) {
        List<FesActivity> list = new ArrayList<>();
        long hour = 3600000L;
        for (int i = 0; i < names.length; i++) {
            long t = start + i * 86400000L;
            list.add(new FesActivity("act_" + i + "_" + start, names[i], "", t, t + 3 * hour));
        }
        return list;
    }

    private List<Festival> createSeedFestivals() {
        List<Festival> list = new ArrayList<>();
        long now = System.currentTimeMillis();
        list.add(new Festival(
                "fes_den_hung_2026",
                "Lễ hội Đền Hùng - Giỗ Tổ Hùng Vương",
                CategoryEnum.TRADITIONAL,
                now + 86400000L * 5,
                now + 86400000L * 10,
                "Lễ hội truyền thống cấp quốc gia tưởng nhớ công lao dựng nước của các Vua Hùng tại Khu di tích lịch sử Đền Hùng, Phú Thọ.",
                "https://images.unsplash.com/photo-1528127269322-539801943592?w=800",
                seedActivities(now + 86400000L * 5, "Lễ dâng hương", "Lễ rước kiệu", "Hội thi hát Xoan"),
                now,
                new Location(21.3665, 105.3235, "Đền Hùng, Phú Thọ", new Address("", "", "Hy Cương", "Việt Trì", "Phú Thọ"))
        ));
        list.add(new Festival(
                "fes_hoa_dalat_2026",
                "Festival Hoa Đà Lạt Lần thứ XI",
                CategoryEnum.TOURISM,
                now + 86400000L * 2,
                now + 86400000L * 9,
                "Sự kiện văn hóa du lịch đặc sắc tôn vinh nghề trồng hoa Đà Lạt với không gian hoa quanh hồ Xuân Hương và diễu hành nghệ thuật.",
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800",
                seedActivities(now + 86400000L * 2, "Lễ khai mạc", "Triển lãm hoa", "Diễu hành xe hoa"),
                now,
                new Location(11.9404, 108.4583, "Quảng trường Lâm Viên", new Address("", "", "Phường 10", "Đà Lạt", "Lâm Đồng"))
        ));
        list.add(new Festival(
                "fes_phao_hoa_danang_2026",
                "Lễ hội Pháo hoa Quốc tế Đà Nẵng (DIFF)",
                CategoryEnum.MUSIC,
                now + 86400000L * 15,
                now + 86400000L * 30,
                "Những màn trình diễn pháo hoa nghệ thuật kết hợp âm nhạc đỉnh cao bên bờ sông Hàn thơ mộng.",
                "https://images.unsplash.com/photo-1498931299472-f7a63a5a1cfa?w=800",
                seedActivities(now + 86400000L * 15, "Lễ khai mạc", "Đêm pháo hoa", "Lễ bế mạc"),
                now,
                new Location(16.0718, 108.2240, "Sông Hàn, Đà Nẵng", new Address("", "", "Hải Châu", "Hải Châu", "Đà Nẵng"))
        ));
        return list;
    }
}
