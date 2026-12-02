package nangorblast.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Daftar entitas generik yang aman dimodifikasi saat diiterasi
 * (mis. Bomb baru ditambah ketika ledakan berantai sedang diproses).
 *
 * Iterasi dan updateAll bekerja pada salinan (snapshot), sehingga tidak ada
 * ConcurrentModificationException. Hanya boleh dipakai dari thread GameLoop.
 */
public class EntityList<T extends GameEntity> implements Iterable<T> {
    private final List<T> items = new ArrayList<>();

    public void add(T entity) {
        items.add(entity);
    }

    public boolean remove(T entity) {
        return items.remove(entity);
    }

    public void clear() {
        items.clear();
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** Salinan isi saat ini; aman diubah-ubah daftar aslinya selama dipakai. */
    public List<T> snapshot() {
        return new ArrayList<>(items);
    }

    /** Semua entitas aktif di posisi tertentu. */
    public List<T> findAt(Position position) {
        List<T> result = new ArrayList<>();
        for (T entity : items) {
            if (entity.isActive() && entity.getPosition().equals(position)) {
                result.add(entity);
            }
        }
        return result;
    }

    /** Memanggil update(deltaTime) pada entitas yang Updatable. */
    public void updateAll(double deltaTime) {
        for (T entity : snapshot()) {
            if (entity instanceof Updatable updatable) {
                updatable.update(deltaTime);
            }
        }
    }

    /** Menghapus entitas yang isActive() == false. */
    public void removeInactive() {
        items.removeIf(entity -> !entity.isActive());
    }

    @Override
    public Iterator<T> iterator() {
        return snapshot().iterator();
    }
}
