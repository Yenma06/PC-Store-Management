/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pcstore.ui;

import java.awt.Component;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;

public final class UiTask {
    private UiTask() {}

    public static <T> void run(Component parent, AbstractButton button,
            Callable<T> job, Consumer<T> success) {
        start(parent, button, job, success, true);
    }

    public static <T> void load(AbstractButton button, Callable<T> job, Consumer<T> success) {
        start(button, button, job, success, false);
    }

    private static <T> void start(Component parent, AbstractButton button,
            Callable<T> job, Consumer<T> success, boolean retryOnError) {
        if (!button.isEnabled()) return;
        button.setEnabled(false);
        new SwingWorker<T, Void>() {
            protected T doInBackground() throws Exception { return job.call(); }
            protected void done() {
                if (retryOnError) button.setEnabled(true);
                try {
                    T value = get();
                    button.setEnabled(true);
                    if (parent.isDisplayable()) success.accept(value);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = cause instanceof IllegalArgumentException
                            || cause instanceof SecurityException
                            ? cause.getMessage()
                            : "Không thực hiện được. Kiểm tra kết nối, quyền và dữ liệu.";
                    if (parent.isDisplayable()) JOptionPane.showMessageDialog(
                            parent, msg, "Thông báo", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }
}
