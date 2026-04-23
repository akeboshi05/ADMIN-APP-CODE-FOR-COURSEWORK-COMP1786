package com.example.expensetrackeradmin;

public class Project {
    private String id;
    private String name;
    private String desc;
    private String start;
    private String end;
    private String manager;
    private String status;
    private String budget;
    private String special;
    private String priority;

    // 🟢 Constructor RỖNG: Bắt buộc phải có để Firebase hoạt động
    public Project() {
    }

    // Constructor đầy đủ để dùng trong App và SQLite
    public Project(String id, String name, String desc, String start, String end, String manager, String status, String budget, String special, String priority) {
        this.id = id;
        this.name = name;
        this.desc = desc;
        this.start = start;
        this.end = end;
        this.manager = manager;
        this.status = status;
        this.budget = budget;
        this.special = special;
        this.priority = priority;
    }

    // Các hàm Getters để Firebase lấy dữ liệu đẩy lên Cloud
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDesc() { return desc; }
    public String getStart() { return start; }
    public String getEnd() { return end; }
    public String getManager() { return manager; }
    public String getStatus() { return status; }
    public String getBudget() { return budget; }
    public String getSpecial() { return special; }
    public String getPriority() { return priority; }

    // Các hàm Setters (Firebase cũng cần dùng khi tải dữ liệu về)
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDesc(String desc) { this.desc = desc; }
    public void setStart(String start) { this.start = start; }
    public void setEnd(String end) { this.end = end; }
    public void setManager(String manager) { this.manager = manager; }
    public void setStatus(String status) { this.status = status; }
    public void setBudget(String budget) { this.budget = budget; }
    public void setSpecial(String special) { this.special = special; }
    public void setPriority(String priority) { this.priority = priority; }
}