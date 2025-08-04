package tankgame.game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameState {
    private List<GameObject> allObjs = new ArrayList<>();
    private List<Movable> movables = new ArrayList<>();
    private List<BreakableObject> breakables = new ArrayList<>();
    private List<GameObject> toAdd = new ArrayList<>();
    private List<GameObject> toRemove = new ArrayList<>();

    public List<GameObject> getObjList() {
        return this.allObjs;
    }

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

    public void updateState() {
        for(Movable m : this.movables) {
            m.update(this);
        }

        // this is after movables update loop because tank calls gs.add()
        for(GameObject obj : this.toAdd) {
            this.allObjs.add(obj);
            if(obj instanceof Movable m) { this.movables.add(m); }
            if(obj instanceof BreakableObject b) { this.breakables.add(b); }
        }
        this.toAdd.clear();

        // explicit iterator loop to avoid concurrent modification
        Iterator<BreakableObject> IT = this.breakables.iterator();
        while(IT.hasNext()) {
            BreakableObject b = IT.next();
            if(b.isDestroyed()) {
                this.toRemove.add(b);
            }
        }

        this.allObjs.removeAll(this.toRemove);
        this.movables.removeIf(m -> this.toRemove.contains(m));
        this.breakables.removeIf(b -> this.toRemove.contains(b));
        this.toRemove.clear();
    }
}
