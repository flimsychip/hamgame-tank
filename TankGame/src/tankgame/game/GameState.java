package tankgame.game;

import tankgame.GameConstants;
import tankgame.util.Animation;
import tankgame.util.ResourceManager;

import java.awt.*;
import java.util.*;
import java.util.List;

public class GameState {
    private Tank t1 = new Tank(1, 300, 300, 0, ResourceManager.getSprite("tank1"));;
    private Tank t2 = new Tank(2, 1700, 1200, 180, ResourceManager.getSprite("tank2"));;

    private List<GameObject> allObjs = new ArrayList<>();
    private List<Animation> anims = new ArrayList<>();
    private List<Movable> movables = new ArrayList<>();
    private List<BreakableObject> breakables = new ArrayList<>();
    private List<Powerup> spawnedPowerups = new ArrayList<>();
    private List<Object> toAdd = new ArrayList<>();
    private List<GameObject> toRemove = new ArrayList<>();

    public Tank getT1() { return this.t1; }

    public Tank getT2() { return this.t2; }

    public void setObjList(List<GameObject> objs) {
        this.allObjs = objs;
        for(GameObject obj : objs) {
            if(obj instanceof Movable m) {
                this.movables.add(m);
            }
            if(obj instanceof BreakableObject b) {
                this.breakables.add(b);
            }
        }
    }

    public void add(Object obj) {
        this.toAdd.add(obj);
    }

    public void remove(GameObject obj) {
        this.toRemove.add(obj);
    }

    public void clear() {
        this.allObjs.clear();
        this.anims.clear();
        this.movables.clear();
        this.breakables.clear();
        this.spawnedPowerups.clear();
        this.toAdd.clear();
        this.toRemove.clear();
        this.t1.reset();
        this.t2.reset();
    }

    private void updateAdditions() {
        for(Object obj : this.toAdd) {
            if(obj instanceof Animation a) {
                this.anims.add(a);
            }

            if(obj instanceof GameObject g) {
                this.allObjs.add(g);
                // this is the same as in the list inits but i'm not taking it out it's ugly that way
                if(obj instanceof Movable m) {
                    this.movables.add(m);
                }
                if(obj instanceof BreakableObject b) {
                    this.breakables.add(b);
                }
                if(obj instanceof Powerup p) {
                    this.spawnedPowerups.add(p);
                }
            }
        }
        this.toAdd.clear();
    }

    private void updateRemovals() {
        this.allObjs.removeAll(this.toRemove);
        this.movables.removeIf(m -> this.toRemove.contains(m));
        this.breakables.removeIf(b -> this.toRemove.contains(b));
        this.spawnedPowerups.removeIf(p -> p.getTimeRemaining() <= 0);
        this.anims.removeIf(a -> !a.isRunning());
        this.toRemove.clear();
    }

    private void updateAnims() {
        for(Animation a : this.anims) {
            a.update();
        }
    }

    private void updateMovables() {
        for(Movable m : this.movables) {
            m.update(this);
        }
    }

    // returns false when tank destroyed, eventually passed to gameworld
    private boolean updateBreakables() {
        // explicit iterator loop to avoid concurrent modification
        Iterator<BreakableObject> IT = this.breakables.iterator();
        while(IT.hasNext()) {
            BreakableObject b = IT.next();
            if(b.isDestroyed()) {
                if(b instanceof Tank t) { return false; }
                this.toRemove.add(b);
            }
        }
        return true;
    }

    private void updatePowerups() {
        for(Tank t : List.of(this.t1, this.t2)) {
            // explicit iterator loop to avoid concurrent modification
            Iterator<Powerup> IT = t.getActivePowerups().iterator();
            while(IT.hasNext()) {
                Powerup p = IT.next();
                if(p.getTimeRemaining() > 0) {
                    p.updateEffect();
                } else {
                    IT.remove();
                    this.remove(p);
                }
            }
        }
    }

    private void checkCollisions() {
        // copy to avoid concurrent modification
        for(Movable m : new ArrayList<>(this.movables)) {
            GameObject obj1 = (GameObject) m;
            for(GameObject obj2 : new ArrayList<>(this.allObjs)) {
                // self
                if(obj1 == obj2) { continue; }
                if(obj1.getHitbox().intersects(obj2.getHitbox())) {
                    obj1.handleCollision(obj2, this);
                }
            }
        }
    }

    public boolean updateState() {
        updateAnims();
        updatePowerups();
        updateMovables();
        updateAdditions(); // after update movables because tank adds projectiles
        checkCollisions();
        boolean running = updateBreakables();
        updateRemovals();
        return running;
    }

    // copy to avoid concurrent modification
    public void drawState(Graphics g) {
        for(GameObject obj : new ArrayList<>(this.allObjs)) {
            obj.drawOnto(g);
        }
        for(Animation a : new ArrayList<>(this.anims)) {
            a.render(g);
        }
    }

    public void drawPowerups(Graphics g) {
        for(int i = 0; i < this.t1.getActivePowerups().size(); i++) {
            this.t1.getActivePowerups().get(i).drawUI(g, 20, GameConstants.GAME_SCREEN_HEIGHT - 100 - i * 40);
        }
        for(int i = 0; i < this.t2.getActivePowerups().size(); i++) {
            this.t2.getActivePowerups().get(i).drawUI(g, GameConstants.GAME_SCREEN_WIDTH - 60, GameConstants.GAME_SCREEN_HEIGHT - 100 - i * 40);
        }
    }
}