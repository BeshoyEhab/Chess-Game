package audio;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages sound effects for the chess game.
 * Handles loading, caching, and playing audio clips.
 */
public class SoundManager {
    
    private static SoundManager instance;
    private final Map<SoundType, Clip> soundCache = new HashMap<>();
    private boolean soundEnabled = true;
    private float volume = 0.7f; // 0.0 to 1.0
    
    /**
     * Available sound effects in the game.
     */
    public enum SoundType {
        MOVE("move.wav"),
        CAPTURE("capture.wav"),
        CASTLE("castle.wav"),
        CHECK("check.wav"),
        PROMOTION("promotion.wav"),
        GAME_START("game-start.wav"),
        GAME_END("game-end.wav"),
        ILLEGAL("illegal.wav"),
        LOW_TIME("low-time.wav");
        
        private final String filename;
        
        SoundType(String filename) {
            this.filename = filename;
        }
        
        public String getFilename() {
            return filename;
        }
    }
    
    private SoundManager() {
        // Preload common sounds
        preloadSounds();
    }
    
    /**
     * Get the singleton instance of SoundManager.
     */
    public static synchronized SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }
    
    /**
     * Preload frequently used sounds into memory.
     */
    private void preloadSounds() {
        // Preload move and capture sounds as they're used most often
        loadSound(SoundType.MOVE);
        loadSound(SoundType.CAPTURE);
        loadSound(SoundType.CHECK);
    }
    
    /**
     * Load a sound file into the cache.
     */
    private Clip loadSound(SoundType soundType) {
        if (soundCache.containsKey(soundType)) {
            return soundCache.get(soundType);
        }
        
        try {
            String path = "assets/sounds/" + soundType.getFilename();
            File soundFile = new File(path);
            
            if (!soundFile.exists()) {
                System.err.println("Sound file not found: " + path);
                return null;
            }
            
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            
            soundCache.put(soundType, clip);
            return clip;
            
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Failed to load sound: " + soundType.getFilename() + " - " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Play a sound effect.
     */
    public void play(SoundType soundType) {
        if (!soundEnabled) return;
        
        Clip clip = loadSound(soundType);
        if (clip != null) {
            // Reset to beginning if already playing
            clip.stop();
            clip.setFramePosition(0);
            
            // Set volume
            setClipVolume(clip, volume);
            
            clip.start();
        }
    }
    
    /**
     * Set the volume for a clip.
     */
    private void setClipVolume(Clip clip, float volume) {
        try {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = (float) (Math.log(volume) / Math.log(10.0) * 20.0);
            gainControl.setValue(Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB)));
        } catch (IllegalArgumentException e) {
            // Volume control not supported
        }
    }
    
    /**
     * Play the appropriate sound for a move.
     */
    public void playMoveSound(boolean isCapture, boolean isCheck, boolean isCastle, boolean isPromotion) {
        if (isCheck) {
            play(SoundType.CHECK);
        } else if (isCapture) {
            play(SoundType.CAPTURE);
        } else if (isCastle) {
            play(SoundType.CASTLE);
        } else if (isPromotion) {
            play(SoundType.PROMOTION);
        } else {
            play(SoundType.MOVE);
        }
    }
    
    /**
     * Play game start sound.
     */
    public void playGameStart() {
        play(SoundType.GAME_START);
    }
    
    /**
     * Play game end sound.
     */
    public void playGameEnd() {
        play(SoundType.GAME_END);
    }
    
    /**
     * Play illegal move sound.
     */
    public void playIllegal() {
        play(SoundType.ILLEGAL);
    }
    
    /**
     * Play low time warning sound.
     */
    public void playLowTime() {
        play(SoundType.LOW_TIME);
    }
    
    /**
     * Enable or disable sound effects.
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }
    
    /**
     * Check if sound is enabled.
     */
    public boolean isSoundEnabled() {
        return soundEnabled;
    }
    
    /**
     * Set the master volume.
     * @param volume Value between 0.0 and 1.0
     */
    public void setVolume(float volume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
    }
    
    /**
     * Get the current volume level.
     */
    public float getVolume() {
        return volume;
    }
    
    /**
     * Stop all currently playing sounds.
     */
    public void stopAll() {
        for (Clip clip : soundCache.values()) {
            if (clip != null && clip.isRunning()) {
                clip.stop();
            }
        }
    }
    
    /**
     * Release all audio resources.
     */
    public void dispose() {
        for (Clip clip : soundCache.values()) {
            if (clip != null) {
                clip.close();
            }
        }
        soundCache.clear();
    }
}
