package org.example.customerfeedback.enums;

/**
 * Rolurile utilizatorilor în sistem.
 */
public enum UserRole {
    ADMIN("Administrator", true, true, true),
    AGENT("Agent", false, true, false),
    MANAGER("Manager", true, true, true),
    ANALIST("Analist", true, false, true);

    private final String displayName;
    private final boolean canViewReports;
    private final boolean canManageTickets;
    private final boolean canConfigureSystem;

    UserRole(String displayName, boolean canViewReports, 
             boolean canManageTickets, boolean canConfigureSystem) {
        this.displayName = displayName;
        this.canViewReports = canViewReports;
        this.canManageTickets = canManageTickets;
        this.canConfigureSystem = canConfigureSystem;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canViewReports() {
        return canViewReports;
    }

    public boolean canManageTickets() {
        return canManageTickets;
    }

    public boolean canConfigureSystem() {
        return canConfigureSystem;
    }
}
