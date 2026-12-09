import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.JFrame;

/** Server window. Draws the shapes received from the client. */
public final class ShapesServerUi extends JFrame {
  /** Serialisation id. */
  private static final long serialVersionUID = 1L;

  /** Window origin on both axes. */
  private static final int ORIGIN = 10;

  /** Window width. */
  private static final int WINDOW_WIDTH = 800;

  /** Window height. */
  private static final int WINDOW_HEIGHT = 600;

  /** Canvas width. */
  private static final int CANVAS_WIDTH = 750;

  /** Canvas height. */
  private static final int CANVAS_HEIGHT = 500;

  /** Padding around the canvas. */
  private static final int PADDING = 5;

  /** Drawing canvas. */
  private Drawpanel drawArea;

  /** Listens for one client, then shows the shapes it sent. */
  public ShapesServerUi() {
    System.out.println("Epic");
    Shape[] received = new Shape[0];
    try {
      ShapesServer server = new ShapesServer();
      server.listen();
      received = server.getShapes();
    } catch (IOException ex) {
      ex.printStackTrace();
    }
    this.setTitle("Server");
    this.init();
    this.drawArea.setShapes(received);
  }

  /** Lays out the canvas. */
  private void init() {
    this.setBounds(ORIGIN, ORIGIN, WINDOW_WIDTH, WINDOW_HEIGHT);
    this.setDefaultCloseOperation(EXIT_ON_CLOSE);
    this.setLayout(new GridBagLayout());
    GridBagConstraints constraint = new GridBagConstraints();
    constraint.fill = GridBagConstraints.BOTH;
    constraint.gridx = 0;
    constraint.gridy = 0;
    constraint.insets = new Insets(PADDING, PADDING, PADDING, PADDING);

    Dimension canvas = new Dimension(CANVAS_WIDTH, CANVAS_HEIGHT);
    this.drawArea = new Drawpanel(false);
    this.drawArea.setMinimumSize(canvas);
    this.drawArea.setPreferredSize(canvas);
    this.drawArea.setMaximumSize(canvas);
    this.drawArea.setBackground(Color.WHITE);
    this.add(this.drawArea, constraint);
    this.pack();
  }
}
