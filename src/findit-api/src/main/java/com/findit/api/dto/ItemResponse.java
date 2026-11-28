package com.findit.api.dto;

import com.findit.api.entity.FoundItem;
import com.findit.api.entity.ItemStatus;
import com.findit.api.entity.LostItem;
import java.time.LocalDate;

public class ItemResponse {

    private Integer id;
    private String name;
    private String description;
    private String location;
    private String category;
    private LocalDate date;
    private String imagePath;
    private ItemStatus status;
    private Integer reportedById;
    private String reportedByName;
    private String reportedByPhone;
    private String type; // "LOST" or "FOUND"

    public ItemResponse() {}

    public static ItemResponse fromLostItem(LostItem item) {
        ItemResponse r = new ItemResponse();
        r.id = item.getId();
        r.name = item.getName();
        r.description = item.getDescription();
        r.location = item.getLocation();
        r.category = item.getCategory() != null ? item.getCategory().getName() : "OTHER";
        r.date = item.getDate();
        r.imagePath = item.getImagePath();
        r.status = item.getStatus();
        if (item.getUser() != null) {
            r.reportedById = item.getUser().getId();
            r.reportedByName = item.getUser().getName();
            r.reportedByPhone = item.getUser().getPhone();
        }
        r.type = "LOST";
        return r;
    }

    public static ItemResponse fromFoundItem(FoundItem item) {
        ItemResponse r = new ItemResponse();
        r.id = item.getId();
        r.name = item.getName();
        r.description = item.getDescription();
        r.location = item.getLocation();
        r.category = item.getCategory() != null ? item.getCategory().getName() : "OTHER";
        r.date = item.getDate();
        r.imagePath = item.getImagePath();
        r.status = item.getStatus();
        if (item.getUser() != null) {
            r.reportedById = item.getUser().getId();
            r.reportedByName = item.getUser().getName();
            r.reportedByPhone = item.getUser().getPhone();
        }
        r.type = "FOUND";
        return r;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public ItemStatus getStatus() { return status; }
    public void setStatus(ItemStatus status) { this.status = status; }
    public Integer getReportedById() { return reportedById; }
    public void setReportedById(Integer reportedById) { this.reportedById = reportedById; }
    public String getReportedByName() { return reportedByName; }
    public void setReportedByName(String reportedByName) { this.reportedByName = reportedByName; }
    public String getReportedByPhone() { return reportedByPhone; }
    public void setReportedByPhone(String reportedByPhone) { this.reportedByPhone = reportedByPhone; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
