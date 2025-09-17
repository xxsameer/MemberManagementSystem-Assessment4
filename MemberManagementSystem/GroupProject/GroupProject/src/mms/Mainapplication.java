package mms;

import javax.swing.*;

import mms.gui.GymManagerGUI;
import mms.textui.MemberManagementSystem;

import java.awt.*;

public class Mainapplication {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            showInterfaceSelector();
        });
    }
    
    private static void showInterfaceSelector() {
        JFrame frame = new JFrame("Member Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 150);
        frame.setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel label = new JLabel("Choose Interface:", JLabel.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        
        JButton guiButton = new JButton("GUI Interface");
        JButton textButton = new JButton("Text Interface");
        
        guiButton.addActionListener(e -> {
            frame.dispose();
            new GymManagerGUI();
        });
        
        textButton.addActionListener(e -> {
            frame.dispose();
            new Thread(() -> MemberManagementSystem.main(new String[0])).start();
        });
        
        panel.add(label);
        panel.add(guiButton);
        panel.add(textButton);
        
        frame.add(panel);
        frame.setVisible(true);
    }
}