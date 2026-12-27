package com.pcstore.ui.employee.dialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;

final class EmployeeOptions {
    private static final List<String> ROLES =
            List.of("ADMIN", "SALES", "WAREHOUSE", "AFTERSALES");
    private final List<Long> ids = new ArrayList<>();

    void fill(JComboBox<String> roles, JComboBox<String> stores,
              List<Map<String,Object>> rows, String role, long storeId) {
        roles.setModel(new DefaultComboBoxModel<>(new String[]{
            "Quản trị viên", "Bán hàng", "Kho", "Hậu mãi"}));
        roles.setSelectedIndex(ROLES.indexOf(role));
        ids.clear();
        stores.removeAllItems();
        for (var row : rows) {
            ids.add(((Number)row.get("store_id")).longValue());
            stores.addItem(row.get("store_code") + " - " + row.get("store_name"));
        }
        stores.setSelectedIndex(ids.indexOf(storeId));
    }

    String role(JComboBox<String> box) {
        int i = box.getSelectedIndex();
        return i < 0 ? "" : ROLES.get(i);
    }

    long store(JComboBox<String> box) {
        int i = box.getSelectedIndex();
        return i < 0 ? -1L : ids.get(i);
    }
}
