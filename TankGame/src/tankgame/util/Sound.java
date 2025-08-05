package tankgame.util;

import javax.sound.sampled.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class Sound {
    private final Clip clip;
    private final byte[] audioData;

    public Sound(Clip c, byte[] audioData) throws IOException {
        this.clip = c;
        this.audioData = audioData;
    }

    public void play(float vol) {
        try {
            Clip copy = (Clip) AudioSystem.getLine(new DataLine.Info(Clip.class, this.clip.getFormat()));
            copy.open(this.clip.getFormat(), this.audioData, 0, this.audioData.length);
            FloatControl volume = (FloatControl) copy.getControl(FloatControl.Type.MASTER_GAIN);
            volume.setValue(20f * (float) Math.log10(vol));
            copy.start();
        } catch(LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        this.clip.stop();
    }

    public void loopCont() {
        this.clip.loop(Clip.LOOP_CONTINUOUSLY);
        this.clip.start();
    }
}