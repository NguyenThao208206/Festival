package com.group3.fesnews.controller;

import android.util.Xml;
import com.group3.fesnews.model.News;
import org.xmlpull.v1.XmlPullParser;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RssParser {
    private static final Pattern IMG_SRC = Pattern.compile("<img[^>]+src\\s*=\\s*[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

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
                String title = "", link = "", description = "", imageUrl = "";
                int eventType = parser.getEventType();

                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG) {
                        String tag = parser.getName();
                        if ("item".equalsIgnoreCase(tag)) {
                            insideItem = true;
                            title = "";
                            link = "";
                            description = "";
                            imageUrl = "";
                        } else if (insideItem) {
                            if ("title".equalsIgnoreCase(tag)) {
                                title = parser.nextText().trim();
                            } else if ("link".equalsIgnoreCase(tag)) {
                                link = parser.nextText().trim();
                            } else if ("description".equalsIgnoreCase(tag)) {
                                String raw = parser.nextText();
                                if (imageUrl.isEmpty()) imageUrl = extractImage(raw);
                                description = raw.replaceAll("<[^>]*>", "").trim();
                            } else if ("enclosure".equalsIgnoreCase(tag) || "media:content".equalsIgnoreCase(tag)) {
                                String u = parser.getAttributeValue(null, "url");
                                if (u != null && !u.isEmpty() && imageUrl.isEmpty()) imageUrl = u;
                            }
                        }
                    } else if (eventType == XmlPullParser.END_TAG && "item".equalsIgnoreCase(parser.getName())) {
                        insideItem = false;
                        if (!title.isEmpty()) {
                            newsList.add(new News(
                                    stableId(link.isEmpty() ? title : link),
                                    "",
                                    title,
                                    description,
                                    link,
                                    imageUrl,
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

        // Fallback sample RSS items if offline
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

    private String extractImage(String html) {
        if (html == null) return "";
        Matcher m = IMG_SRC.matcher(html);
        return m.find() ? m.group(1) : "";
    }

    // Stable id
    private String stableId(String seed) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] d = md.digest(seed.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder("rss_");
            for (int i = 0; i < 10; i++) sb.append(String.format("%02x", d[i]));
            return sb.toString();
        } catch (Exception e) {
            return "rss_" + Integer.toHexString(seed.hashCode());
        }
    }
}
