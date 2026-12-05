package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Dasar semua dialog formulir ArenaForge:
 * - Undecorated chrome gelap dengan CustomTitleBar (40px) + bingkai luar #700000
 * - Tombol Escape menutup dialog
 * - Semua child add(...) otomatis diarahkan ke panel konten di bawah CustomTitleBar.
 */
public abstract class FormDialog extends JDialog {
    private final JPanel bodyPanel = new JPanel(new BorderLayout());
    protected final CustomTitleBar titleBar;
    private boolean chromeReady;

    protected FormDialog(Window induk, String judul) {
        super(induk, judul, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel rootFrame = new JPanel(new BorderLayout());
        rootFrame.setBackground(Tema.HITAM);
        rootFrame.setBorder(BorderFactory.createLineBorder(Tema.alpha(Tema.MARUN, 0.78f), 1));

        titleBar = new CustomTitleBar(this, judul, false);
        bodyPanel.setBackground(Tema.HITAM);
        bodyPanel.setOpaque(true);

        rootFrame.add(titleBar, BorderLayout.NORTH);
        rootFrame.add(bodyPanel, BorderLayout.CENTER);
        setContentPane(rootFrame);

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        chromeReady = true;
    }

    @Override
    protected void addImpl(Component comp, Object constraints, int index) {
        if (!chromeReady) {
            super.addImpl(comp, constraints, index);
        } else {
            bodyPanel.add(comp, constraints, index);
        }
    }

    /** Baris tombol rata kanan lega di bagian bawah dialog. */
    protected JPanel barisTombol(Tombol... tombol) {
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        baris.setOpaque(false);
        baris.setBorder(Tema.padding(10, 24, 20, 24));
        for (Tombol t : tombol) {
            if (t != null) {
                baris.add(t);
            }
        }
        return baris;
    }

    /** Ukur, letakkan di tengah induk, lalu kunci ukuran dialog. */
    protected void selesaiDisusun() {
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }
}
