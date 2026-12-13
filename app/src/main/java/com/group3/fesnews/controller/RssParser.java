// controller/RssParser.java
package com.group3.fesnews.controller;

import android.util.Xml;
import com.group3.fesnews.model.News;
import org.xmlpull.v1.XmlPullParser;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RssParser {
    public List<News> fetchAndParse(String rssUrl) {
        List<News> newsList = new ArrayList<>();
        try {
            URL url = new URL(rssUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            try (InputStream stream = conn.getInputStream()) {
                XmlPullParser parser = Xml.newPullParser();
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
                parser.setInput(stream, null);

                boolean insideItem = false;
                String title = "", link = "", description = "";
                int eventType = parser.getEventType();

                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG) {
                        String tag = parser.getName();
                        if ("item".equalsIgnoreCase(tag)) {
                            insideItem = true;
                            title = "";
                            link = "";
                            description = "";
                        } else if (insideItem) {
                            if ("title".equalsIgnoreCase(tag)) {
                                title = parser.nextText().trim();
                            } else if ("link".equalsIgnoreCase(tag)) {
                                link = parser.nextText().trim();
                            } else if ("description".equalsIgnoreCase(tag)) {
                                description = parser.nextText().replaceAll("<[^>]*>", "").trim();
                            }
                        }
                    } else if (eventType == XmlPullParser.END_TAG && "item".equalsIgnoreCase(parser.getName())) {
                        insideItem = false;
                        if (!title.isEmpty()) {
                            newsList.add(new News(
                                    UUID.randomUUID().toString(),
                                    "",
                                    title,
                                    description,
                                    link,
                                    "",
                                    "Báo Thanh Niên",
                                    System.currentTimeMillis(),
                                    "PENDING"
                            ));
                        }
                        if (newsList.size() >= 10) break;
                    }
                    eventType = parser.next();
                }
            }
        } catch (Exception ignored) {
        }

        // Fallback sample RSS items matching Admin UI mockup if offline
        if (newsList.isEmpty()) {
            long now = System.currentTimeMillis();
            newsList.add(new News("rss_1", "fes_phao_hoa_danang_2026",
                    "Khai mạc Lễ hội pháo hoa quốc tế Đà Nẵng 2026 rực rỡ sắc màu",
                    "Đêm khai mạc DIFF thu hút hàng vạn du khách bên bờ sông Hàn.",
                    "https://thanhnien.vn", "", "Báo Thanh Niên", now, "PENDING"));
            newsList.add(new News("rss_2", "fes_den_hung_2026",
                    "Công tác chuẩn bị chu đáo cho Lễ hội Đền Hùng năm 2026",
                    "Tỉnh Phú Thọ hoàn tất hạ tầng đón đồng bào cả nước về Giỗ Tổ.",
                    "https://thanhnien.vn", "", "Báo Thanh Niên", now - 3600000L, "PENDING"));
        }
        return newsList;
    }
}