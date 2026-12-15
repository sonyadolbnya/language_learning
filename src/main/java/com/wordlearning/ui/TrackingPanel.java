package com.wordlearning.ui;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;

/** Панель для прокрутки, яка завжди має ширину видимої області (горизонтальної прокрутки немає). */
final class TrackingPanel extends JPanel implements Scrollable {
    /** Створює панель; вміст додається вгору, решта місця лишається порожньою. */
    TrackingPanel() {
        super(new BorderLayout());
        setOpaque(false);
    }

    @Override
    protected void addImpl(java.awt.Component comp, Object constraints, int index) {
        super.addImpl(comp, constraints == null ? BorderLayout.NORTH : constraints, index);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return visibleRect.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
