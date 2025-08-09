package tankgame.util;

import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.Map;

public class ResourceManager {
    private static ResourceManager instance;
    private static final Map<String, BufferedImage> sprites = new HashMap<>();
    private static final Map<String, List<BufferedImage>> anims = new HashMap<>();
    private static final Map<String, Sound> sounds = new HashMap<>();

    /*
     * note class loaders read files from the out folder (build folder in Netbeans) and not the
     * current working directory. When running a jar, class loaders will read from within the jar.
     */
    private static BufferedImage loadImg(String path) throws IOException {
        return ImageIO.read(Objects.requireNonNull(
                ResourceManager.class.getClassLoader().getResource(path),
                "could not find " + path));
    }

    private static void loadSprites(Scanner scan) {
        String line;
        while(!(line = scan.nextLine()).equals("end sprites")) {
            if(line.isEmpty()) { continue; }
            String[] parts = line.split(":");
            String key = parts[0].trim();
            String path = parts[1].trim();
            try {
                ResourceManager.sprites.put(key, loadImg(path));
            } catch(IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static List<BufferedImage> loadAnim(String path) throws IOException {
        short num = 1;
        List<BufferedImage> newAnim = new ArrayList<>();

        while(true) {
            String fullPath = "animations/%s/%s_%04d.png".formatted(path, path, num);
            if(ResourceManager.class.getClassLoader().getResource(fullPath) == null) { break; }
            newAnim.add(loadImg(fullPath));
            num++;
        }
        return newAnim;
    }

    private static void loadAnims(Scanner scan) {
        String line;
        while(!(line = scan.nextLine()).equals("end anims")) {
            if(line.isEmpty()) { continue; }
            String[] parts = line.split(":");
            String key = parts[0].trim();
            String path = parts[1].trim();
            try {
                ResourceManager.anims.put(key, loadAnim(path));
            } catch(IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static Sound loadSound(String path) throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        URL url = Objects.requireNonNull(
                ResourceManager.class.getClassLoader().getResource("sounds/" + path),
                "could not find " + path);
        AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
        ByteArrayOutputStream byteArrOut = new ByteArrayOutputStream();
        AudioSystem.write(audioIn, AudioFileFormat.Type.WAVE, byteArrOut);
        byte[] audioData = byteArrOut.toByteArray();
        ByteArrayInputStream byteArrIn = new ByteArrayInputStream(audioData);
        AudioInputStream clipStream = AudioSystem.getAudioInputStream(byteArrIn);
        Clip c = AudioSystem.getClip();
        c.open(clipStream);
        return new Sound(c, audioData);
    }

    private static void loadSounds(Scanner scan) {
        String line;
        while(!(line = scan.nextLine()).equals("end sounds")) {
            if(line.isEmpty()) { continue; }
            String[] parts = line.split(":");
            String key = parts[0].trim();
            String path = parts[1].trim();
            try {
                ResourceManager.sounds.put(key, loadSound(path));
            } catch(IOException | UnsupportedAudioFileException | LineUnavailableException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void loadAssets() {
        File rsrcFile = new File("TankGame/resources/resourcePaths.txt");
        Scanner scan;
        try {
            scan = new Scanner(rsrcFile);
        } catch(FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        ResourceManager.loadSprites(scan);
        ResourceManager.loadAnims(scan);
        ResourceManager.loadSounds(scan);
    }

    public static BufferedImage getSprite(String name) {
        if(!ResourceManager.sprites.containsKey(name)) {
            throw new IllegalArgumentException("key not found: " + name);
        }
        return ResourceManager.sprites.get(name);
    }

    public static List<BufferedImage> getAnim(String name) {
        if(!ResourceManager.anims.containsKey(name)) {
            throw new IllegalArgumentException("key not found: " + name);
        }
        return ResourceManager.anims.get(name);
    }

    public static Sound getSound(String name) {
        if(!ResourceManager.sounds.containsKey(name)) {
            throw new IllegalArgumentException("key not found: " + name);
        }
        return ResourceManager.sounds.get(name);
    }
}
