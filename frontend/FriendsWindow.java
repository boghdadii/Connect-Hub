/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;

import backend.friend.FriendService;
import backend.content.PostRepo;
import backend.groups.GroupRepo;
import backend.notifications.NotificationRepo;
import backend.notifications.NotificationService;
import backend.user.Profile;
import backend.user.User;
import backend.user.UserRepo;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class FriendsWindow extends JFrame {
    private final FriendService friendService;
    private final Profile profileManager;
    private final String loggedInUserId;
    private final UserRepo userRepo;

    private DefaultListModel<String> friendRequestsModel;
    private DefaultListModel<String> friendListModel;

    public FriendsWindow(FriendService friendService, Profile profileManager, String loggedInUserId, UserRepo userRepo) {
        this.friendService = friendService;
        this.profileManager = profileManager;
        this.loggedInUserId = loggedInUserId;
        this.userRepo = userRepo;

        setTitle("Friends Management");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // Initialize models
        friendRequestsModel = new DefaultListModel<>();
        friendListModel = new DefaultListModel<>();

        // Create Tabs for Friend Management
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Friend Requests", createFriendRequestsPanel());
        tabbedPane.addTab("Friend List", createFriendListPanel());
        tabbedPane.addTab("Friend Suggestions", createFriendSuggestionsPanel());
        add(tabbedPane, BorderLayout.CENTER);

        // Add Refresh Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            refreshFriendRequestsPanel();
            refreshFriendListPanel();
        });
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Initial refresh
        refreshFriendRequestsPanel();
        refreshFriendListPanel();
    }

    // Panel to handle friend requests
    private JPanel createFriendRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JList<String> requestsList = new JList<>(friendRequestsModel);
        JScrollPane scrollPane = new JScrollPane(requestsList);

        JButton acceptButton = new JButton("Accept");
        JButton declineButton = new JButton("Decline");

        acceptButton.addActionListener(e -> {
            int selectedIndex = requestsList.getSelectedIndex();
            if (selectedIndex != -1) {
                String requesterDetails = friendRequestsModel.get(selectedIndex); // "username (email)"
                try {
                    String senderId = extractUserIdFromDisplay(requesterDetails); // Get user ID
                    friendService.acceptFriendRequest(loggedInUserId, senderId);
                    friendRequestsModel.remove(selectedIndex);
                    JOptionPane.showMessageDialog(this, "Friend request accepted.");
                    refreshFriendListPanel(); // Update friend list
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        declineButton.addActionListener(e -> {
            int selectedIndex = requestsList.getSelectedIndex();
            if (selectedIndex != -1) {
                String requesterDetails = friendRequestsModel.get(selectedIndex);
                try {
                    String senderId = extractUserIdFromDisplay(requesterDetails);
                    friendService.declineFriendRequest(loggedInUserId, senderId);
                    friendRequestsModel.remove(selectedIndex);
                    JOptionPane.showMessageDialog(this, "Friend request declined.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(acceptButton);
        buttonPanel.add(declineButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Panel to handle friend list
    private JPanel createFriendListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JList<String> friendsList = new JList<>(friendListModel);
        JScrollPane scrollPane = new JScrollPane(friendsList);

        JButton blockButton = new JButton("Block");
        JButton removeButton = new JButton("Remove");

        blockButton.addActionListener(e -> {
            int selectedIndex = friendsList.getSelectedIndex();
            if (selectedIndex != -1) {
                String friendDetails = friendListModel.get(selectedIndex);
                try {
                    String friendId = extractUserIdFromDisplay(friendDetails);

                    friendService.blockUser(loggedInUserId, friendId);
                    friendListModel.removeElementAt(selectedIndex);
                    JOptionPane.showMessageDialog(this, "Friend blocked successfully.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a friend to block.");
            }
        });

        removeButton.addActionListener(e -> {
            int selectedIndex = friendsList.getSelectedIndex();
            if (selectedIndex != -1) {
                String friendDetails = friendListModel.get(selectedIndex);
                try {
                    String friendId = extractUserIdFromDisplay(friendDetails);

                    friendService.removeFriend(loggedInUserId, friendId);
                    friendListModel.removeElementAt(selectedIndex);
                    JOptionPane.showMessageDialog(this, "Friend removed successfully.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a friend to remove.");
            }
        });

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(blockButton);
        buttonPanel.add(removeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Panel to handle friend suggestions
    private JPanel createFriendSuggestionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultListModel<String> suggestionsModel = new DefaultListModel<>();
        JList<String> suggestionsList = new JList<>(suggestionsModel);
        JScrollPane scrollPane = new JScrollPane(suggestionsList);

        JButton sendRequestButton = new JButton("Send Friend Request");

        try {
            List<User> suggestions = friendService.suggestFriends(loggedInUserId);
            User loggedInUser = userRepo.findById(loggedInUserId)
                    .orElseThrow(() -> new IllegalArgumentException("Logged-in user not found"));

            List<String> sentRequests = loggedInUser.getSentFriendRequests();
            for (User suggestion : suggestions) {
                if (!sentRequests.contains(suggestion.getUserId())) {
                    suggestionsModel.addElement(suggestion.getUsername() + " (" + suggestion.getEmail() + ")");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading friend suggestions: " + ex.getMessage());
        }

        sendRequestButton.addActionListener(e -> {
            int selectedIndex = suggestionsList.getSelectedIndex();
            if (selectedIndex != -1) {
                String suggestedUserDetails = suggestionsModel.get(selectedIndex);
                try {
                    String receiverId = extractUserIdFromDisplay(suggestedUserDetails);
                    friendService.sendFriendRequest(loggedInUserId, receiverId);
                    suggestionsModel.remove(selectedIndex);
                    JOptionPane.showMessageDialog(this, "Friend request sent successfully.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user to send a friend request.");
            }
        });
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(sendRequestButton, BorderLayout.SOUTH);

        return panel;
    }

    // Refresh friend list
    private void refreshFriendListPanel() {
        friendListModel.clear();
        List<User> friends = profileManager.getFriends(loggedInUserId);
        for (User friend : friends) {
            friendListModel.addElement(friend.getUsername() + " (" + friend.getEmail() + ")");
        }
    }

    // Refresh friend requests
    private void refreshFriendRequestsPanel() {
        friendRequestsModel.clear();
        List<String> pendingRequests = profileManager.getUserProfile(loggedInUserId).getPendingFriendRequests();
        for (String requesterId : pendingRequests) {
            User requester = profileManager.getUserProfile(requesterId);
            friendRequestsModel.addElement(requester.getUsername() + " (" + requester.getEmail() + ")");
        }
    }

    private String extractUserIdFromDisplay(String displayText) {
        String email = displayText.substring(displayText.indexOf('(') + 1, displayText.indexOf(')')).trim();
        return userRepo.findByEmail(email)
                .map(User::getUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found for email: " + email));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabbedPane = new javax.swing.JTabbedPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabbedPane, javax.swing.GroupLayout.DEFAULT_SIZE, 539, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabbedPane, javax.swing.GroupLayout.DEFAULT_SIZE, 384, Short.MAX_VALUE)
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
            Profile profileManager = new Profile(userRepo, new PostRepo());

            java.awt.EventQueue.invokeLater(() -> {
                FriendsWindow friendsWindow = new FriendsWindow(friendService, profileManager, "b6309c5b-49a0-4dd9-89ed-b2b79c904783", userRepo);
                friendsWindow.setVisible(true);
            });
        } catch (IOException ex) {
            System.err.println("Error initializing application: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane tabbedPane;
    // End of variables declaration//GEN-END:variables
}
