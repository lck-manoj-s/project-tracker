package com.manoj.tasksmr.enums;

/**
 * Products that MRs belong to.
 *
 * To add a product: add one constant here with its display name and pill color.
 * Everything else reads from this list — the MR tabs, product dropdowns, filters,
 * dashboard breakdowns, and pill colors. Payroll and Books have their own MR tabs
 * (see MrController.TABBED_PRODUCTS); every other product appears in the "Other MRs" tab.
 *
 * pillClass must be one of the pill-* classes defined in css/lists.css.
 * The enum is stored as a string column, so a new constant needs no DB migration.
 */
public enum Product {
    PAYROLL("Payroll", "pill-green"),
    BOOKS("Books", "pill-purple"),
    SPEND("Spend", "pill-pink"),
    CALCULATOR("Calculator", "pill-amber"),
    I18N("I18N", "pill-teal"),
    ZERP_ENTITY_META("ZERP EM", "pill-blue"),
    EDITION_MATRIX("Edition Matrix", "pill-coral"),
	DATA_DICTIONARY("ZB DD", "pill-brown");

    private final String displayName;
    private final String pillClass;

    Product(String displayName, String pillClass) {
        this.displayName = displayName;
        this.pillClass = pillClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Pill color class (from css/lists.css) used to render this product everywhere in the UI. */
    public String getPillClass() {
        return pillClass;
    }
}
