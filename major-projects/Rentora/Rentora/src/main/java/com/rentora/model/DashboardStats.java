package com.rentora.model;

public class DashboardStats {
    private int totalUsers;
    private int pendingOwners;
    private int totalEquipment;
    private int pendingEquipment;
    private int activeCategories;
    private int totalBookings;
    private int activeBookings;
    private int openDisputes;
    private int pendingInspections;

    public int getTotalUsers() { return totalUsers; }
    public void setTotalUsers(int totalUsers) { this.totalUsers = totalUsers; }

    public int getPendingOwners() { return pendingOwners; }
    public void setPendingOwners(int pendingOwners) { this.pendingOwners = pendingOwners; }

    public int getTotalEquipment() { return totalEquipment; }
    public void setTotalEquipment(int totalEquipment) { this.totalEquipment = totalEquipment; }

    public int getPendingEquipment() { return pendingEquipment; }
    public void setPendingEquipment(int pendingEquipment) { this.pendingEquipment = pendingEquipment; }

    public int getActiveCategories() { return activeCategories; }
    public void setActiveCategories(int activeCategories) { this.activeCategories = activeCategories; }

    public int getTotalBookings() { return totalBookings; }
    public void setTotalBookings(int totalBookings) { this.totalBookings = totalBookings; }

    public int getActiveBookings() { return activeBookings; }
    public void setActiveBookings(int activeBookings) { this.activeBookings = activeBookings; }

    public int getOpenDisputes() { return openDisputes; }
    public void setOpenDisputes(int openDisputes) { this.openDisputes = openDisputes; }

    public int getPendingInspections() { return pendingInspections; }
    public void setPendingInspections(int pendingInspections) { this.pendingInspections = pendingInspections; }
}
