package arenaforge.ui.icons;

import arenaforge.Tema;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Koleksi lengkap ikon vektor navigasi, kontrol jendela, dan aksi UI (100% Graphics2D pada koordinat 24x24).
 */
public final class NavIcons {
    public enum Kind {
        HOME, GAMEPAD, TROPHY, USERS, USER, DATABASE, LOGOUT, PLUS, SEARCH, FILTER,
        CHEVRON_RIGHT, ARROW_RIGHT, ARROW_LEFT, EYE, EYE_OFF, CHECK, SLIDERS, CALENDAR,
        SHIELD, REFRESH, TRASH, LOCK, SETTINGS, ZOOM_IN, ZOOM_OUT, RESET_VIEW,
        MINIMIZE, MAXIMIZE, RESTORE, CLOSE, COPY, KEY, TICKET, USER_PLUS, CHECK_CIRCLE, CLIPBOARD
    }

    private NavIcons() {
    }

    public static VectorIcon home(int size) { return home(size, Tema.TEKS); }
    public static VectorIcon home(int size, Color c) { return create(Kind.HOME, size, c); }

    public static VectorIcon gamepad(int size) { return gamepad(size, Tema.TEKS); }
    public static VectorIcon gamepad(int size, Color c) { return create(Kind.GAMEPAD, size, c); }

    public static VectorIcon trophy(int size) { return trophy(size, Tema.TEKS); }
    public static VectorIcon trophy(int size, Color c) { return create(Kind.TROPHY, size, c); }

    public static VectorIcon users(int size) { return users(size, Tema.TEKS); }
    public static VectorIcon users(int size, Color c) { return create(Kind.USERS, size, c); }

    public static VectorIcon user(int size) { return user(size, Tema.TEKS); }
    public static VectorIcon user(int size, Color c) { return create(Kind.USER, size, c); }

    public static VectorIcon database(int size) { return database(size, Tema.TEKS); }
    public static VectorIcon database(int size, Color c) { return create(Kind.DATABASE, size, c); }

    public static VectorIcon logout(int size) { return logout(size, Tema.TEKS); }
    public static VectorIcon logout(int size, Color c) { return create(Kind.LOGOUT, size, c); }

    public static VectorIcon plus(int size) { return plus(size, Tema.TEKS); }
    public static VectorIcon plus(int size, Color c) { return create(Kind.PLUS, size, c); }

    public static VectorIcon search(int size) { return search(size, Tema.TEKS); }
    public static VectorIcon search(int size, Color c) { return create(Kind.SEARCH, size, c); }

    public static VectorIcon filter(int size) { return filter(size, Tema.TEKS); }
    public static VectorIcon filter(int size, Color c) { return create(Kind.FILTER, size, c); }

    public static VectorIcon chevronRight(int size) { return chevronRight(size, Tema.TEKS); }
    public static VectorIcon chevronRight(int size, Color c) { return create(Kind.CHEVRON_RIGHT, size, c); }

    public static VectorIcon arrowRight(int size) { return arrowRight(size, Tema.TEKS); }
    public static VectorIcon arrowRight(int size, Color c) { return create(Kind.ARROW_RIGHT, size, c); }

    public static VectorIcon arrowLeft(int size) { return arrowLeft(size, Tema.TEKS); }
    public static VectorIcon arrowLeft(int size, Color c) { return create(Kind.ARROW_LEFT, size, c); }

    public static VectorIcon eye(int size) { return eye(size, Tema.TEKS); }
    public static VectorIcon eye(int size, Color c) { return create(Kind.EYE, size, c); }

    public static VectorIcon eyeOff(int size) { return eyeOff(size, Tema.TEKS); }
    public static VectorIcon eyeOff(int size, Color c) { return create(Kind.EYE_OFF, size, c); }

    public static VectorIcon check(int size) { return check(size, Tema.TEKS); }
    public static VectorIcon check(int size, Color c) { return create(Kind.CHECK, size, c); }

    public static VectorIcon sliders(int size) { return sliders(size, Tema.TEKS); }
    public static VectorIcon sliders(int size, Color c) { return create(Kind.SLIDERS, size, c); }

    public static VectorIcon calendar(int size) { return calendar(size, Tema.TEKS); }
    public static VectorIcon calendar(int size, Color c) { return create(Kind.CALENDAR, size, c); }

    public static VectorIcon shield(int size) { return shield(size, Tema.TEKS); }
    public static VectorIcon shield(int size, Color c) { return create(Kind.SHIELD, size, c); }

    public static VectorIcon refresh(int size) { return refresh(size, Tema.TEKS); }
    public static VectorIcon refresh(int size, Color c) { return create(Kind.REFRESH, size, c); }

    public static VectorIcon trash(int size) { return trash(size, Tema.TEKS); }
    public static VectorIcon trash(int size, Color c) { return create(Kind.TRASH, size, c); }

    public static VectorIcon lock(int size) { return lock(size, Tema.TEKS); }
    public static VectorIcon lock(int size, Color c) { return create(Kind.LOCK, size, c); }

    public static VectorIcon settings(int size) { return settings(size, Tema.TEKS); }
    public static VectorIcon settings(int size, Color c) { return create(Kind.SETTINGS, size, c); }

    public static VectorIcon zoomIn(int size) { return zoomIn(size, Tema.TEKS); }
    public static VectorIcon zoomIn(int size, Color c) { return create(Kind.ZOOM_IN, size, c); }

    public static VectorIcon zoomOut(int size) { return zoomOut(size, Tema.TEKS); }
    public static VectorIcon zoomOut(int size, Color c) { return create(Kind.ZOOM_OUT, size, c); }

    public static VectorIcon resetView(int size) { return resetView(size, Tema.TEKS); }
    public static VectorIcon resetView(int size, Color c) { return create(Kind.RESET_VIEW, size, c); }

    public static VectorIcon minimize(int size) { return minimize(size, Tema.TEKS); }
    public static VectorIcon minimize(int size, Color c) { return create(Kind.MINIMIZE, size, c); }

    public static VectorIcon maximize(int size) { return maximize(size, Tema.TEKS); }
    public static VectorIcon maximize(int size, Color c) { return create(Kind.MAXIMIZE, size, c); }

    public static VectorIcon restore(int size) { return restore(size, Tema.TEKS); }
    public static VectorIcon restore(int size, Color c) { return create(Kind.RESTORE, size, c); }

    public static VectorIcon close(int size) { return close(size, Tema.TEKS); }
    public static VectorIcon close(int size, Color c) { return create(Kind.CLOSE, size, c); }

    public static VectorIcon copy(int size) { return copy(size, Tema.TEKS); }
    public static VectorIcon copy(int size, Color c) { return create(Kind.COPY, size, c); }

    public static VectorIcon key(int size) { return key(size, Tema.TEKS); }
    public static VectorIcon key(int size, Color c) { return create(Kind.KEY, size, c); }

    public static VectorIcon ticket(int size) { return ticket(size, Tema.TEKS); }
    public static VectorIcon ticket(int size, Color c) { return create(Kind.TICKET, size, c); }

    public static VectorIcon userPlus(int size) { return userPlus(size, Tema.TEKS); }
    public static VectorIcon userPlus(int size, Color c) { return create(Kind.USER_PLUS, size, c); }

    public static VectorIcon checkCircle(int size) { return checkCircle(size, Tema.TEKS); }
    public static VectorIcon checkCircle(int size, Color c) { return create(Kind.CHECK_CIRCLE, size, c); }

    public static VectorIcon clipboard(int size) { return clipboard(size, Tema.TEKS); }
    public static VectorIcon clipboard(int size, Color c) { return create(Kind.CLIPBOARD, size, c); }

    public static VectorIcon create(Kind kind, int size, Color color) {
        return new NavIconImpl(kind, size, color);
    }

    private static final class NavIconImpl extends VectorIcon {
        private final Kind kind;

        NavIconImpl(Kind kind, int size, Color color) {
            super(size, color, Math.max(1.35f, size / 11.2f));
            this.kind = kind;
        }

        @Override
        public VectorIcon withColor(Color newColor) {
            return new NavIconImpl(kind, size, newColor);
        }

        @Override
        protected void paintVector(Graphics2D g, int s) {
            double k = s / 24.0;
            switch (kind) {
                case HOME -> {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(3 * k, 10.5 * k);
                    p.lineTo(12 * k, 3.2 * k);
                    p.lineTo(21 * k, 10.5 * k);
                    g.draw(p);
                    Path2D.Double body = new Path2D.Double();
                    body.moveTo(5.5 * k, 9 * k);
                    body.lineTo(5.5 * k, 20.2 * k);
                    body.lineTo(18.5 * k, 20.2 * k);
                    body.lineTo(18.5 * k, 9 * k);
                    g.draw(body);
                    g.draw(new RoundRectangle2D.Double(9.6 * k, 13.5 * k, 4.8 * k, 6.7 * k, 1.2 * k, 1.2 * k));
                }
                case GAMEPAD -> {
                    g.draw(new RoundRectangle2D.Double(2.5 * k, 6.2 * k, 19 * k, 11.6 * k, 7.5 * k, 7.5 * k));
                    g.draw(new Line2D.Double(6.2 * k, 12 * k, 10.2 * k, 12 * k));
                    g.draw(new Line2D.Double(8.2 * k, 10 * k, 8.2 * k, 14 * k));
                    g.fill(new Ellipse2D.Double(14.5 * k, 9.6 * k, 2.2 * k, 2.2 * k));
                    g.fill(new Ellipse2D.Double(17.1 * k, 12.2 * k, 2.2 * k, 2.2 * k));
                }
                case TROPHY -> {
                    Path2D.Double cup = new Path2D.Double();
                    cup.moveTo(6.5 * k, 4 * k);
                    cup.lineTo(17.5 * k, 4 * k);
                    cup.lineTo(17.2 * k, 10.2 * k);
                    cup.quadTo(17.0 * k, 15.2 * k, 12 * k, 15.2 * k);
                    cup.quadTo(7.0 * k, 15.2 * k, 6.8 * k, 10.2 * k);
                    cup.closePath();
                    g.draw(cup);
                    g.draw(new Arc2D.Double(3.4 * k, 5.2 * k, 3.4 * k, 5.4 * k, 90, 180, Arc2D.OPEN));
                    g.draw(new Arc2D.Double(17.2 * k, 5.2 * k, 3.4 * k, 5.4 * k, -90, 180, Arc2D.OPEN));
                    g.draw(new Line2D.Double(12 * k, 15.2 * k, 12 * k, 19.6 * k));
                    g.draw(new Line2D.Double(7.5 * k, 19.8 * k, 16.5 * k, 19.8 * k));
                }
                case USERS -> {
                    g.draw(new Ellipse2D.Double(5.2 * k, 4.2 * k, 6.6 * k, 6.6 * k));
                    g.draw(new Arc2D.Double(2.5 * k, 13.4 * k, 12 * k, 9 * k, 0, 180, Arc2D.OPEN));
                    g.draw(new Arc2D.Double(13.2 * k, 4.8 * k, 5.6 * k, 5.6 * k, -70, 210, Arc2D.OPEN));
                    g.draw(new Arc2D.Double(15.2 * k, 13.8 * k, 6.5 * k, 7.5 * k, 15, 110, Arc2D.OPEN));
                }
                case USER -> {
                    g.draw(new Ellipse2D.Double(8 * k, 3.8 * k, 8 * k, 8 * k));
                    g.draw(new Arc2D.Double(4.2 * k, 13.8 * k, 15.6 * k, 10 * k, 0, 180, Arc2D.OPEN));
                }
                case DATABASE -> {
                    g.draw(new Ellipse2D.Double(4.5 * k, 3.5 * k, 15 * k, 5 * k));
                    g.draw(new Line2D.Double(4.5 * k, 6 * k, 4.5 * k, 18 * k));
                    g.draw(new Line2D.Double(19.5 * k, 6 * k, 19.5 * k, 18 * k));
                    g.draw(new Arc2D.Double(4.5 * k, 9.5 * k, 15 * k, 5 * k, 180, 180, Arc2D.OPEN));
                    g.draw(new Arc2D.Double(4.5 * k, 15.5 * k, 15 * k, 5 * k, 180, 180, Arc2D.OPEN));
                }
                case LOGOUT -> {
                    Path2D.Double door = new Path2D.Double();
                    door.moveTo(10.5 * k, 4 * k);
                    door.lineTo(4.8 * k, 4 * k);
                    door.lineTo(4.8 * k, 20 * k);
                    door.lineTo(10.5 * k, 20 * k);
                    g.draw(door);
                    g.draw(new Line2D.Double(10 * k, 12 * k, 20 * k, 12 * k));
                    Path2D.Double arr = new Path2D.Double();
                    arr.moveTo(16 * k, 8 * k);
                    arr.lineTo(20.2 * k, 12 * k);
                    arr.lineTo(16 * k, 16 * k);
                    g.draw(arr);
                }
                case PLUS -> {
                    g.draw(new Line2D.Double(12 * k, 4.5 * k, 12 * k, 19.5 * k));
                    g.draw(new Line2D.Double(4.5 * k, 12 * k, 19.5 * k, 12 * k));
                }
                case SEARCH -> {
                    g.draw(new Ellipse2D.Double(3.8 * k, 3.8 * k, 12.4 * k, 12.4 * k));
                    g.draw(new Line2D.Double(14.5 * k, 14.5 * k, 20.2 * k, 20.2 * k));
                }
                case FILTER -> {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(3.5 * k, 5 * k);
                    p.lineTo(20.5 * k, 5 * k);
                    p.lineTo(14 * k, 12.6 * k);
                    p.lineTo(14 * k, 18.8 * k);
                    p.lineTo(10 * k, 20.4 * k);
                    p.lineTo(10 * k, 12.6 * k);
                    p.closePath();
                    g.draw(p);
                }
                case CHEVRON_RIGHT -> {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(9 * k, 6 * k);
                    p.lineTo(15.2 * k, 12 * k);
                    p.lineTo(9 * k, 18 * k);
                    g.draw(p);
                }
                case ARROW_RIGHT -> {
                    g.draw(new Line2D.Double(4.5 * k, 12 * k, 19.5 * k, 12 * k));
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(13.8 * k, 6.6 * k);
                    p.lineTo(19.5 * k, 12 * k);
                    p.lineTo(13.8 * k, 17.4 * k);
                    g.draw(p);
                }
                case ARROW_LEFT -> {
                    g.draw(new Line2D.Double(19.5 * k, 12 * k, 4.5 * k, 12 * k));
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(10.2 * k, 6.6 * k);
                    p.lineTo(4.5 * k, 12 * k);
                    p.lineTo(10.2 * k, 17.4 * k);
                    g.draw(p);
                }
                case EYE -> {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(2.4 * k, 12 * k);
                    p.quadTo(12 * k, 3.8 * k, 21.6 * k, 12 * k);
                    p.quadTo(12 * k, 20.2 * k, 2.4 * k, 12 * k);
                    p.closePath();
                    g.draw(p);
                    g.draw(new Ellipse2D.Double(9.4 * k, 9.4 * k, 5.2 * k, 5.2 * k));
                }
                case EYE_OFF -> {
                    g.draw(new Arc2D.Double(3.5 * k, 7.2 * k, 17 * k, 10 * k, 15, 150, Arc2D.OPEN));
                    g.draw(new Line2D.Double(4 * k, 4.2 * k, 20 * k, 19.8 * k));
                    g.draw(new Arc2D.Double(9.4 * k, 9.4 * k, 5.2 * k, 5.2 * k, 210, 140, Arc2D.OPEN));
                }
                case CHECK -> {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(4.5 * k, 12.6 * k);
                    p.lineTo(9.5 * k, 17.6 * k);
                    p.lineTo(19.6 * k, 6.8 * k);
                    g.draw(p);
                }
                case SLIDERS -> {
                    g.draw(new Line2D.Double(3.5 * k, 7 * k, 20.5 * k, 7 * k));
                    g.draw(new Line2D.Double(3.5 * k, 12 * k, 20.5 * k, 12 * k));
                    g.draw(new Line2D.Double(3.5 * k, 17 * k, 20.5 * k, 17 * k));
                    g.fill(new Ellipse2D.Double(7 * k, 5 * k, 4 * k, 4 * k));
                    g.fill(new Ellipse2D.Double(14 * k, 10 * k, 4 * k, 4 * k));
                    g.fill(new Ellipse2D.Double(9 * k, 15 * k, 4 * k, 4 * k));
                }
                case CALENDAR -> {
                    g.draw(new RoundRectangle2D.Double(3.5 * k, 5 * k, 17 * k, 15.5 * k, 2.8 * k, 2.8 * k));
                    g.draw(new Line2D.Double(3.5 * k, 9.8 * k, 20.5 * k, 9.8 * k));
                    g.draw(new Line2D.Double(8 * k, 3.2 * k, 8 * k, 6.5 * k));
                    g.draw(new Line2D.Double(16 * k, 3.2 * k, 16 * k, 6.5 * k));
                }
                case SHIELD -> {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(12 * k, 3 * k);
                    p.lineTo(20 * k, 6.2 * k);
                    p.lineTo(19.2 * k, 13.5 * k);
                    p.quadTo(17.5 * k, 18.8 * k, 12 * k, 21 * k);
                    p.quadTo(6.5 * k, 18.8 * k, 4.8 * k, 13.5 * k);
                    p.lineTo(4 * k, 6.2 * k);
                    p.closePath();
                    g.draw(p);
                }
                case REFRESH -> {
                    g.draw(new Arc2D.Double(4.2 * k, 4.2 * k, 15.6 * k, 15.6 * k, 35, 290, Arc2D.OPEN));
                    Path2D.Double arr = new Path2D.Double();
                    arr.moveTo(15.2 * k, 3.8 * k);
                    arr.lineTo(19.6 * k, 6.4 * k);
                    arr.lineTo(16.6 * k, 9.8 * k);
                    g.draw(arr);
                }
                case TRASH -> {
                    g.draw(new Line2D.Double(4.5 * k, 6.5 * k, 19.5 * k, 6.5 * k));
                    g.draw(new Line2D.Double(9.5 * k, 4 * k, 14.5 * k, 4 * k));
                    Path2D.Double bin = new Path2D.Double();
                    bin.moveTo(6.5 * k, 6.5 * k);
                    bin.lineTo(7.8 * k, 20 * k);
                    bin.lineTo(16.2 * k, 20 * k);
                    bin.lineTo(17.5 * k, 6.5 * k);
                    g.draw(bin);
                    g.draw(new Line2D.Double(10.2 * k, 10 * k, 10.2 * k, 16.5 * k));
                    g.draw(new Line2D.Double(13.8 * k, 10 * k, 13.8 * k, 16.5 * k));
                }
                case LOCK -> {
                    g.draw(new RoundRectangle2D.Double(5 * k, 10.5 * k, 14 * k, 10 * k, 2.8 * k, 2.8 * k));
                    g.draw(new Arc2D.Double(8 * k, 4.2 * k, 8 * k, 12.6 * k, 0, 180, Arc2D.OPEN));
                    g.fill(new Ellipse2D.Double(10.8 * k, 14.3 * k, 2.4 * k, 2.4 * k));
                }
                case SETTINGS -> {
                    g.draw(new Ellipse2D.Double(8.5 * k, 8.5 * k, 7 * k, 7 * k));
                    for (int i = 0; i < 8; i++) {
                        double ang = i * Math.PI / 4.0;
                        g.draw(new Line2D.Double(
                                (12 + Math.cos(ang) * 6.8) * k,
                                (12 + Math.sin(ang) * 6.8) * k,
                                (12 + Math.cos(ang) * 9.5) * k,
                                (12 + Math.sin(ang) * 9.5) * k));
                    }
                }
                case ZOOM_IN -> {
                    g.draw(new Ellipse2D.Double(3.8 * k, 3.8 * k, 12.4 * k, 12.4 * k));
                    g.draw(new Line2D.Double(14.5 * k, 14.5 * k, 20.2 * k, 20.2 * k));
                    g.draw(new Line2D.Double(10 * k, 7.2 * k, 10 * k, 12.8 * k));
                    g.draw(new Line2D.Double(7.2 * k, 10 * k, 12.8 * k, 10 * k));
                }
                case ZOOM_OUT -> {
                    g.draw(new Ellipse2D.Double(3.8 * k, 3.8 * k, 12.4 * k, 12.4 * k));
                    g.draw(new Line2D.Double(14.5 * k, 14.5 * k, 20.2 * k, 20.2 * k));
                    g.draw(new Line2D.Double(7.2 * k, 10 * k, 12.8 * k, 10 * k));
                }
                case RESET_VIEW -> {
                    g.draw(new RoundRectangle2D.Double(4.5 * k, 4.5 * k, 15 * k, 15 * k, 2.8 * k, 2.8 * k));
                    g.fill(new Ellipse2D.Double(10.2 * k, 10.2 * k, 3.6 * k, 3.6 * k));
                }
                case MINIMIZE -> g.draw(new Line2D.Double(6 * k, 12.5 * k, 18 * k, 12.5 * k));
                case MAXIMIZE -> g.draw(new RoundRectangle2D.Double(5.8 * k, 5.8 * k, 12.4 * k, 12.4 * k, 2 * k, 2 * k));
                case RESTORE -> {
                    g.draw(new RoundRectangle2D.Double(5.2 * k, 8 * k, 10.8 * k, 10.8 * k, 1.8 * k, 1.8 * k));
                    Path2D.Double back = new Path2D.Double();
                    back.moveTo(8.5 * k, 8 * k);
                    back.lineTo(8.5 * k, 5.2 * k);
                    back.lineTo(18.8 * k, 5.2 * k);
                    back.lineTo(18.8 * k, 15.5 * k);
                    back.lineTo(16 * k, 15.5 * k);
                    g.draw(back);
                }
                case CLOSE -> {
                    g.draw(new Line2D.Double(6.2 * k, 6.2 * k, 17.8 * k, 17.8 * k));
                    g.draw(new Line2D.Double(17.8 * k, 6.2 * k, 6.2 * k, 17.8 * k));
                }
                case COPY -> {
                    g.draw(new RoundRectangle2D.Double(4.2 * k, 7.6 * k, 10.6 * k, 12.8 * k, 2.2 * k, 2.2 * k));
                    Path2D.Double back = new Path2D.Double();
                    back.moveTo(8.8 * k, 7.6 * k);
                    back.lineTo(8.8 * k, 4.0 * k);
                    back.lineTo(19.6 * k, 4.0 * k);
                    back.lineTo(19.6 * k, 16.6 * k);
                    back.lineTo(14.8 * k, 16.6 * k);
                    g.draw(back);
                }
                case KEY -> {
                    g.draw(new Ellipse2D.Double(3.4 * k, 7.6 * k, 7.8 * k, 7.8 * k));
                    g.fill(new Ellipse2D.Double(6.4 * k, 10.6 * k, 1.8 * k, 1.8 * k));
                    g.draw(new Line2D.Double(11.2 * k, 11.5 * k, 20.6 * k, 11.5 * k));
                    g.draw(new Line2D.Double(16.2 * k, 11.5 * k, 16.2 * k, 15.8 * k));
                    g.draw(new Line2D.Double(19.6 * k, 11.5 * k, 19.6 * k, 15.0 * k));
                }
                case TICKET -> {
                    Path2D.Double tk = new Path2D.Double();
                    tk.moveTo(3.4 * k, 5.8 * k);
                    tk.lineTo(20.6 * k, 5.8 * k);
                    tk.lineTo(20.6 * k, 9.8 * k);
                    tk.quadTo(17.8 * k, 12.0 * k, 20.6 * k, 14.2 * k);
                    tk.lineTo(20.6 * k, 18.2 * k);
                    tk.lineTo(3.4 * k, 18.2 * k);
                    tk.lineTo(3.4 * k, 14.2 * k);
                    tk.quadTo(6.2 * k, 12.0 * k, 3.4 * k, 9.8 * k);
                    tk.closePath();
                    g.draw(tk);
                    g.draw(new Line2D.Double(9.5 * k, 7.6 * k, 9.5 * k, 10.0 * k));
                    g.draw(new Line2D.Double(9.5 * k, 14.0 * k, 9.5 * k, 16.4 * k));
                }
                case USER_PLUS -> {
                    g.draw(new Ellipse2D.Double(4.6 * k, 4.2 * k, 6.8 * k, 6.8 * k));
                    g.draw(new Arc2D.Double(2.2 * k, 13.4 * k, 11.6 * k, 8.6 * k, 0, 180, Arc2D.OPEN));
                    g.draw(new Line2D.Double(15.0 * k, 10.8 * k, 21.2 * k, 10.8 * k));
                    g.draw(new Line2D.Double(18.1 * k, 7.7 * k, 18.1 * k, 13.9 * k));
                }
                case CHECK_CIRCLE -> {
                    g.draw(new Ellipse2D.Double(3.2 * k, 3.2 * k, 17.6 * k, 17.6 * k));
                    Path2D.Double ck = new Path2D.Double();
                    ck.moveTo(7.8 * k, 12.4 * k);
                    ck.lineTo(10.8 * k, 15.4 * k);
                    ck.lineTo(16.4 * k, 9.2 * k);
                    g.draw(ck);
                }
                case CLIPBOARD -> {
                    g.draw(new RoundRectangle2D.Double(5.0 * k, 5.2 * k, 14.0 * k, 15.6 * k, 2.4 * k, 2.4 * k));
                    g.draw(new RoundRectangle2D.Double(8.6 * k, 2.8 * k, 6.8 * k, 3.6 * k, 1.4 * k, 1.4 * k));
                    g.draw(new Line2D.Double(8.6 * k, 11.2 * k, 15.4 * k, 11.2 * k));
                    g.draw(new Line2D.Double(8.6 * k, 15.0 * k, 13.6 * k, 15.0 * k));
                }
            }
        }
    }
}
