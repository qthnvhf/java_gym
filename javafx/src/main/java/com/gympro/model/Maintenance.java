package com.gympro.model;

/**
 * Một lần bảo trì / sửa chữa của một thiết bị.
 * Tương ứng 1 dòng trong bảng equipment_maintenance (quan hệ 1:N với equipment).
 */
public class Maintenance {
    private int id;
    private int equipmentId;
    private String equipmentName;
    private String maintenanceDate;
    private String type;          // routine | repair | inspection
    private String technician;
    private long cost;
    private String description;
    private String nextDueDate;
    private String statusAfter;   // good | maintenance | broken

    public Maintenance(int id, int equipmentId, String equipmentName, String maintenanceDate,
                       String type, String technician, long cost, String description,
                       String nextDueDate, String statusAfter) {
        this.id = id;
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.maintenanceDate = maintenanceDate;
        this.type = type;
        this.technician = technician;
        this.cost = cost;
        this.description = description;
        this.nextDueDate = nextDueDate;
        this.statusAfter = statusAfter;
    }

    public int getId() { return id; }
    public int getEquipmentId() { return equipmentId; }
    public String getEquipmentName() { return equipmentName; }
    public String getMaintenanceDate() { return maintenanceDate; }
    public String getType() { return type; }
    public String getTechnician() { return technician; }
    public long getCost() { return cost; }
    public String getDescription() { return description; }
    public String getNextDueDate() { return nextDueDate; }
    public String getStatusAfter() { return statusAfter; }

    /** Nhãn tiếng Việt cho loại bảo trì. */
    public String getTypeLabel() {
        return switch (type) {
            case "repair" -> "Sửa chữa";
            case "inspection" -> "Kiểm tra";
            default -> "Định kỳ";
        };
    }
}
