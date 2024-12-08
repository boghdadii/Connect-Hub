/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Backend;

/**
 *
 * @author melbo
 */
import java.util.Timer;
import java.util.TimerTask;

public class Scheduler {
    private ContentManager contentManager;

    public Scheduler(ContentManager contentManager) {
        this.contentManager = contentManager;
        scheduleStoryCleanup();
    }

    private void scheduleStoryCleanup() {
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                contentManager.removeExpiredStories();
            }
        }, 0, 3600000); // Runs every hour
    }
}

