package tankgame.game;

import tankgame.util.Animation;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameState {
    private List<GameObject> allObjs = new ArrayList<>();
    private List<Animation> anims = new ArrayList<>();
    private List<Movable> movables = new ArrayList<>();
    private List<BreakableObject> breakables = new ArrayList<>();
    private List<Object> toAdd = new ArrayList<>();
    private List<GameObject> toRemove = new ArrayList<>();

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
        this.movables.clear();
        this.breakables.clear();
    }

    private void updateAdditions() {
        for(Object obj : this.toAdd) {
            if(obj instanceof Animation a) {
                this.anims.add(a);
            }

            if(obj instanceof GameObject g) {
                this.allObjs.add(g);
                if(obj instanceof Movable m) {
                    this.movables.add(m);
                }
                if(obj instanceof BreakableObject b) {
                    this.breakables.add(b);
                }
            }
        }
        this.toAdd.clear();
    }

    private void updateRemovals() {
        this.allObjs.removeAll(this.toRemove);
        this.movables.removeIf(m -> this.toRemove.contains(m));
        this.breakables.removeIf(b -> this.toRemove.contains(b));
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
}