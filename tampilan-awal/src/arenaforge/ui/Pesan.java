package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/** Dialog pesan dan konfirmasi undecorated bertema gelap modern (pengganti JOptionPane). */
public final class Pesan {
    private Pesan() {
    }

    public static void info(Component induk, String judul, String teks) {
        tampil(induk, judul, teks, Tema.CRIMSON, StatusIcons.checkCircle(22, Tema.MERAH), false);
    }

    public static void peringatan(Component induk, String judul, String teks) {
        tampil(induk, judul, teks, Tema.CRIMSON, StatusIcons.bolt(22, Tema.MERAH), false);
    }

    public static void galat(Component induk, String judul, String teks) {
        tampil(induk, judul, teks, Tema.MERAH, StatusIcons.xCircle(22, Tema.MERAH), false);
    }

    public static boolean konfirmasi(Component induk, String judul, String teks) {
        return tampil(induk, judul, teks, Tema.CRIMSON, NavIcons.shield(22, Tema.MERAH), true);
    }

    private static boolean tampil(
            Component induk, String judul, String teks, Color aksen, Icon ikon, boolean tanya) {
        Window pemilik = induk instanceof Window w
                ? w : induk == null ? null : SwingUtilities.getWindowAncestor(induk);
        JDialog dialog = new JDialog(pemilik, judul, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        boolean[] hasil = {false};

        Tombol btnYa = new Tombol(tanya ? "Ya, Lanjutkan" : "Mengerti", Tombol.Jenis.PRIMARY, NavIcons.check(15));
        btnYa.addActionListener(e -> {
            hasil[0] = true;
            dialog.dispose();
        });
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        if (tanya) {
            Tombol btnTidak = new Tombol("Batal", Tombol.Jenis.SECONDARY);
            btnTidak.addActionListener(e -> dialog.dispose());
            tombol.add(btnTidak);
        }
        tombol.add(btnYa);

        JPanel headRow = new JPanel(new BorderLayout(10, 0));
        headRow.setOpaque(false);
        if (ikon != null) {
            headRow.add(new JLabel(ikon), BorderLayout.WEST);
        }
        headRow.add(EllipsisLabel.bold(judul, 16f), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.setBorder(Tema.padding(20, 24, 20, 24));
        isi.add(headRow, BorderLayout.NORTH);
        isi.add(new TeksBungkus(teks, 13f, Tema.TEKS_REDUP, 390), BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);

        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Tema.PERMUKAAN);
        akar.setBorder(BorderFactory.createLineBorder(Tema.alpha(aksen, 0.80f), 1));
        akar.add(new CustomTitleBar(dialog, judul, false), BorderLayout.NORTH);
        akar.add(isi, BorderLayout.CENTER);
        dialog.setContentPane(akar);

        akar.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "tutup");
        akar.getActionMap().put("tutup", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dialog.dispose();
            }
        });
        dialog.getRootPane().setDefaultButton(btnYa);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(480, 10);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(pemilik);
        dialog.setVisible(true);
        return hasil[0];
    }
}
