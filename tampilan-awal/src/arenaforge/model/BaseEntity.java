package arenaforge.model;

import java.util.Objects;

/** Kelas dasar seluruh entitas domain yang memiliki primary key database. */
public abstract class BaseEntity {
    protected int id;

    protected BaseEntity() {
    }

    protected BaseEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        BaseEntity other = (BaseEntity) obj;
        if (id == 0 || other.id == 0) {
            return false;
        }
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return id == 0 ? System.identityHashCode(this) : Objects.hash(getClass(), id);
    }
}
