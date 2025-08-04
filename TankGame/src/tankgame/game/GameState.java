package tankgame.game;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameState {
    private List<GameObject> allObjs = new ArrayList<>();
    private List<Movable> movables = new ArrayList<>();
    private List<BreakableObject> breakables = new ArrayList<>();
    private List<GameObject> toAdd = new ArrayList<>();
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

    public void add(GameObject obj) {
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
        // update movables
        for(Movable m : this.movables) {
            m.update(this);
        }

        // deferred adding (this is after movables update loop because tank adds projectiles)
        for(GameObject obj : this.toAdd) {
            this.allObjs.add(obj);
            if(obj instanceof Movable m) { this.movables.add(m); }
            if(obj instanceof BreakableObject b) { this.breakables.add(b); }
        }
        this.toAdd.clear();

        // collisions
        checkCollisions();

        // update breakables (explicit iterator loop to avoid concurrent modification)
        Iterator<BreakableObject> IT = this.breakables.iterator();
        while(IT.hasNext()) {
            BreakableObject b = IT.next();
            if(b.isDestroyed()) {
                if(b instanceof Tank) { return false; }
                this.toRemove.add(b);
            }
        }

        // deferred removing
        this.allObjs.removeAll(this.toRemove);
        this.movables.removeIf(m -> this.toRemove.contains(m));
        this.breakables.removeIf(b -> this.toRemove.contains(b));
        this.toRemove.clear();

        return true;
    }

    // copy to avoid concurrent modification
    public void drawState(Graphics g) {
        for(GameObject obj : new ArrayList<>(this.allObjs)) {
            obj.drawOnto(g);
        }
    }
}