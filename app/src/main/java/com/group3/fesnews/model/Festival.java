package com.group3.fesnews.model;

import java.util.ArrayList;
import java.util.List;

public class Festival {
    private String id;
    private String name;
    private CategoryEnum cat;
    private long startDate;
    private long endDate;
    private String description;
    private String imageUrl;
    private List<FesActivity> activities;
    private long updatedAt;
    private Location location;

    public Festival() {
        this.activities = new ArrayList<>();
    }

    public Festival(String id, String name, CategoryEnum cat, long startDate,
                    long endDate, String description, String imageUrl,
                    List<FesActivity> activities, long updatedAt, Location location) {
        this.id = id;
        this.name = name;
        this.cat = cat;
        this.startDate = startDate;
        this.endDate = endDate;
        this.description = description;
        this.imageUrl = imageUrl;
        this.activities = activities != null ? activities : new ArrayList<>();
        this.updatedAt = updatedAt;
        this.location = location;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public CategoryEnum getCat() { return cat; }
    public void setCat(CategoryEnum cat) { this.cat = cat; }

    public long getStartDate() { return startDate; }
    public void setStartDate(long startDate) { this.startDate = startDate; }

    public long getEndDate() { return endDate; }
    public void setEndDate(long endDate) { this.endDate = endDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public List<FesActivity> getActivities() {
        if (activities == null) activities = new ArrayList<>();
        return activities;
    }
    public void setActivities(List<FesActivity> activities) { this.activities = activities; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    public boolean isGoingOn() {
        long now = System.currentTimeMillis();
        return startDate <= now && now <= endDate;
    }

    public boolean isUpComing() {
        return startDate > System.currentTimeMillis();
    }
}