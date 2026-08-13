package hu.bence.bdotimer.model;

public class AppSettings {

    private boolean alert60Enabled = true;
    private boolean alert30Enabled = true;
    private boolean alert15Enabled = true;

    private boolean soundEnabled = true;
    private String selectedSound = "Ding";
    private int volume = 70;

    private boolean alwaysOnTop = false;

    public boolean isAlert60Enabled() {
        return alert60Enabled;
    }

    public void setAlert60Enabled(boolean alert60Enabled) {
        this.alert60Enabled = alert60Enabled;
    }

    public boolean isAlert30Enabled() {
        return alert30Enabled;
    }

    public void setAlert30Enabled(boolean alert30Enabled) {
        this.alert30Enabled = alert30Enabled;
    }

    public boolean isAlert15Enabled() {
        return alert15Enabled;
    }

    public void setAlert15Enabled(boolean alert15Enabled) {
        this.alert15Enabled = alert15Enabled;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void setSoundEnabled(boolean soundEnabled) {
        this.soundEnabled = soundEnabled;
    }

    public String getSelectedSound() {
        return selectedSound;
    }

    public void setSelectedSound(String selectedSound) {
        this.selectedSound = selectedSound;
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        this.volume = Math.max(0, Math.min(100, volume));
    }

    public boolean isAlertEnabled(int minutes) {
        return switch (minutes) {
            case 60 -> alert60Enabled;
            case 30 -> alert30Enabled;
            case 15 -> alert15Enabled;
            default -> false;
        };
    }

    public boolean isAlwaysOnTop() {
        return alwaysOnTop;
    }

    public void setAlwaysOnTop(
            boolean alwaysOnTop
    ) {
        this.alwaysOnTop = alwaysOnTop;
    }

}