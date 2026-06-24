package com.suppliestracker.offlineapp.model;

import android.text.TextUtils;

import com.suppliestracker.offlineapp.data.SupplyItem;

public class SupplyItemFilter {
    private String type;
    private String subType;

    public boolean matches(SupplyItem item) {
        if (item == null) {
            return false;
        }
        if (type != null && !type.equals(item.getType())) {
            return false;
        }
        if (subType != null && !subType.equals(item.getSubType())) {
            return false;
        }
        return true;
    }

    public boolean isEmpty() {
        return TextUtils.isEmpty(type) && TextUtils.isEmpty(subType);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = TextUtils.isEmpty(type) ? null : type;
    }

    public String getSubType() {
        return subType;
    }

    public void setSubType(String subType) {
        this.subType = TextUtils.isEmpty(subType) ? null : subType;
    }
}
