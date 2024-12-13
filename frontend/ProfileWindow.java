/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;


import backend.Validations.AuthenticationServiceImp;
import backend.content.PostRepo;
import backend.friend.FriendService;


import backend.user.ControlUser;
import backend.user.Profile;
import backend.user.User;
import backend.user.UserRepo;
import backend.content.Post;
import backend.groups.GroupRepo;
import backend.groups.GroupService;
import backend.notifications.NotificationRepo;
import backend.notifications.NotificationService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 *
 * @author Hello
 */
public class ProfileWindow extends javax.swing.JFrame {

    private final FriendService friendService;
    private final Profile profileManager;
    private User loggedInUserId;
    private final UserRepo userRepo;

    /**
     * Creates new form NewJFrame
     */
    public ProfileWindow(Profile profileManager, FriendService friendService, String loggedInUserId, UserRepo userRepo) {
        this.profileManager = profileManager;
        this.friendService = friendService;
        this.userRepo = userRepo;
        initComponents();
        setLocationRelativeTo(null);

        try {
            this.loggedInUserId = profileManager.getUserProfile(loggedInUserId); // Correctly use the loggedInUserId parameter
            updateUserDetails(this.loggedInUserId.getUsername(), this.loggedInUserId.getEmail());

            // Load and display profile and cover photos
            loadProfilePhoto();
            loadCoverPhoto();
            loadBio();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading user profile: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        newsFeedButton.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> {
                new NewsFeedWindow(loggedInUserId).setVisible(true);
                this.dispose(); 
            });
        });
        
        notificationsButton.addActionListener(e -> openNotifications());
        logoutButton.addActionListener(e -> handleLogout());
        coverPhotoBtn.addActionListener(e -> uploadCoverPhoto());
        profilePhotoBtn.addActionListener(e -> uploadProfilePhoto());
        postsBtn.addActionListener(e -> showUserPosts());
        saveChangesBtn.addActionListener(e -> handleSaveChanges());
        friendsBtn.addActionListener(e -> showFriends());
    }
    
    

    private void openNotifications() {
        try {
            NotificationRepo notificationRepo = NotificationRepo.getInstance();
            NotificationService notificationService = new NotificationService(
                notificationRepo, new UserRepo(), new GroupRepo(), new PostRepo()
            );
            FriendService friendService = new FriendService(new UserRepo(), notificationService);
            new NotificationsWindow(notificationService, friendService, loggedInUserId.getUserId()).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error opening notifications: " + ex.getMessage());
        }
    }

    private void handleLogout() {
        try {
            Optional<User> optionalUser = userRepo.findById(loggedInUserId.getUserId());
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                user.setStatus("offline");
                userRepo.saveUser(user);
            }
            SwingUtilities.invokeLater(() -> {
                try {
                    ControlUser controlUser = new ControlUser(new AuthenticationServiceImp(new HashMap<>()), userRepo);
                    new WelcomeWindow(controlUser).setVisible(true);
                    this.dispose();
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error initializing Welcome Window: " + ex.getMessage());
                }
            });
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error logging out: " + ex.getMessage());
        }
    }

    private void updateUserDetails(String username, String email) {
        userLabel.setText(username);
        emailLabel.setText(email);
    }

    private void loadProfilePhoto() {
        String profilePhotoPath = loggedInUserId.getProfilePhotoPath();
        if (profilePhotoPath != null && !profilePhotoPath.isEmpty()) {
            File profilePhotoFile = new File(profilePhotoPath);
            if (profilePhotoFile.exists()) {
                ImageIcon profileIcon = new ImageIcon(profilePhotoPath);
                Image profileImage = profileIcon.getImage();
                Image scaledProfileImage = profileImage.getScaledInstance(profilePhotoLabel.getWidth(), profilePhotoLabel.getHeight(), Image.SCALE_SMOOTH);
                profilePhotoLabel.setIcon(new ImageIcon(scaledProfileImage));
            } else {
                System.err.println("Profile photo file not found: " + profilePhotoPath);
            }
        }
    }

    private void loadCoverPhoto() {
        String coverPhotoPath = loggedInUserId.getCoverPhotoPath();
        if (coverPhotoPath != null && !coverPhotoPath.isEmpty()) {
            File coverPhotoFile = new File(coverPhotoPath);
            if (coverPhotoFile.exists()) {
                ImageIcon coverIcon = new ImageIcon(coverPhotoPath);
                Image coverImage = coverIcon.getImage();
                Image scaledCoverImage = coverImage.getScaledInstance(coverPhotoLabel.getWidth(), coverPhotoLabel.getHeight(), Image.SCALE_SMOOTH);
                coverPhotoLabel.setIcon(new ImageIcon(scaledCoverImage));
            } else {
                System.err.println("Cover photo file not found: " + coverPhotoPath);
            }
        }
    }

    private void loadBio() {
        String bio = loggedInUserId.getBio();
        if (bio != null && !bio.isEmpty()) {
            bioField.setText(bio);
        } else {
            bioField.setText("No bio available.");
        }
    }

    private void uploadProfilePhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Profile Photo");
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            String filePath = selectedFile.getAbsolutePath();

            try {
                profileManager.updateProfilePhoto(loggedInUserId.getUserId(), filePath);
                loggedInUserId.setProfilePhotoPath(filePath);

                ImageIcon profileIcon = new ImageIcon(filePath);
                Image profileImage = profileIcon.getImage();
                Image scaledProfileImage = profileImage.getScaledInstance(profilePhotoLabel.getWidth(), profilePhotoLabel.getHeight(), Image.SCALE_SMOOTH);
                profilePhotoLabel.setIcon(new ImageIcon(scaledProfileImage));

                JOptionPane.showMessageDialog(this, "Profile photo updated successfully!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to update profile photo: " + ex.getMessage());
            }
        }
    }

    private void uploadCoverPhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Cover Photo");
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            String filePath = selectedFile.getAbsolutePath();

            try {
                profileManager.updateCoverPhoto(loggedInUserId.getUserId(), filePath);
                loggedInUserId.setCoverPhotoPath(filePath);

                ImageIcon coverIcon = new ImageIcon(filePath);
                Image coverImage = coverIcon.getImage();
                Image scaledCoverImage = coverImage.getScaledInstance(coverPhotoLabel.getWidth(), coverPhotoLabel.getHeight(), Image.SCALE_SMOOTH);
                coverPhotoLabel.setIcon(new ImageIcon(scaledCoverImage));

                JOptionPane.showMessageDialog(this, "Cover photo updated successfully!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to update cover photo: " + ex.getMessage());
            }
        }
    }

    private void handleSaveChanges() {
        try {
            String newBio = bioField.getText();
            String newPassword = new String(newPassField.getPassword());
            String confirmPassword = new String(confPassField.getPassword());

            profileManager.updateBio(loggedInUserId.getUserId(), newBio);

            if (!newPassword.isEmpty()) {
                if (!newPassword.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(this, "Passwords do not match!");
                    return;
                }
                if (newPassword.length() <= 8 || !containsSpecialCharacter(newPassword)) {
                    JOptionPane.showMessageDialog(this, "Password must be more than 8 characters and contain at least one special character!");
                    return;
                }
                profileManager.updatePassword(loggedInUserId.getUserId(), newPassword);
            }

            JOptionPane.showMessageDialog(this, "Profile updated successfully!");
        } catch (IOException ex) {
            Logger.getLogger(ProfileWindow.class.getName()).log(Level.SEVERE, null, ex);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating profile: " + ex.getMessage());
        }
    }

    private boolean containsSpecialCharacter(String str) {
        return str.matches(".*[!@#$%^&*(),.?\":{}|<>].*");
    }

    private void showFriends() {
        new FriendsWindow(friendService, profileManager, loggedInUserId.getUserId(), userRepo).setVisible(true);
    }

    private void showUserPosts() {
        JFrame postsFrame = new JFrame("User Posts");
        postsFrame.setSize(600, 400);
        postsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        postsFrame.setLocationRelativeTo(this);

        JPanel postsPanel = new JPanel();
        postsPanel.setLayout(new BoxLayout(postsPanel, BoxLayout.Y_AXIS));

        List<Post> posts = profileManager.getUserPosts(loggedInUserId.getUserId());

        if (posts.isEmpty()) {
            postsPanel.add(new JLabel("No posts to display."));
        } else {
            for (Post post : posts) {
                JPanel postPanel = new JPanel(new BorderLayout());

                JLabel contentLabel = new JLabel("<html>" + post.getContent() + "</html>");
                contentLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                JLabel timestampLabel = new JLabel("Posted on: " + post.getTimestamp().toString());
                timestampLabel.setFont(new Font("Arial", Font.ITALIC, 12));

                postPanel.add(contentLabel, BorderLayout.NORTH);
                postPanel.add(timestampLabel, BorderLayout.SOUTH);
                postPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

                if (post.getImagePath() != null) {
                    ImageIcon imageIcon = new ImageIcon(post.getImagePath());
                    Image image = imageIcon.getImage();
                    int width = 500;
                    int height = (image.getHeight(null) * width) / image.getWidth(null);
                    Image scaledImage = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));

                    postPanel.add(imageLabel, BorderLayout.CENTER);
                }

                postsPanel.add(postPanel);
            }
        }

        JScrollPane scrollPane = new JScrollPane(postsPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        postsFrame.add(scrollPane);
        postsFrame.setVisible(true);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        coverPhotoPanel = new javax.swing.JPanel();
        coverPhotoLabel = new javax.swing.JLabel();
        profilePhotoBtn = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        bioLabel = new javax.swing.JLabel();
        userLabel = new javax.swing.JLabel();
        emailLabel = new javax.swing.JLabel();
        newPassLabel = new javax.swing.JLabel();
        confPassLabel = new javax.swing.JLabel();
        bioField = new javax.swing.JTextField();
        newPassField = new javax.swing.JPasswordField();
        confPassField = new javax.swing.JPasswordField();
        saveChangesBtn = new javax.swing.JButton();
        postsBtn = new javax.swing.JButton();
        coverPhotoBtn = new javax.swing.JButton();
        friendsBtn = new javax.swing.JButton();
        newsFeedButton = new javax.swing.JButton();
        notificationsButton = new javax.swing.JButton();
        profilePhotoPanel = new javax.swing.JPanel();
        profilePhotoLabel = new javax.swing.JLabel();
        logoutButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout coverPhotoPanelLayout = new javax.swing.GroupLayout(coverPhotoPanel);
        coverPhotoPanel.setLayout(coverPhotoPanelLayout);
        coverPhotoPanelLayout.setHorizontalGroup(
            coverPhotoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(coverPhotoPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(coverPhotoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 1368, Short.MAX_VALUE))
        );
        coverPhotoPanelLayout.setVerticalGroup(
            coverPhotoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(coverPhotoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
        );

        profilePhotoBtn.setText("Upload Profile Photo");

        jLabel1.setText("Username");

        jLabel4.setText("Email");

        bioLabel.setText("Bio");

        newPassLabel.setText("New Password");

        confPassLabel.setText("Confirm Password");

        confPassField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                confPassFieldActionPerformed(evt);
            }
        });

        saveChangesBtn.setText("Save Changes");

        postsBtn.setText("Posts");

        coverPhotoBtn.setText("Upload Cover Photo");

        friendsBtn.setText("Friends");
        friendsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                friendsBtnActionPerformed(evt);
            }
        });

        newsFeedButton.setText("News Feed");

        notificationsButton.setText("Notifications");
        notificationsButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                notificationsButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(coverPhotoBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(72, 72, 72)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(bioLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(newPassLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(confPassLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(newPassField, javax.swing.GroupLayout.PREFERRED_SIZE, 397, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(confPassField, javax.swing.GroupLayout.PREFERRED_SIZE, 397, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(saveChangesBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 397, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(userLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(bioField, javax.swing.GroupLayout.PREFERRED_SIZE, 397, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(emailLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(437, 437, 437)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(friendsBtn, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)
                    .addComponent(postsBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(newsFeedButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())
                    .addComponent(notificationsButton, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(coverPhotoBtn)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(userLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(postsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(emailLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(32, 32, 32)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(bioLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bioField, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(friendsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addComponent(notificationsButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(35, 35, 35)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(newPassLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(newPassField, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(confPassField, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(confPassLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(saveChangesBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(newsFeedButton, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout profilePhotoPanelLayout = new javax.swing.GroupLayout(profilePhotoPanel);
        profilePhotoPanel.setLayout(profilePhotoPanelLayout);
        profilePhotoPanelLayout.setHorizontalGroup(
            profilePhotoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(profilePhotoLabel, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 169, Short.MAX_VALUE)
        );
        profilePhotoPanelLayout.setVerticalGroup(
            profilePhotoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(profilePhotoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 137, Short.MAX_VALUE)
        );

        logoutButton.setText("Logout");
        logoutButton.setToolTipText("");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(coverPhotoPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(profilePhotoBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(profilePhotoPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(logoutButton, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(coverPhotoPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 17, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(profilePhotoPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(profilePhotoBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(logoutButton, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(26, 26, 26))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void confPassFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_confPassFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_confPassFieldActionPerformed

    private void friendsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_friendsBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_friendsBtnActionPerformed

    private void notificationsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_notificationsButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_notificationsButtonActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
    try {
        // Initialize repositories and services
        UserRepo userRepo = new UserRepo();
        GroupRepo groupRepo = new GroupRepo(); // Add this
        PostRepo postRepo = new PostRepo(); // Add this
        NotificationRepo notificationRepo = NotificationRepo.getInstance();
        NotificationService notificationService = new NotificationService(
            notificationRepo, userRepo, groupRepo, postRepo
        );
        FriendService friendService = new FriendService(userRepo, notificationService);
        // Create the profile manager
        Profile profileManager = new Profile(userRepo, postRepo);

        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            new ProfileWindow(profileManager, friendService, "5113c09d-a4a7-4c58-adde-d4486ce4cc2a", userRepo).setVisible(true);
        });
    } catch (IOException ex) {
        System.err.println("Error initializing application: " + ex.getMessage());
        ex.printStackTrace();
    }
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField bioField;
    private javax.swing.JLabel bioLabel;
    private javax.swing.JPasswordField confPassField;
    private javax.swing.JLabel confPassLabel;
    private javax.swing.JButton coverPhotoBtn;
    private javax.swing.JLabel coverPhotoLabel;
    private javax.swing.JPanel coverPhotoPanel;
    private javax.swing.JLabel emailLabel;
    private javax.swing.JButton friendsBtn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JButton logoutButton;
    private javax.swing.JPasswordField newPassField;
    private javax.swing.JLabel newPassLabel;
    private javax.swing.JButton newsFeedButton;
    private javax.swing.JButton notificationsButton;
    private javax.swing.JButton postsBtn;
    private javax.swing.JButton profilePhotoBtn;
    private javax.swing.JLabel profilePhotoLabel;
    private javax.swing.JPanel profilePhotoPanel;
    private javax.swing.JButton saveChangesBtn;
    private javax.swing.JLabel userLabel;
    // End of variables declaration//GEN-END:variables
}
