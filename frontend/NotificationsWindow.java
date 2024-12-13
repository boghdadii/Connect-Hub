/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;

import backend.content.PostRepo;
import backend.notifications.Notification;
import backend.notifications.NotificationService;
import backend.friend.FriendService;
import backend.groups.GroupRepo;
import backend.notifications.NotificationRepo;
import backend.user.UserRepo;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class NotificationsWindow extends JFrame {
    private final NotificationService notificationService;
    private final FriendService friendService;
    private final String loggedInUserId;

    public NotificationsWindow(NotificationService notificationService, FriendService friendService, String loggedInUserId) {
        this.notificationService = notificationService;
        this.friendService = friendService;
        this.loggedInUserId = loggedInUserId;

        setTitle("Notifications");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        populateNotificationPanel();

        // Add Refresh Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            getContentPane().removeAll(); // Clear existing content
            populateNotificationPanel(); // Repopulate notifications
            revalidate();
            repaint();
        });
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void populateNotificationPanel() {
        try {
            List<Notification> notifications = notificationService.fetchNotifications(loggedInUserId);
            System.out.println("Notifications fetched: " + notifications);

            JPanel notificationPanel = new JPanel();
            notificationPanel.setLayout(new BoxLayout(notificationPanel, BoxLayout.Y_AXIS));

            if (notifications.isEmpty()) {
                notificationPanel.add(new JLabel("No notifications to display."));
            } else {
                for (Notification notification : notifications) {
                    JPanel singleNotificationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    singleNotificationPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

                    JLabel messageLabel = new JLabel(notification.getMessage());
                    singleNotificationPanel.add(messageLabel);

                    JButton actionButton;
                    if ("FriendRequest".equals(notification.getType())) {
                        actionButton = new JButton("Respond");
                        actionButton.addActionListener(e -> handleFriendRequest(notification));
                    } else {
                        actionButton = new JButton("View");
                        actionButton.addActionListener(e -> handleGroupOrPostNotification(notification));
                    }

                    singleNotificationPanel.add(actionButton);
                    notificationPanel.add(singleNotificationPanel);
                }
            }

            JScrollPane scrollPane = new JScrollPane(notificationPanel);
            add(scrollPane, BorderLayout.CENTER);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching notifications: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleFriendRequest(Notification notification) {
        String[] options = {"Accept", "Decline"};
        int response = JOptionPane.showOptionDialog(
            this,
            "Friend request from: " + notification.getMessage(),
            "Friend Request",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]
        );

        try {
            if (response == 0) { // Accept
                // Accept the friend request
                friendService.acceptFriendRequest(loggedInUserId, notification.getSenderId());
                JOptionPane.showMessageDialog(this, "Friend request accepted.");

                // Remove the notification from the repository
                NotificationRepo.getInstance().removeNotificationBySender(loggedInUserId, notification.getSenderId(), "FriendRequest");
            } else if (response == 1) { // Decline
                // Decline the friend request
                friendService.declineFriendRequest(loggedInUserId, notification.getSenderId());
                JOptionPane.showMessageDialog(this, "Friend request declined.");

                // Remove the notification from the repository
                NotificationRepo.getInstance().removeNotificationBySender(loggedInUserId, notification.getSenderId(), "FriendRequest");
            }

            // Refresh the notifications panel
            getContentPane().removeAll();
            populateNotificationPanel();
            revalidate();
            repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error handling friend request: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleGroupOrPostNotification(Notification notification) {
        JOptionPane.showMessageDialog(this, "Group/Post Activity: " + notification.getMessage());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 563, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 441, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            UserRepo userRepo = new UserRepo();
            GroupRepo groupRepo = new GroupRepo();
            PostRepo postRepo = new PostRepo();
            NotificationRepo notificationRepo = NotificationRepo.getInstance();
            NotificationService notificationService = new NotificationService(notificationRepo, userRepo, groupRepo, postRepo);
            FriendService friendService = new FriendService(userRepo, notificationService);

            java.awt.EventQueue.invokeLater(() -> {
                NotificationsWindow notificationsWindow = new NotificationsWindow(notificationService, friendService, "b6309c5b-49a0-4dd9-89ed-b2b79c904783");
                notificationsWindow.setVisible(true);
            });
        } catch (Exception ex) {
            System.err.println("Error initializing NotificationsWindow: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
