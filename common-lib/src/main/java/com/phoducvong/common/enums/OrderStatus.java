package com.phoducvong.common.enums;

public enum OrderStatus {
    CHO_THANH_TOAN,
    CHO_XAC_NHAN,
    DA_XAC_NHAN,
    DANG_CHE_BIEN,
    DANG_GIAO,
    SAN_SANG_LAY,
    DANG_PHUC_VU,
    HOAN_THANH,
    DA_HUY;

    /**
     * SRS v1.3 (Section 2.4 & UC-11): Customer can self-cancel only while
     * the order is awaiting payment or awaiting store confirmation.
     */
    public boolean isCustomerCancellable() {
        return this == CHO_THANH_TOAN || this == CHO_XAC_NHAN;
    }

    public boolean isTerminal() {
        return this == HOAN_THANH || this == DA_HUY;
    }
}
