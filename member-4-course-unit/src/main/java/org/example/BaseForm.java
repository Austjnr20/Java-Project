package org.example;

import javax.swing.*;
import java.awt.*;

public class BaseForm extends JFrame {

    public BaseForm() {
        getContentPane().setBackground(Theme.BG);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    protected JPanel panel() {
        JPanel p = new JPanel();
        p.setBackground(Theme.PANEL);
        p.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 12));
        return p;
    }

    protected JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.TEXT);
        l.setFont(Theme.BASE);
        return l;
    }

    protected JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.MUTED);
        l.setFont(Theme.SMALL);
        return l;
    }

    protected JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.TEXT);
        l.setFont(Theme.TITLE);
        return l;
    }

    protected JButton button(String text) {
        JButton b = new JButton(text);
        b.setBackground(Theme.ACCENT);
        b.setForeground(Theme.BG);
        b.setFont(Theme.BASE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        return b;
    }

    protected JButton dangerButton(String text) {
        JButton b = button(text);
        b.setBackground(Theme.DANGER);
        return b;
    }

    protected JTextField textField() {
        JTextField t = new JTextField(20);
        t.setBackground(Theme.BG);
        t.setForeground(Theme.TEXT);
        t.setFont(Theme.BASE);
        t.setCaretColor(Theme.ACCENT);
        t.setBorder(BorderFactory.createLineBorder(Theme.PANEL));
        return t;
    }

    protected JPasswordField passwordField() {
        JPasswordField t = new JPasswordField(20);
        t.setBackground(Theme.BG);
        t.setForeground(Theme.TEXT);
        t.setFont(Theme.BASE);
        t.setCaretColor(Theme.ACCENT);
        t.setBorder(BorderFactory.createLineBorder(Theme.PANEL));
        return t;
    }
}
